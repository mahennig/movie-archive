package de.hennig.moviearchive.userinterface.views;

import com.vaadin.event.ShortcutAction;
import com.vaadin.icons.VaadinIcons;
import com.vaadin.navigator.View;
import com.vaadin.server.VaadinSession;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.ui.*;
import com.vaadin.ui.themes.ValoTheme;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@SpringView(name = LoginView.ROUTE)
@Slf4j
public class LoginView extends VerticalLayout implements View {

    public static final String ROUTE = "login";

    private static final String AUTHENTICATED = "authenticated";

    @Value("${app.login.password:}")
    private String expectedPassword;

    PasswordField password = new PasswordField("Passwort");
    Button loginButton = new Button("Einloggen");

    public static boolean isAuthenticated() {
        VaadinSession session = VaadinSession.getCurrent();
        return session != null && Boolean.TRUE.equals(session.getAttribute(AUTHENTICATED));
    }

    @PostConstruct
    private void init() {
        this.addComponents(password, loginButton);
        password.setStyleName(ValoTheme.TEXTFIELD_LARGE);
        loginButton.addStyleName(ValoTheme.BUTTON_ICON_ALIGN_RIGHT);
        loginButton.setStyleName(ValoTheme.BUTTON_LARGE);
        loginButton.setIcon(VaadinIcons.KEY);
        loginButton.setClickShortcut(ShortcutAction.KeyCode.ENTER);
        loginButton.addClickListener(e -> process());
    }

    private void process() {
        if (authenticate(password.getValue())) {
            log.info("Authentication successful.");
            VaadinSession.getCurrent().setAttribute(AUTHENTICATED, Boolean.TRUE);
            this.getUI().getNavigator().navigateTo(MovieView.ROUTE);
        } else {
            log.warn("Authentication failed.");
            Notification.show("Login fehlgeschlagen.", Notification.Type.WARNING_MESSAGE);
        }
        password.clear();
    }

    private boolean authenticate(String pw) {
        if (expectedPassword == null || expectedPassword.isEmpty()) {
            log.error("No login password configured (app.login.password / APP_PASSWORD). Login refused.");
            return false;
        }
        return MessageDigest.isEqual(
                expectedPassword.getBytes(StandardCharsets.UTF_8),
                pw.getBytes(StandardCharsets.UTF_8));
    }

}
