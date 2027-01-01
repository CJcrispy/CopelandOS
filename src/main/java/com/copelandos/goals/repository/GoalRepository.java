package com.copelandos.goals.repository;

import com.copelandos.goals.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoalRepository extends JpaRepository<Goal, UUID> {

    List<Goal> findByOwnerIdAndYearOrderByCreatedAtAscIdAsc(UUID ownerId, int year);

    Optional<Goal> findByIdAndOwnerId(UUID id, UUID ownerId);
}
