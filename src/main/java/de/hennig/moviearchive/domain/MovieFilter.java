package de.hennig.moviearchive.domain;

/**
 * Grid filter. Empty values mean "no restriction".
 *
 * @param searchText matches title, directors or cast (contains, ignore case)
 * @param initial    first letter of the title, or {@code #} for titles starting with a digit
 * @param genre      matches genre (contains, ignore case)
 */
public record MovieFilter(String searchText, String initial, String genre) {

    public static final String DIGIT_INITIAL = "#";

    public static MovieFilter empty() {
        return new MovieFilter(null, null, null);
    }

    public MovieFilter withSearchText(String value) {
        return new MovieFilter(value, initial, genre);
    }

    public MovieFilter withInitial(String value) {
        return new MovieFilter(searchText, value, genre);
    }

    public MovieFilter withGenre(String value) {
        return new MovieFilter(searchText, initial, value);
    }
}
