package com.copelandos.project.dto;

import java.util.UUID;

public record ProjectLabelResponse(
        UUID id,
        String name
) {
}
