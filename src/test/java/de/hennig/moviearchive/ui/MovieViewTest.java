package de.hennig.moviearchive.ui;

import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.browserless.ViewPackages;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.SortDirection;
import de.hennig.moviearchive.domain.Movie;
import de.hennig.moviearchive.repositories.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThat;

/** Clicks through the view on the server side, without a browser. */
@SpringBootTest
@WithMockUser
@ViewPackages(classes = MovieView.class)
class MovieViewTest extends SpringBrowserlessTest {

    @Autowired
    MovieRepository repository;

    @BeforeEach
    void openView() {
        repository.deleteAll();
        repository.save(new Movie("Alien"));
        repository.save(new Movie("Blade Runner"));
        repository.save(new Movie("Zorro"));
        navigate(MovieView.class);
    }

    @Test
    void listsMoviesByTitle() {
        assertThat(test(grid()).size()).isEqualTo(3);
        assertThat(test(grid()).getRow(0).getTitle()).isEqualTo("Alien");
    }

    @Test
    void searchFiltersTheGrid() {
        test(find(TextField.class).withPlaceholder("Titel & Personen").single()).setValue("blade");
        assertThat(test(grid()).size()).isEqualTo(1);
    }

    @Test
    void randomMovieIsSelectedAndOpened() {
        test(find(Button.class).withAriaLabel("Zufälligen Film vorschlagen").single()).click();

        Movie selected = grid().asSingleSelect().getValue();
        assertThat(selected).isNotNull();
        assertThat(titleField().getValue()).isEqualTo(selected.getTitle());
    }

    @Test
    void randomMovieWorksWithAnotherSortOrder() {
        test(grid()).sortByColumn(0, SortDirection.DESCENDING);
        test(find(Button.class).withAriaLabel("Zufälligen Film vorschlagen").single()).click();
        assertThat(grid().asSingleSelect().getValue()).isNotNull();
    }

    @Test
    void editsAndSavesAMovie() {
        test(grid()).clickRow(2);
        test(titleField()).setValue("Zorro (1940)");
        test(button("Speichern")).click();
        assertThat(repository.findAll()).extracting(Movie::getTitle).contains("Zorro (1940)").doesNotContain("Zorro");
    }

    @Test
    void titleIsRequired() {
        test(button("Neuen Film hinzufügen")).click();
        assertThat(button("Speichern").isEnabled()).isFalse();
    }

    @Test
    void deletesOnlyAfterConfirmation() {
        test(grid()).clickRow(0);
        test(button("Löschen")).click();
        assertThat(repository.count()).isEqualTo(3);

        test(find(ConfirmDialog.class).single()).confirm();
        assertThat(repository.findAll()).extracting(Movie::getTitle).containsExactlyInAnyOrder("Blade Runner", "Zorro");
    }

    @SuppressWarnings("unchecked")
    private Grid<Movie> grid() {
        return find(Grid.class).single();
    }

    private TextField titleField() {
        return find(TextField.class).withLabel("Titel").single();
    }

    private Button button(String text) {
        return find(Button.class).withText(text).single();
    }
}
