package de.hennig.moviearchive.ui;

import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.shared.Registration;
import de.hennig.moviearchive.domain.Movie;
import lombok.Getter;

/**
 * Edit form for a single movie. Fires {@link SaveEvent}, {@link DeleteEvent} and {@link CloseEvent}.
 */
public class MovieForm extends VerticalLayout {

    private final TextField title = new TextField("Titel");
    private final IntegerField year = new IntegerField("Jahr");
    private final IntegerField runningTime = new IntegerField("Laufzeit (min)");
    private final TextField directors = new TextField("Regisseur");
    private final TextField cast = new TextField("Schauspieler");
    private final TextField country = new TextField("Land");
    private final TextField genres = new TextField("Genre");
    private final TextField folder = new TextField("Ordner");
    private final TextField page = new TextField("Seite");
    private final TextArea description = new TextArea("Handlung");
    private final TextField tags = new TextField("Schlagwörter");

    private final Button save = new Button("Speichern", VaadinIcon.CHECK.create());
    private final Button discard = new Button("Verwerfen", VaadinIcon.ARROW_BACKWARD.create());
    private final Button delete = new Button("Löschen", VaadinIcon.TRASH.create());
    private final Button close = new Button("Abbrechen", VaadinIcon.CLOSE.create());

    private final BeanValidationBinder<Movie> binder = new BeanValidationBinder<>(Movie.class);
    private Movie movie;

    public MovieForm() {
        setPadding(false);
        binder.bindInstanceFields(this);
        title.setRequiredIndicatorVisible(true);
        year.setMin(1800);
        runningTime.setMin(0);
        description.setMaxLength(1024);

        FormLayout fields = new FormLayout(title, year, runningTime, directors, cast,
                country, genres, folder, page, tags, description);
        fields.setColspan(title, 2);
        fields.setColspan(description, 3);
        fields.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("1000px", 3));

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);

        save.addClickListener(e -> validateAndSave());
        discard.addClickListener(e -> binder.readBean(movie));
        delete.addClickListener(e -> fireEvent(new DeleteEvent(this, movie)));
        close.addClickListener(e -> fireEvent(new CloseEvent(this)));

        binder.addStatusChangeListener(e -> updateButtons());

        add(fields, new HorizontalLayout(save, discard, delete, close));
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
        binder.readBean(movie);
        updateButtons();
        if (movie != null) {
            title.focus();
        }
    }

    private void validateAndSave() {
        if (movie != null && binder.writeBeanIfValid(movie)) {
            fireEvent(new SaveEvent(this, movie));
        }
    }

    private void updateButtons() {
        boolean changes = binder.hasChanges();
        save.setEnabled(movie != null && changes && binder.isValid());
        discard.setEnabled(changes);
        delete.setEnabled(movie != null && movie.isPersisted());
    }

    @Getter
    public abstract static class MovieFormEvent extends ComponentEvent<MovieForm> {
        private final Movie movie;

        protected MovieFormEvent(MovieForm source, Movie movie) {
            super(source, false);
            this.movie = movie;
        }
    }

    public static class SaveEvent extends MovieFormEvent {
        SaveEvent(MovieForm source, Movie movie) {
            super(source, movie);
        }
    }

    public static class DeleteEvent extends MovieFormEvent {
        DeleteEvent(MovieForm source, Movie movie) {
            super(source, movie);
        }
    }

    public static class CloseEvent extends MovieFormEvent {
        CloseEvent(MovieForm source) {
            super(source, null);
        }
    }

    public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
    }

    public Registration addDeleteListener(ComponentEventListener<DeleteEvent> listener) {
        return addListener(DeleteEvent.class, listener);
    }

    public Registration addCloseListener(ComponentEventListener<CloseEvent> listener) {
        return addListener(CloseEvent.class, listener);
    }
}
