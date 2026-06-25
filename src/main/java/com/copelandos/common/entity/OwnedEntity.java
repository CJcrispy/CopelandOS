package com.copelandos.common.entity;

import com.copelandos.users.entity.User;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * Base type for user-created content. Every mutable domain entity that belongs to
 * a person should extend this class so ownership checks can be applied uniformly.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class OwnedEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
}
