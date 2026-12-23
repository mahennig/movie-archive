package de.hennig.moviearchive.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ConfigurableFilterDataProvider;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.data.provider.Query;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;
import de.hennig.moviearchive.domain.Movie;
import de.hennig.moviearchive.domain.MovieFilter;
import de.hennig.moviearchive.services.MovieService;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Filmdatenbank")
@PermitAll
@Slf4j
public class MovieView extends VerticalLayout {

    private static final List<String> INITIALS = Stream.concat(
            Stream.of(MovieFilter.DIGIT_INITIAL),
            IntStream.rangeClosed('A', 'Z').mapToObj(c -> String.valueOf((char) c))).toList();

    private final MovieService movieService;
    private final Grid<Movie> grid = new Grid<>(Movie.class, false);
    private final MovieForm form = new MovieForm();
    private final ConfigurableFilterDataProvider<Movie, Void, MovieFilter> dataProvider;
    private MovieFilter filter = MovieFilter.empty();

    public MovieView(MovieService movieService) {
        this.movieService = movieService;
        setSizeFull();

        dataProvider = DataProvider.<Movie, MovieFilter>fromFilteringCallbacks(
                        query -> movieService.find(query.getFilter().orElse(null),
                                VaadinSpringDataHelpers.toSpringPageRequest(query)).stream(),
                        query -> Math.toIntExact(movieService.count(query.getFilter().orElse(null))))
                .withConfigurableFilter();

        configureGrid();
        configureForm();

        add(createToolbar(), grid, form);
        setFlexGrow(1, grid);
        closeEditor();
    }

    private HorizontalLayout createToolbar() {
        ComboBox<String> initial = new ComboBox<>();
        initial.setPlaceholder("Initiale");
        initial.setItems(INITIALS);
        initial.setClearButtonVisible(true);
        initial.setWidth("8em");
        initial.addValueChangeListener(e -> applyFilter(filter.withInitial(e.getValue())));

        TextField search = new TextField();
        search.setPlaceholder("Titel & Personen");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setWidth("16em");
        search.addValueChangeListener(e -> applyFilter(filter.withSearchText(e.getValue())));

        TextField genre = new TextField();
        genre.setPlaceholder("Genre");
        genre.setClearButtonVisible(true);
        genre.setValueChangeMode(ValueChangeMode.LAZY);
        genre.addValueChangeListener(e -> applyFilter(filter.withGenre(e.getValue())));

        Button random = new Button(VaadinIcon.LIGHTBULB.create(), e -> selectRandomMovie());
        random.setTooltipText("Zufälligen Film vorschlagen");
        random.setAriaLabel("Zufälligen Film vorschlagen");

        Button add = new Button("Neuen Film hinzufügen", VaadinIcon.PLUS.create(), e -> editMovie(new Movie()));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(initial, search, genre, random, add);
        toolbar.setWidthFull();
        toolbar.setAlignItems(FlexComponent.Alignment.BASELINE);
        toolbar.setWrap(true);
        return toolbar;
    }

    private void configureGrid() {
        grid.setSizeFull();
        Grid.Column<Movie> title = grid.addColumn(Movie::getTitle).setHeader("Titel")
                .setSortProperty("title", "year").setTooltipGenerator(Movie::getTitle)
                .setFlexGrow(2).setResizable(true);
        grid.addColumn(Movie::getDirectors).setHeader("Regisseur").setSortProperty("directors").setResizable(true);
        grid.addColumn(Movie::getYear).setHeader("Jahr").setSortProperty("year").setAutoWidth(true)
                .setTextAlign(ColumnTextAlign.END);
        grid.addColumn(Movie::getCountry).setHeader("Land").setSortProperty("country").setAutoWidth(true);
        grid.addColumn(Movie::getCast).setHeader("Schauspieler").setSortProperty("cast").setFlexGrow(2)
                .setResizable(true);
        grid.addColumn(Movie::getGenres).setHeader("Genre").setSortProperty("genres").setResizable(true);
        grid.addColumn(Movie::getFolder).setHeader("Ordner").setSortProperty("folder").setAutoWidth(true);
        grid.addColumn(Movie::getPage).setHeader("Seite").setSortProperty("page").setAutoWidth(true);

        grid.setMultiSort(true, Grid.MultiSortPriority.APPEND);
        grid.setItems(dataProvider);
        grid.sort(GridSortOrder.asc(title).build());
        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) {
                editMovie(e.getValue());
            } else if (e.isFromClient()) {
                closeEditor();
            }
        });
    }

    private void configureForm() {
        form.addSaveListener(e -> save(e.getMovie()));
        form.addDeleteListener(e -> confirmDelete(e.getMovie()));
        form.addCloseListener(e -> closeEditor());
    }

    private void applyFilter(MovieFilter newFilter) {
        filter = newFilter;
        dataProvider.setFilter(filter);
    }

    private void editMovie(Movie movie) {
        form.setMovie(movie);
        form.setVisible(true);
    }

    private void closeEditor() {
        form.setMovie(null);
        form.setVisible(false);
        grid.asSingleSelect().clear();
    }

    private void save(Movie movie) {
        try {
            movieService.save(movie);
            dataProvider.refreshAll();
            closeEditor();
            notify("Gespeichert.", NotificationVariant.LUMO_SUCCESS);
        } catch (DataAccessException ex) {
            log.error("Saving {} failed", movie, ex);
            // The form has already written its values into the grid item: show the stored ones again.
            dataProvider.refreshAll();
            notify("Speichern nicht möglich.", NotificationVariant.LUMO_ERROR);
        }
    }

    private void confirmDelete(Movie movie) {
        ConfirmDialog dialog = new ConfirmDialog(
                "Film löschen?",
                "„%s“ wird endgültig gelöscht.".formatted(movie.getTitle()),
                "Löschen", e -> delete(movie),
                "Abbrechen", e -> { });
        dialog.setConfirmButtonTheme("error primary");
        dialog.open();
    }

    private void delete(Movie movie) {
        try {
            movieService.delete(movie);
            dataProvider.refreshAll();
            closeEditor();
            notify("Gelöscht.", NotificationVariant.LUMO_SUCCESS);
        } catch (DataAccessException ex) {
            log.error("Deleting {} failed", movie, ex);
            notify("Löschen nicht möglich.", NotificationVariant.LUMO_ERROR);
        }
    }

    private void selectRandomMovie() {
        movieService.findRandom(filter, currentSort()).ifPresentOrElse(random -> {
            log.info("Random movie: {}", random.movie());
            grid.select(random.movie());
            // scrollToItem would need an item index provider, because the grid loads lazily
            grid.scrollToIndex(random.index());
        }, () -> {
            closeEditor();
            notify("Es wurde kein Film gefunden. Bitte entfernen Sie gegebenenfalls Filter.",
                    NotificationVariant.LUMO_CONTRAST);
        });
    }

    private Sort currentSort() {
        return VaadinSpringDataHelpers.toSpringDataSort(new Query<Movie, MovieFilter>(
                0, 1, grid.getDataCommunicator().getBackEndSorting(), null, filter));
    }

    private static void notify(String text, NotificationVariant variant) {
        Notification.show(text, 3000, Notification.Position.BOTTOM_START).addThemeVariants(variant);
    }
}
