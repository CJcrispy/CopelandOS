package com.copelandos.recipes.validation;

import com.copelandos.recipes.dto.RecipeStepRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UniqueStepNumbersValidator implements ConstraintValidator<UniqueStepNumbers, List<RecipeStepRequest>> {

    @Override
    public boolean isValid(List<RecipeStepRequest> steps, ConstraintValidatorContext context) {
        if (steps == null || steps.isEmpty()) {
            return true;
        }
        Set<Integer> seen = new HashSet<>();
        for (RecipeStepRequest step : steps) {
            if (step == null || step.stepNumber() == null) {
                continue;
            }
            if (!seen.add(step.stepNumber())) {
                return false;
            }
        }
        return true;
    }
}
