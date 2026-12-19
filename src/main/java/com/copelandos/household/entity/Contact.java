package com.copelandos.household.entity;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.common.entity.VisibilityAware;
import com.copelandos.common.enums.Visibility;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "contacts")
public class Contact extends OwnedEntity implements VisibilityAware {

    /** {@code null} means the whole household. Only the id is exposed, so a private person's name never leaks. */
    private UUID personId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ContactCategory category;

    private String organization;

    @Column(length = 50)
    private String phone;

    private String email;

    @Column(length = 500)
    private String address;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility = Visibility.FAMILY;
}
