package com.copelandos.goals.service;

import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.goals.dto.GoalResponse;
import com.copelandos.goals.dto.GoalUpdateRequest;
import com.copelandos.goals.dto.GoalsCreateRequest;
import com.copelandos.goals.entity.Goal;
import com.copelandos.goals.repository.GoalRepository;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Yearly goals and the bingo card made from them. People only ever see and change their own.
 */
@Service
public class GoalService {

    private static final int SQUARES = 25;
    private static final int FREE_SQUARE = 12;

    private final GoalRepository goalRepository;
    private final OwnedContentAccessHelper accessHelper;

    public GoalService(GoalRepository goalRepository, OwnedContentAccessHelper accessHelper) {
        this.goalRepository = goalRepository;
        this.accessHelper = accessHelper;
    }

    @Transactional(readOnly = true)
    public List<GoalResponse> list(int year, UserPrincipal currentUser) {
        return toResponses(find(year, currentUser));
    }

    /** New goals land on random empty squares, so goals already on the card stay where they are. */
    @Transactional
    public List<GoalResponse> create(GoalsCreateRequest request, UserPrincipal currentUser) {
        User owner = accessHelper.resolveOwner(currentUser);
        List<Integer> squares = shuffledSquares();
        find(request.year(), currentUser).forEach(goal -> squares.remove(goal.getSquare()));

        List<Goal> goals = request.titles().stream().map(title -> {
            Goal goal = new Goal();
            goal.setOwner(owner);
            goal.setYear(request.year());
            goal.setTitle(title.trim());
            return goal;
        }).toList();
        place(goals, squares);
        return toResponses(goalRepository.saveAllAndFlush(goals));
    }

    @Transactional
    public GoalResponse replace(UUID id, GoalUpdateRequest request, UserPrincipal currentUser) {
        Goal goal = findOrThrow(id, currentUser);
        goal.setTitle(request.title().trim());
        goal.setDone(request.done());
        return GoalResponse.from(goalRepository.saveAndFlush(goal));
    }

    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        goalRepository.delete(findOrThrow(id, currentUser));
    }

    /** Deals a new card. With more goals than squares, finished ones always keep a square. */
    @Transactional
    public List<GoalResponse> shuffle(int year, UserPrincipal currentUser) {
        List<Goal> goals = find(year, currentUser);
        List<Goal> dealt = new ArrayList<>(goals);
        Collections.shuffle(dealt);
        dealt.sort(Comparator.comparing(Goal::isDone).reversed());
        place(dealt, shuffledSquares());
        goalRepository.flush();
        return toResponses(goals);
    }

    private static void place(List<Goal> goals, List<Integer> squares) {
        for (int i = 0; i < goals.size(); i++) {
            goals.get(i).setSquare(i < squares.size() ? squares.get(i) : null);
        }
    }

    private static List<Integer> shuffledSquares() {
        List<Integer> squares = IntStream.range(0, SQUARES)
                .filter(square -> square != FREE_SQUARE)
                .boxed()
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(squares);
        return squares;
    }

    private static List<GoalResponse> toResponses(Collection<Goal> goals) {
        return goals.stream().map(GoalResponse::from).toList();
    }

    private List<Goal> find(int year, UserPrincipal currentUser) {
        return goalRepository.findByOwnerIdAndYearOrderByCreatedAtAscIdAsc(currentUser.getId(), year);
    }

    private Goal findOrThrow(UUID id, UserPrincipal currentUser) {
        return goalRepository.findByIdAndOwnerId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));
    }
}
