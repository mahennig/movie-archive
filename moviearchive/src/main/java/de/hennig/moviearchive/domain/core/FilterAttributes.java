package de.hennig.moviearchive.domain.core;

public class FilterAttributes {

    String searchText;

    String capital;

    String genre;

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public boolean isSearchTextEmpty() {
        return isEmpty(searchText);
    }

    public boolean isCapitalEmpty() {
        return isEmpty(capital);
    }

    public boolean isGenreEmpty() {
        return isEmpty(genre);
    }

    public boolean hasFilters() {
        return !isSearchTextEmpty() || !isCapitalEmpty() || !isGenreEmpty();
    }

    public String getSearchText() {
        return searchText;
    }

    public FilterAttributes setSearchText(String searchText) {
        this.searchText = searchText;
        return this;
    }

    public String getCapital() {
        return capital;
    }

    public FilterAttributes setCapital(String capital) {
        this.capital = capital;
        return this;
    }

    public String getGenre() {
        return genre;
    }

    public FilterAttributes setGenre(String genre) {
        this.genre = genre;
        return this;
    }
}
