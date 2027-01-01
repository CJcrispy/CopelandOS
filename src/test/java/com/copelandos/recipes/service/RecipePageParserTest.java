package com.copelandos.recipes.service;

import com.copelandos.recipes.dto.RecipeImportResponse;
import com.copelandos.recipes.entity.RecipeCategory;
import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecipePageParserTest {

    private static final URI PAGE = URI.create("https://food.example/recipes/pancakes");

    private final RecipePageParser parser = new RecipePageParser();

    @Test
    void readsARecipeNestedInAGraph() {
        RecipeImportResponse recipe = parse("""
                {"@graph": [{"@type": "WebSite", "name": "Food"}, {
                  "@type": ["Recipe", "NewsArticle"],
                  "name": "Mum&amp;#39;s <b>Pancakes</b>",
                  "description": "Light &amp; fluffy",
                  "image": [{"@type": "ImageObject", "url": "/img/pancakes.jpg"}],
                  "recipeYield": ["4", "4 servings"],
                  "prepTime": "PT10M",
                  "totalTime": "P0Y0M0DT1H30M0.000S",
                  "recipeCategory": "Breakfast, Main Course",
                  "recipeIngredient": ["2 cups&nbsp;flour", "  1 egg ", ""],
                  "recipeInstructions": [
                    {"@type": "HowToSection", "name": "Batter", "itemListElement": [
                      {"@type": "HowToStep", "text": "Mix."}, {"@type": "HowToStep", "name": "Rest."}]},
                    {"@type": "HowToStep", "text": "<p>Fry.</p>"}]
                }]}""");

        assertThat(recipe.title()).isEqualTo("Mum's Pancakes");
        assertThat(recipe.description()).isEqualTo("Light & fluffy");
        assertThat(recipe.imageUrl()).isEqualTo("https://food.example/img/pancakes.jpg");
        assertThat(recipe.sourceUrl()).isEqualTo(PAGE.toString());
        assertThat(recipe.servings()).isEqualTo(4);
        assertThat(recipe.prepTimeMinutes()).isEqualTo(10);
        assertThat(recipe.cookTimeMinutes()).isEqualTo(80);
        assertThat(recipe.categories()).containsExactlyInAnyOrder(RecipeCategory.BREAKFAST, RecipeCategory.DINNER);
        assertThat(recipe.ingredients()).containsExactly("2 cups flour", "1 egg");
        assertThat(recipe.steps()).containsExactly("Mix.", "Rest.", "Fry.");
    }

    @Test
    void splitsInstructionsWrittenAsOneText() {
        RecipeImportResponse recipe = parse("""
                {"@type": "Recipe", "name": "Soup", "recipeInstructions": "<p>Chop.</p><p>Boil.</p>Serve
                hot.", "cookTime": "soon", "image": "javascript:alert(1)"}""");

        assertThat(recipe.steps()).containsExactly("Chop.", "Boil.", "Serve", "hot.");
        assertThat(recipe.cookTimeMinutes()).isNull();
        assertThat(recipe.imageUrl()).isNull();
        assertThat(recipe.ingredients()).isEmpty();
    }

    @Test
    void skipsBrokenDataAndReportsPagesWithoutARecipe() {
        assertThat(parser.parse(script("{broken") + script("[{\"@type\":\"Recipe\",\"name\":\"Soup\"}]"), PAGE).title())
                .isEqualTo("Soup");
        assertThatThrownBy(() -> parse("{\"@type\": \"Article\", \"name\": \"News\"}"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("couldn't find a recipe");
    }

    private RecipeImportResponse parse(String jsonLd) {
        return parser.parse("<html>" + script(jsonLd) + "</html>", PAGE);
    }

    private static String script(String jsonLd) {
        return "<script type=\"application/ld+json\" class=\"x\">" + jsonLd + "</script>";
    }
}
