package de.hennig.moviearchive.repositories;

import de.hennig.moviearchive.domain.Movie;
import de.hennig.moviearchive.domain.MovieFilter;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MovieSpecifications {

    private MovieSpecifications() {
    }

    public static Specification<Movie> matching(MovieFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter == null) {
                return cb.and();
            }
            Expression<String> title = cb.lower(root.get("title"));

            if (hasText(filter.searchText())) {
                String pattern = containsPattern(filter.searchText());
                predicates.add(cb.or(
                        cb.like(title, pattern, '\\'),
                        cb.like(cb.lower(root.get("directors")), pattern, '\\'),
                        cb.like(cb.lower(root.get("cast")), pattern, '\\')));
            }

            if (hasText(filter.initial())) {
                String initial = filter.initial().trim();
                if (MovieFilter.DIGIT_INITIAL.equals(initial)) {
                    List<Predicate> digits = new ArrayList<>();
                    for (char c = '0'; c <= '9'; c++) {
                        digits.add(cb.like(title, c + "%"));
                    }
                    predicates.add(cb.or(digits.toArray(Predicate[]::new)));
                } else {
                    predicates.add(cb.like(title, escape(initial.toLowerCase(Locale.ROOT)) + "%", '\\'));
                }
            }

            if (hasText(filter.genre())) {
                predicates.add(cb.like(cb.lower(root.get("genres")), containsPattern(filter.genre()), '\\'));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private static String containsPattern(String text) {
        return "%" + escape(text.trim().toLowerCase(Locale.ROOT)) + "%";
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
