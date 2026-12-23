package de.hennig.moviearchive.services;

import de.hennig.moviearchive.domain.Movie;
import de.hennig.moviearchive.domain.MovieFilter;
import de.hennig.moviearchive.repositories.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MovieServiceTest {

    @Autowired
    MovieService service;

    @Autowired
    MovieRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        service.save(movie("Alien", "Ridley Scott", "Sigourney Weaver", "Science-Fiction, Horror", 1979));
        service.save(movie("Blade Runner", "Ridley Scott", "Harrison Ford", "Science-Fiction", 1982));
        service.save(movie("2001: Odyssee im Weltraum", "Stanley Kubrick", "Keir Dullea", "Science-Fiction", 1968));
        service.save(movie("Zorro", "Rouben Mamoulian", "Tyrone Power", "Abenteuer", 1940));
        service.save(movie("100%_Wolf", "Alexs Stadermann", "Jai Courtney", "Animation", 2020));
    }

    @Test
    void savedMovieGetsId() {
        Movie saved = service.save(new Movie("Neu"));
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.isPersisted()).isTrue();
    }

    @Test
    void searchTextMatchesTitleDirectorAndCastIgnoringCase() {
        assertThat(titles(MovieFilter.empty().withSearchText("RIDLEY"))).containsExactly("Alien", "Blade Runner");
        assertThat(titles(MovieFilter.empty().withSearchText("ford"))).containsExactly("Blade Runner");
        assertThat(titles(MovieFilter.empty().withSearchText("odyssee"))).containsExactly("2001: Odyssee im Weltraum");
    }

    @Test
    void searchTextTreatsWildcardsLiterally() {
        assertThat(titles(MovieFilter.empty().withSearchText("%_"))).containsExactly("100%_Wolf");
        assertThat(titles(MovieFilter.empty().withSearchText("_"))).containsExactly("100%_Wolf");
    }

    @Test
    void initialFiltersByFirstLetterOrDigit() {
        assertThat(titles(MovieFilter.empty().withInitial("a"))).containsExactly("Alien");
        assertThat(titles(MovieFilter.empty().withInitial("#"))).containsExactly("100%_Wolf", "2001: Odyssee im Weltraum");
    }

    @Test
    void filtersCombine() {
        MovieFilter filter = MovieFilter.empty().withSearchText("ridley").withGenre("horror");
        assertThat(titles(filter)).containsExactly("Alien");
        assertThat(service.count(filter)).isEqualTo(1);
    }

    @Test
    void sortsAndPagesInDatabase() {
        List<Movie> page = service.find(MovieFilter.empty(), PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "year")));
        assertThat(page).extracting(Movie::getTitle).containsExactly("Alien", "2001: Odyssee im Weltraum");
    }

    @Test
    void randomMovieRespectsFilter() {
        assertThat(service.findRandom(MovieFilter.empty().withInitial("z"), Sort.unsorted())).get()
                .extracting(random -> random.movie().getTitle()).isEqualTo("Zorro");
        assertThat(service.findRandom(MovieFilter.empty().withInitial("q"), Sort.unsorted())).isEmpty();
    }

    @RepeatedTest(5)
    void randomMovieIndexMatchesTheSortedList() {
        Sort byYear = Sort.by(Sort.Direction.DESC, "year");
        var random = service.findRandom(MovieFilter.empty(), byYear).orElseThrow();
        assertThat(service.find(MovieFilter.empty(), PageRequest.of(0, 50, byYear)).get(random.index()))
                .isEqualTo(random.movie());
    }

    @Test
    void deleteRemovesMovieAndIgnoresUnsaved() {
        Movie zorro = service.find(MovieFilter.empty().withInitial("z"), PageRequest.of(0, 1)).getFirst();
        service.delete(zorro);
        service.delete(new Movie("nie gespeichert"));
        assertThat(service.count(MovieFilter.empty())).isEqualTo(4);
    }

    private List<String> titles(MovieFilter filter) {
        return service.find(filter, PageRequest.of(0, 50)).stream().map(Movie::getTitle).toList();
    }

    private static Movie movie(String title, String director, String cast, String genres, int year) {
        Movie movie = new Movie(title);
        movie.setDirectors(director);
        movie.setCast(cast);
        movie.setGenres(genres);
        movie.setYear(year);
        return movie;
    }
}
