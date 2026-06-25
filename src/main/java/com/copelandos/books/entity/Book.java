package com.copelandos.books.entity;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.common.enums.Visibility;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sample owned entity demonstrating the {@link OwnedEntity} + {@link Visibility} pattern.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "books")
public class Book extends OwnedEntity {

    @Column(nullable = false)
    private String title;

    private String author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility = Visibility.PRIVATE;
}
