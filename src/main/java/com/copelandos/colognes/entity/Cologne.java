package com.copelandos.colognes.entity;

import com.copelandos.common.entity.OwnedEntity;
import com.copelandos.common.entity.VisibilityAware;
import com.copelandos.common.enums.Visibility;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.HashSet;
import java.util.Set;

/**
 * A bottle in a family member's cologne collection.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "colognes")
public class Cologne extends OwnedEntity implements VisibilityAware {

    @Column(nullable = false)
    private String name;

    /** The brand that makes it. */
    private String house;

    @Column(length = 2048)
    private String imageUrl;

    /** Colour of the juice, as {@code #rrggbb}. */
    @Column(nullable = false, length = 7)
    private String color;

    @Column(length = 500)
    private String topNotes;

    @Column(length = 500)
    private String heartNotes;

    @Column(length = 500)
    private String baseNotes;

    @ElementCollection
    @CollectionTable(name = "cologne_seasons", joinColumns = @JoinColumn(name = "cologne_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "season", nullable = false, length = 10)
    @BatchSize(size = 100)
    private Set<Season> seasons = new HashSet<>();

    private Integer sizeMl;

    @Column(nullable = false)
    private int remainingPercent = 100;

    private Integer rating;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility = Visibility.PRIVATE;
}
