package com.copelandos.project.entity;

import com.copelandos.common.entity.OwnedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Reusable tag owned by a user and assignable to multiple projects.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "project_labels")
public class ProjectLabel extends OwnedEntity {

    @Column(nullable = false, length = 100)
    private String name;
}
