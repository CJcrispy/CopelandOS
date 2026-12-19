package com.copelandos.photos.entity;

import com.copelandos.common.entity.OwnedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A JPEG uploaded by a family member.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "photos")
public class Photo extends OwnedEntity {

    @Column(nullable = false, updatable = false)
    private byte[] data;
}
