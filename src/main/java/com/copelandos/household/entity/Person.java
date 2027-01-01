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

import java.time.LocalDate;

/**
 * Someone in the household. Separate from a login, so a child can have a profile without an account.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "people")
public class Person extends OwnedEntity implements VisibilityAware {

    @Column(nullable = false)
    private String name;

    private LocalDate birthDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility = Visibility.FAMILY;
}
