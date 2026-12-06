package de.hennig.moviearchive;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet(Lumo.UTILITY_STYLESHEET)
@PWA(name = "Filmdatenbank", shortName = "Filme")
public class MovieArchiveApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(MovieArchiveApplication.class, args);
    }
}
