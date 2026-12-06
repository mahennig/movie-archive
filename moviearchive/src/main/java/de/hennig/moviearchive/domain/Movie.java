package de.hennig.moviearchive.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Movie implements Serializable {

    private static final long serialVersionUID = 1L;

    public Movie(String title) {
        this.title = title;
    }

    /** {@code null} until the movie has been persisted. */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "MOVIE_ID")
    private Long id;

    @NotNull(message = "Bitte geben Sie einen Titel ein.")
    @Column(name = "TITLE")
    private String title;

    @Column(name = "DIRECTORS")
    private String directors;

    @Column(name = "CAST")
    private String cast;

    @Column(name = "YEAR")
    private Integer year;

    @Column(name = "COUNTRY")
    private String country;

    @Column(name = "GENRE")
    private String genres;

    @Column(name = "DESCRIPTION", length = 1024)
    private String description;

    @Column(name = "RUNNING_TIME")
    private Integer runningTime;

    @Column(name = "FOLDER", length = 50)
    private String folder;

    @Column(name = "PAGE", length = 50)
    private String page;

    @Column(name = "TAG")
    private String tags;

    public boolean isPersisted() {
        return id != null;
    }

    /** Identity is the database id; unsaved movies are only equal to themselves. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movie)) return false;
        Movie other = (Movie) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }
}
