package com.copelandos.lookup.service;

import com.copelandos.books.entity.BookGenre;
import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.Platform;
import com.copelandos.lookup.dto.BookMatch;
import com.copelandos.lookup.dto.GameMatch;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Finds books (Open Library, free) and games (RAWG, free key) by name so the add form can be filled in.
 */
@Service
public class LookupService {

    private static final int MAX_MATCHES = 8;
    private static final int MAX_QUERY_LENGTH = 200;
    private static final String UNAVAILABLE =
            "Search isn't working right now. You can still fill in the details by hand.";

    /** Checked in order, so specific genres win over broad ones such as history. */
    private static final Map<String, BookGenre> BOOK_SUBJECTS = new LinkedHashMap<>();

    static {
        BOOK_SUBJECTS.put("manga", BookGenre.MANGA);
        BOOK_SUBJECTS.put("comic", BookGenre.COMIC);
        BOOK_SUBJECTS.put("graphic novel", BookGenre.COMIC);
        BOOK_SUBJECTS.put("science fiction", BookGenre.SCIENCE_FICTION);
        BOOK_SUBJECTS.put("fantasy", BookGenre.FANTASY);
        BOOK_SUBJECTS.put("horror", BookGenre.HORROR);
        BOOK_SUBJECTS.put("thriller", BookGenre.THRILLER);
        BOOK_SUBJECTS.put("mystery", BookGenre.MYSTERY);
        BOOK_SUBJECTS.put("detective", BookGenre.MYSTERY);
        BOOK_SUBJECTS.put("romance", BookGenre.ROMANCE);
        BOOK_SUBJECTS.put("love stories", BookGenre.ROMANCE);
        BOOK_SUBJECTS.put("biography", BookGenre.BIOGRAPHY);
        BOOK_SUBJECTS.put("programming", BookGenre.PROGRAMMING);
        BOOK_SUBJECTS.put("computer", BookGenre.PROGRAMMING);
        BOOK_SUBJECTS.put("history", BookGenre.HISTORY);
    }

    /** RAWG genre slugs, specific first: almost every game is also tagged action or adventure. */
    private static final Map<String, GameGenre> GAME_GENRES = new LinkedHashMap<>();

    static {
        GAME_GENRES.put("role-playing-games-rpg", GameGenre.RPG);
        GAME_GENRES.put("shooter", GameGenre.SHOOTER);
        GAME_GENRES.put("platformer", GameGenre.PLATFORMER);
        GAME_GENRES.put("puzzle", GameGenre.PUZZLE);
        GAME_GENRES.put("fighting", GameGenre.FIGHTING);
        GAME_GENRES.put("strategy", GameGenre.STRATEGY);
        GAME_GENRES.put("simulation", GameGenre.SIMULATION);
        GAME_GENRES.put("sports", GameGenre.SPORTS);
        GAME_GENRES.put("racing", GameGenre.RACING);
        GAME_GENRES.put("adventure", GameGenre.ADVENTURE);
        GAME_GENRES.put("action", GameGenre.ACTION);
    }

    private static final Map<String, Platform> PLATFORMS = Map.of(
            "pc", Platform.PC,
            "playstation5", Platform.PS5,
            "playstation4", Platform.PS4,
            "xbox-series-x", Platform.XBOX_SERIES,
            "xbox-one", Platform.XBOX_ONE,
            "nintendo-switch", Platform.SWITCH,
            "ios", Platform.MOBILE,
            "android", Platform.MOBILE
    );

    private final RestClient restClient;
    private final String rawgApiKey;

    public LookupService(
            RestClient.Builder builder,
            @Value("${copelandos.lookup.rawg-api-key:}") String rawgApiKey
    ) {
        SimpleClientHttpRequestFactory timeouts = new SimpleClientHttpRequestFactory();
        timeouts.setConnectTimeout(Duration.ofSeconds(5));
        timeouts.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = builder.requestFactory(timeouts)
                .defaultHeader("User-Agent", "CopelandOS/1.0")
                .build();
        this.rawgApiKey = rawgApiKey;
    }

    public List<BookMatch> findBooks(String query) {
        return toBooks(fetch(
                "https://openlibrary.org/search.json?q={q}&limit={limit}"
                        + "&fields=title,subtitle,author_name,cover_i,subject,first_publish_year",
                checked(query), MAX_MATCHES));
    }

    public List<GameMatch> findGames(String query) {
        String q = checked(query);
        if (rawgApiKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Game search isn't set up yet. You can still fill in the details by hand.");
        }
        return toGames(fetch(
                "https://api.rawg.io/api/games?key={key}&search={q}&page_size={limit}",
                rawgApiKey, q, MAX_MATCHES));
    }

    private static String checked(String query) {
        String q = query == null ? "" : query.trim();
        if (q.isEmpty() || q.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException("Type a name to search for.");
        }
        return q;
    }

    /** Template variables are encoded by RestClient, so a query can't change the URL. */
    private JsonNode fetch(String uriTemplate, Object... variables) {
        try {
            JsonNode body = restClient.get().uri(uriTemplate, variables).retrieve().body(JsonNode.class);
            if (body == null) {
                throw new IllegalArgumentException(UNAVAILABLE);
            }
            return body;
        } catch (RestClientException ex) {
            // Not logged: the message holds the request URL, which carries the RAWG key.
            throw new IllegalArgumentException(UNAVAILABLE);
        }
    }

    static List<BookMatch> toBooks(JsonNode body) {
        List<BookMatch> matches = new ArrayList<>();
        for (JsonNode doc : body.path("docs")) {
            String title = text(doc, "title");
            if (title == null) {
                continue;
            }
            List<String> authors = new ArrayList<>();
            doc.path("author_name").forEach(name -> authors.add(name.asText()));
            JsonNode cover = doc.path("cover_i");
            JsonNode year = doc.path("first_publish_year");
            matches.add(new BookMatch(
                    title,
                    text(doc, "subtitle"),
                    authors.isEmpty() ? null : String.join(", ", authors.subList(0, Math.min(3, authors.size()))),
                    cover.canConvertToLong() ? "https://covers.openlibrary.org/b/id/" + cover.asLong() + "-L.jpg" : null,
                    bookGenre(doc.path("subject")),
                    year.canConvertToInt() ? year.asInt() : null
            ));
        }
        return matches;
    }

    static List<GameMatch> toGames(JsonNode body) {
        List<GameMatch> matches = new ArrayList<>();
        for (JsonNode result : body.path("results")) {
            String title = text(result, "name");
            if (title == null) {
                continue;
            }
            List<String> genreSlugs = new ArrayList<>();
            result.path("genres").forEach(genre -> genreSlugs.add(genre.path("slug").asText()));
            List<Platform> platforms = new ArrayList<>();
            for (JsonNode entry : result.path("platforms")) {
                Platform platform = PLATFORMS.get(entry.path("platform").path("slug").asText());
                if (platform != null && !platforms.contains(platform)) {
                    platforms.add(platform);
                }
            }
            matches.add(new GameMatch(
                    title,
                    date(text(result, "released")),
                    text(result, "background_image"),
                    GAME_GENRES.entrySet().stream()
                            .filter(genre -> genreSlugs.contains(genre.getKey()))
                            .map(Map.Entry::getValue)
                            .findFirst()
                            .orElse(GameGenre.OTHER),
                    platforms
            ));
        }
        return matches;
    }

    private static BookGenre bookGenre(JsonNode subjects) {
        List<String> lower = new ArrayList<>();
        // Open Library writes both "science fiction" and "science-fiction".
        subjects.forEach(subject -> lower.add(subject.asText().toLowerCase(Locale.ROOT).replace('-', ' ')));
        for (Map.Entry<String, BookGenre> entry : BOOK_SUBJECTS.entrySet()) {
            if (lower.stream().anyMatch(subject -> subject.contains(entry.getKey()))) {
                return entry.getValue();
            }
        }
        return BookGenre.OTHER;
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isTextual() && !value.asText().isBlank() ? value.asText().trim() : null;
    }

    private static LocalDate date(String value) {
        try {
            return value == null ? null : LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
