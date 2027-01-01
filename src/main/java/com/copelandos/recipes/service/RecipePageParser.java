package com.copelandos.recipes.service;

import com.copelandos.recipes.dto.RecipeImportResponse;
import com.copelandos.recipes.entity.RecipeCategory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.net.URI;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the schema.org Recipe that recipe sites embed in their pages for search engines.
 */
@Component
public class RecipePageParser {

    private static final Pattern JSON_LD = Pattern.compile(
            "<script[^>]*application/ld\\+json[^>]*>(.*?)</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern LINE_BREAK = Pattern.compile(
            "<br\\s*/?>|</(?:p|li|div)>|\\R", Pattern.CASE_INSENSITIVE);
    private static final Pattern TAG = Pattern.compile("<[^>]+>");
    private static final Pattern NUMBER = Pattern.compile("\\d{1,4}");
    private static final Pattern DURATION = Pattern.compile(
            "P(?:\\d+Y)?(?:\\d+M)?(?:(\\d{1,3})D)?(?:T(?:(\\d{1,4})H)?(?:(\\d{1,5})M)?(?:[\\d.]+S)?)?");
    private static final int MAX_LINES = 200;

    // Some sites put raw line breaks inside their JSON strings.
    private final JsonMapper json = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
            .build();

    public RecipeImportResponse parse(String html, URI page) {
        Matcher scripts = JSON_LD.matcher(html);
        while (scripts.find()) {
            JsonNode recipe = findRecipe(readJson(scripts.group(1)));
            if (recipe != null) {
                return toResponse(recipe, page);
            }
        }
        throw new IllegalArgumentException(
                "We couldn't find a recipe on that page. You can still add it by hand.");
    }

    private JsonNode readJson(String text) {
        try {
            return json.readTree(text);
        } catch (JsonProcessingException ex) {
            return json.missingNode();
        }
    }

    private static JsonNode findRecipe(JsonNode node) {
        if (node.isObject()) {
            for (JsonNode type : asList(node.path("@type"))) {
                if ("Recipe".equalsIgnoreCase(type.asText()) && !text(node.path("name")).isEmpty()) {
                    return node;
                }
            }
        }
        for (JsonNode child : node) {
            JsonNode recipe = findRecipe(child);
            if (recipe != null) {
                return recipe;
            }
        }
        return null;
    }

    private static RecipeImportResponse toResponse(JsonNode recipe, URI page) {
        Integer prep = minutes(recipe.path("prepTime"));
        Integer cook = minutes(recipe.path("cookTime"));
        Integer total = minutes(recipe.path("totalTime"));
        if (cook == null && total != null && total >= (prep == null ? 0 : prep)) {
            cook = total - (prep == null ? 0 : prep);
        }

        List<String> ingredients = new ArrayList<>();
        for (JsonNode line : asList(recipe.path("recipeIngredient"))) {
            addLines(line.asText(), 255, ingredients);
        }
        List<String> steps = new ArrayList<>();
        addSteps(recipe.path("recipeInstructions"), steps);

        return new RecipeImportResponse(
                shorten(text(recipe.path("name")), 255),
                shorten(text(recipe.path("description")), 5000),
                servings(recipe.path("recipeYield")),
                prep,
                cook,
                image(recipe.path("image"), page),
                page.toString(),
                categories(recipe),
                ingredients,
                steps
        );
    }

    /** Steps come as plain text, a list of texts, steps with a text, or sections holding more steps. */
    private static void addSteps(JsonNode node, List<String> steps) {
        for (JsonNode item : asList(node)) {
            if (item.has("itemListElement")) {
                addSteps(item.path("itemListElement"), steps);
            } else if (item.isObject()) {
                JsonNode text = item.has("text") ? item.path("text") : item.path("name");
                addLines(text.asText(), 5000, steps);
            } else {
                addLines(item.asText(), 5000, steps);
            }
        }
    }

    private static void addLines(String raw, int maxLength, List<String> lines) {
        for (String part : LINE_BREAK.split(HtmlUtils.htmlUnescape(raw))) {
            String line = clean(part);
            if (!line.isEmpty() && lines.size() < MAX_LINES) {
                lines.add(shorten(line, maxLength));
            }
        }
    }

    private static Set<RecipeCategory> categories(JsonNode recipe) {
        Set<RecipeCategory> categories = EnumSet.noneOf(RecipeCategory.class);
        for (JsonNode node : asList(recipe.path("recipeCategory"))) {
            String text = node.asText().toUpperCase(Locale.ROOT);
            for (RecipeCategory category : RecipeCategory.values()) {
                if (text.contains(category.name())) {
                    categories.add(category);
                }
            }
            if (text.contains("MAIN")) {
                categories.add(RecipeCategory.DINNER);
            }
        }
        return categories;
    }

    private static String image(JsonNode node, URI page) {
        for (JsonNode item : asList(node)) {
            String url = item.isObject() ? item.path("url").asText() : item.asText();
            try {
                String resolved = page.resolve(url.trim()).toString();
                if (!url.isBlank() && resolved.matches("https?://.+") && resolved.length() <= 2048) {
                    return resolved;
                }
            } catch (IllegalArgumentException ex) {
                // Not a usable address, try the next one.
            }
        }
        return null;
    }

    private static Integer servings(JsonNode node) {
        for (JsonNode item : asList(node)) {
            Matcher number = NUMBER.matcher(item.asText());
            if (number.find() && Integer.parseInt(number.group()) > 0) {
                return Integer.valueOf(number.group());
            }
        }
        return null;
    }

    private static Integer minutes(JsonNode node) {
        Matcher duration = DURATION.matcher(node.asText().trim());
        if (!duration.matches()) {
            return null;
        }
        int minutes = number(duration.group(1)) * 1440 + number(duration.group(2)) * 60 + number(duration.group(3));
        return minutes > 0 ? minutes : null;
    }

    private static int number(String digits) {
        return digits == null ? 0 : Integer.parseInt(digits);
    }

    private static Iterable<JsonNode> asList(JsonNode node) {
        return node.isArray() ? node : List.of(node);
    }

    private static String text(JsonNode node) {
        return clean(HtmlUtils.htmlUnescape(node.asText()));
    }

    /** Unescapes a second time because many sites escape their text twice. */
    private static String clean(String text) {
        return HtmlUtils.htmlUnescape(TAG.matcher(text).replaceAll(" "))
                .replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static String shorten(String text, int maxLength) {
        return text.length() > maxLength ? text.substring(0, maxLength) : text;
    }
}
