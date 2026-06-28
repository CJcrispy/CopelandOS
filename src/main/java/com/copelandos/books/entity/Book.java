package com.copelandos.books.entity;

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

/**
 * A book in a family member's personal library.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "books")
public class Book extends OwnedEntity implements VisibilityAware {

    @Column(nullable = false)
    private String title;

    private String subtitle;

    private String author;

    @Column(name = "cover_image", length = 2048)
    private String coverImage;

    @Enumerated(EnumType.STRING)
    @Column(name = "reading_status", nullable = false, length = 30)
    private ReadingStatus readingStatus = ReadingStatus.WANT_TO_READ;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private BookGenre genre = BookGenre.OTHER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility = Visibility.PRIVATE;
}
