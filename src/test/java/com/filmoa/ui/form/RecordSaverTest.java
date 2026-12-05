package com.filmoa.ui.form;

import com.filmoa.data.SampleMovieRepository;
import com.filmoa.data.TestMovies;
import com.filmoa.model.MovieDraft;
import com.filmoa.model.Platform;
import com.filmoa.model.ViewingDraft;
import com.filmoa.ui.form.RecordSaver.Choice;
import com.filmoa.ui.form.RecordSaver.Duplicate;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordSaverTest {

    private final SampleMovieRepository repo = TestMovies.repository();
    private final ViewingDraft viewing =
            new ViewingDraft(LocalDate.of(2026, 12, 1), Platform.NETFLIX, 8, "세 번째", null);
    private final List<Duplicate> asked = new ArrayList<>();

    private Function<Duplicate, Choice> answer(Choice choice) {
        return duplicate -> {
            asked.add(duplicate);
            return choice;
        };
    }

    private static MovieDraft movie(String title, Integer year, Long tmdbId) {
        return new MovieDraft(title, year, List.of(), null, tmdbId);
    }

    @Test
    void addsViewingToExistingMovie() {
        OptionalLong id = RecordSaver.save(repo, movie("인셉션", 2010, null), viewing, answer(Choice.ADD_TO_EXISTING));

        assertEquals(1, id.orElseThrow());
        assertEquals(12, repo.findAll().size());
        assertEquals(3, repo.findViewings(1).size());
        assertFalse(asked.getFirst().sameTmdb());
    }

    @Test
    void savesNothingWhenCancelled() {
        OptionalLong id = RecordSaver.save(repo, movie("인셉션", 2010, null), viewing, answer(Choice.CANCEL));

        assertTrue(id.isEmpty());
        assertEquals(12, repo.findAll().size());
        assertEquals(2, repo.findViewings(1).size());
    }

    @Test
    void savesSeparateMovieWhenUserSaysItIsDifferent() {
        RecordSaver.save(repo, movie("인셉션", 2010, null), viewing, answer(Choice.SAVE_AS_NEW));

        assertEquals(13, repo.findAll().size());
        assertEquals(2, repo.findViewings(1).size());
    }

    @Test
    void doesNotAskForNewMovie() {
        RecordSaver.save(repo, movie("인셉션", 1999, null), viewing, answer(Choice.CANCEL));

        assertTrue(asked.isEmpty());
        assertEquals(13, repo.findAll().size());
    }

    @Test
    void blankYearMatchesByTitleIgnoringSpacesAndPicksFirstSaved() {
        repo.saveNew(movie("헤어질 결심", 1990, null), viewing);

        RecordSaver.save(repo, movie("헤어질결심", null, null), viewing, answer(Choice.CANCEL));

        assertEquals(5, asked.getFirst().movie().id());
    }

    @Test
    void sameTmdbMovieCannotBeSavedAsNew() {
        repo.updateMovie(1, movie("인셉션", 2010, 27205L));

        OptionalLong id = RecordSaver.save(repo, movie("Inception", 2010, 27205L), viewing, answer(Choice.SAVE_AS_NEW));

        assertTrue(asked.getFirst().sameTmdb());
        assertTrue(id.isEmpty());
        assertEquals(12, repo.findAll().size());
    }
}
