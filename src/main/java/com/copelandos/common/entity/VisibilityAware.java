package com.copelandos.common.entity;

import com.copelandos.common.enums.Visibility;

/**
 * Marks owned content that exposes a {@link Visibility} level for read authorization.
 */
public interface VisibilityAware {

    Visibility getVisibility();

    void setVisibility(Visibility visibility);
}
