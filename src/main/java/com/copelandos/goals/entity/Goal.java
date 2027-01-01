package com.copelandos.goals.entity;

import com.copelandos.common.entity.OwnedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Something a person wants to do in a given year, and where it sits on their bingo card.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "goals")
public class Goal extends OwnedEntity {

    @Column(nullable = false)
    private int year;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private boolean done;

    /** 0 to 24 without the free middle square (12); {@code null} when the card was full. */
    private Integer square;
}
