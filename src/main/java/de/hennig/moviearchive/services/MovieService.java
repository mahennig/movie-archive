package de.hennig.moviearchive.services;

import de.hennig.moviearchive.domain.Movie;
import de.hennig.moviearchive.domain.MovieFilter;
import de.hennig.moviearchive.repositories.MovieRepository;
import de.hennig.moviearchive.repositories.MovieSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class MovieService {

    /** Secondary sort key so paging stays stable. */
    private static final Sort TIE_BREAKER = Sort.by("id");

    private final MovieRepository movieRepository;

    public List<Movie> find(MovieFilter filter, Pageable pageable) {
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : Sort.by("title");
        Pageable stable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort.and(TIE_BREAKER));
        return movieRepository.findAll(MovieSpecifications.matching(filter), stable).getContent();
    }

    public long count(MovieFilter filter) {
        return movieRepository.count(MovieSpecifications.matching(filter));
    }

    /**
     * A random movie and its position in the filtered list.
     *
     * @param index row of the movie when the list is sorted like {@link #find} sorts it
     */
    public record RandomMovie(Movie movie, int index) {
    }

    /** A random movie matching the filter, if any; {@code sort} is the order the index refers to. */
    public Optional<RandomMovie> findRandom(MovieFilter filter, Sort sort) {
        long count = count(filter);
        if (count == 0) {
            return Optional.empty();
        }
        int index = (int) ThreadLocalRandom.current().nextLong(count);
        return find(filter, PageRequest.of(index, 1, sort)).stream().findFirst()
                .map(movie -> new RandomMovie(movie, index));
    }

    @Transactional
    public Movie save(Movie movie) {
        log.info("Save movie {}", movie);
        return movieRepository.save(movie);
    }

    @Transactional
    public void delete(Movie movie) {
        log.info("Delete movie {}", movie);
        if (movie.isPersisted()) {
            movieRepository.deleteById(movie.getId());
        }
    }
}
