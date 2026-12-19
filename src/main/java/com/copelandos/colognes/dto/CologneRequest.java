package com.copelandos.colognes.dto;

import com.copelandos.colognes.entity.Season;
import com.copelandos.common.enums.Visibility;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Used for create and for full replacement (PUT): an omitted field is cleared. */
public record CologneRequest(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 255) String house,
        @Size(max = 2048) @Pattern(regexp = "(https?://|/api/photos/).+", message = "must be a web address")
        String imageUrl,
        @NotNull @Pattern(regexp = "#[0-9a-f]{6}", message = "must look like #c98a3d") String color,
        @Size(max = 500) String topNotes,
        @Size(max = 500) String heartNotes,
        @Size(max = 500) String baseNotes,
        Set<@NotNull Season> seasons,
        @Positive Integer sizeMl,
        @NotNull @Min(0) @Max(100) Integer remainingPercent,
        @Min(1) @Max(5) Integer rating,
        Visibility visibility
) {
}
