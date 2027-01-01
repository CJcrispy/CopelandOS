package com.copelandos.goals.dto;

import com.copelandos.goals.entity.Goal;

import java.util.UUID;

public record GoalResponse(UUID id, int year, String title, boolean done, Integer square) {

    public static GoalResponse from(Goal goal) {
        return new GoalResponse(goal.getId(), goal.getYear(), goal.getTitle(), goal.isDone(), goal.getSquare());
    }
}
