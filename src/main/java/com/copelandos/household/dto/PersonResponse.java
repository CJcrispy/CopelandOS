package com.copelandos.household.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.household.entity.Person;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record PersonResponse(
        UUID id,
        String name,
        LocalDate birthDate,
        String notes,
        Visibility visibility,
        UUID ownerId,
        Instant createdAt,
        Instant updatedAt
) {

    public static PersonResponse from(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getName(),
                person.getBirthDate(),
                person.getNotes(),
                person.getVisibility(),
                person.getOwner().getId(),
                person.getCreatedAt(),
                person.getUpdatedAt()
        );
    }
}
