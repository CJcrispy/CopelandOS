package com.copelandos.lookup.service;

import com.copelandos.books.entity.BookGenre;
import com.copelandos.games.entity.GameGenre;
import com.copelandos.games.entity.Platform;
import com.copelandos.lookup.dto.BookMatch;
import com.copelandos.lookup.dto.GameMatch;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LookupServiceTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private JsonNode json(String text) throws Exception {
        return mapper.readTree(text.replace('\'', '"'));
    }

    @Test
    void readsOpenLibraryResults() throws Exception {
        List<BookMatch> books = LookupService.toBooks(json("""
                {'docs': [
                  {'title': 'Project Hail Mary', 'author_name': ['Andy Weir'], 'cover_i': 10587946,
                   'first_publish_year': 2021, 'subject': ['History of science', 'Science fiction']},
                  {'title': 'No cover', 'subject': ['Cooking']},
                  {'title': 'Hyphenated', 'subject': ['hard science-fiction']},
                  {'author_name': ['Nobody']}
                ]}
                """));

        assertThat(books).containsExactly(
                new BookMatch("Project Hail Mary", null, "Andy Weir",
                        "https://covers.openlibrary.org/b/id/10587946-L.jpg", BookGenre.SCIENCE_FICTION, 2021),
                new BookMatch("No cover", null, null, null, BookGenre.OTHER, null),
                new BookMatch("Hyphenated", null, null, null, BookGenre.SCIENCE_FICTION, null));
    }

    @Test
    void readsRawgResults() throws Exception {
        List<GameMatch> games = LookupService.toGames(json("""
                {'results': [
                  {'name': 'Hades', 'released': '2020-09-17', 'background_image': 'https://media.rawg.io/h.jpg',
                   'genres': [{'slug': 'action'}, {'slug': 'role-playing-games-rpg'}],
                   'platforms': [{'platform': {'slug': 'pc'}}, {'platform': {'slug': 'ios'}},
                                 {'platform': {'slug': 'android'}}, {'platform': {'slug': 'macos'}}]},
                  {'name': 'Untitled', 'released': 'soon', 'genres': [{'slug': 'card'}]}
                ]}
                """));

        assertThat(games).containsExactly(
                new GameMatch("Hades", LocalDate.of(2020, 9, 17), "https://media.rawg.io/h.jpg", GameGenre.RPG,
                        List.of(Platform.PC, Platform.MOBILE)),
                new GameMatch("Untitled", null, null, GameGenre.OTHER, List.of()));
    }

    @Test
    void refusesEmptySearchesAndGamesWithoutAKey() {
        LookupService service = new LookupService(RestClient.builder(), "");

        assertThatThrownBy(() -> service.findBooks("  ")).hasMessageContaining("Type a name");
        assertThatThrownBy(() -> service.findBooks("x".repeat(201))).hasMessageContaining("Type a name");
        assertThatThrownBy(() -> service.findGames("Hades")).hasMessageContaining("isn't set up");
    }
}
