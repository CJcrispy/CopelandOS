package com.copelandos.recipes.entity;

import com.copelandos.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Normalized ingredient name shared across recipes in the cookbook.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ingredients")
public class Ingredient extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    public Ingredient(String name) {
        this.name = name;
    }
}
