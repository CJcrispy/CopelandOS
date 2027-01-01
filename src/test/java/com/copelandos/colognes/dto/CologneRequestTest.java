package com.copelandos.colognes.dto;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CologneRequestTest {

    @Test
    void acceptsOrdinaryBottles() {
        assertThat(invalidFields("Night Cedar", "#c98a3d", "/api/photos/1", null, 0, null)).isEmpty();
        assertThat(invalidFields("Night Cedar", "#000000", "https://shop.example/a.jpg", 100, 100, 5)).isEmpty();
    }

    @Test
    void refusesValuesTheDatabaseOrThePageCannotUse() {
        assertThat(invalidFields(" ", "red;background:url(x)", "javascript:alert(1)", 0, 101, 6))
                .containsExactlyInAnyOrder("name", "color", "imageUrl", "sizeMl", "remainingPercent", "rating");
        assertThat(invalidFields("Night Cedar", null, null, null, null, 0))
                .containsExactlyInAnyOrder("color", "remainingPercent", "rating");
    }

    private static java.util.List<String> invalidFields(
            String name, String color, String imageUrl, Integer sizeMl, Integer remaining, Integer rating
    ) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(new CologneRequest(
                            name, null, imageUrl, color, null, null, null, null, sizeMl, remaining, rating, null))
                    .stream().map(violation -> violation.getPropertyPath().toString()).toList();
        }
    }
}
