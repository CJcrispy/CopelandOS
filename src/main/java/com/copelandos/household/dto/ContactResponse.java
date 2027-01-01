package com.copelandos.household.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.household.entity.Contact;
import com.copelandos.household.entity.ContactCategory;

import java.time.Instant;
import java.util.UUID;

public record ContactResponse(
        UUID id,
        UUID personId,
        String name,
        ContactCategory category,
        String organization,
        String phone,
        String email,
        String address,
        String notes,
        Visibility visibility,
        UUID ownerId,
        Instant createdAt,
        Instant updatedAt
) {

    public static ContactResponse from(Contact contact) {
        return new ContactResponse(
                contact.getId(),
                contact.getPersonId(),
                contact.getName(),
                contact.getCategory(),
                contact.getOrganization(),
                contact.getPhone(),
                contact.getEmail(),
                contact.getAddress(),
                contact.getNotes(),
                contact.getVisibility(),
                contact.getOwner().getId(),
                contact.getCreatedAt(),
                contact.getUpdatedAt()
        );
    }
}
