package com.copelandos.common.enums;

/**
 * Controls who can view a resource without modifying it.
 * {@link #FAMILY} is readable by the record's owner and every signed-in family member (OWNER or MEMBER role).
 */
public enum Visibility {
    PUBLIC,
    FAMILY,
    PRIVATE
}
