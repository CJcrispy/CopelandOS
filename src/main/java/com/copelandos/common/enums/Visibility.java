package com.copelandos.common.enums;

/**
 * Controls who can view a resource without modifying it.
 * {@link #FAMILY} is reserved for a future household-sharing feature.
 */
public enum Visibility {
    PUBLIC,
    FAMILY,
    PRIVATE
}
