package de.hennig.moviearchive.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Movie {

    public Movie(String title) {
        this.title = title;
    }

    /**
     * {@code null} until the movie has been persisted.
     * Uses the legacy {@code hibernate_sequence} so existing databases keep their ids.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "movie_seq")
    @SequenceGenerator(name = "movie_seq", sequenceName = "hibernate_sequence", allocationSize = 1)
    @Column(name = "MOVIE_ID")
    private Long id;

    @NotBlank(message = "Bitte geben Sie einen Titel ein.")
    @Size(max = 255)
    @Column(name = "TITLE")
    private String title;

    @Size(max = 255)
    @Column(name = "DIRECTORS")
    private String directors;

    @Size(max = 255)
    @Column(name = "CAST")
    private String cast;

    @Column(name = "YEAR")
    private Integer year;

    @Size(max = 255)
    @Column(name = "COUNTRY")
    private String country;

    @Size(max = 255)
    @Column(name = "GENRE")
    private String genres;

    @Size(max = 1024)
    @Column(name = "DESCRIPTION", length = 1024)
    private String description;

    @PositiveOrZero(message = "Bitte eine positive Zahl eingeben.")
    @Column(name = "RUNNING_TIME")
    private Integer runningTime;

    @Size(max = 50)
    @Column(name = "FOLDER", length = 50)
    private String folder;

    @Size(max = 50)
    @Column(name = "PAGE", length = 50)
    private String page;

    @Size(max = 255)
    @Column(name = "TAG")
    private String tags;

    public boolean isPersisted() {
        return id != null;
    }

    /** Identity is the database id; unsaved movies are only equal to themselves. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof Movie other && id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }
}
