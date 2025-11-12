package com.smartcampus;

import com.smartcampus.models.User;
import com.smartcampus.services.AuthService;
import com.smartcampus.services.BookingService;
import com.smartcampus.services.ResourceService;
import com.smartcampus.ui.AdminDashboardController;
import com.smartcampus.ui.LoginController;
import com.smartcampus.ui.StudentDashboardController;
import com.smartcampus.util.SceneManager;
import com.smartcampus.util.SessionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class MainApp extends Application {

    private static MainApp instance;

    private final AuthService authService = new AuthService();
    private final ResourceService resourceService = new ResourceService();
    private final BookingService bookingService = new BookingService();

    private Stage primaryStage;

    public MainApp() {
        instance = this;
    }

    public static MainApp getInstance() {
        return instance;
    }

    @Override
    public void start(Stage stage) throws IOException {
        this.primaryStage = stage;
        stage.setTitle("Smart Campus Resource Management");
        SceneManager.initialize(this);
        showLogin();
        stage.show();
    }

    public void showLogin() throws IOException {
        loadScene("login.fxml");
    }

    public void showAdminDashboard() throws IOException {
        loadScene("admin_dashboard.fxml");
    }

    public void showStudentDashboard() throws IOException {
        loadScene("student_dashboard.fxml");
    }

    private void loadScene(String viewName) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(
                MainApp.class.getResource("/com/smartcampus/views/" + viewName),
                "FXML file not found: " + viewName));

        loader.setControllerFactory(param -> {
            if (param == LoginController.class) {
                return new LoginController(authService);
            } else if (param == AdminDashboardController.class) {
                return new AdminDashboardController(resourceService);
            } else if (param == StudentDashboardController.class) {
                return new StudentDashboardController(resourceService, bookingService);
            }
            try {
                return param.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("Unable to instantiate controller: " + param.getName(), e);
            }
        });

        Parent root = loader.load();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    public void handlePostLogin(User user) throws IOException {
        SessionManager.getInstance().setCurrentUser(user);
        switch (user.getRole()) {
            case ADMIN -> showAdminDashboard();
            case STUDENT -> showStudentDashboard();
            default -> throw new IllegalStateException("Unsupported role: " + user.getRole());
        }
    }

    public void logout() throws IOException {
        SessionManager.getInstance().clear();
        showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

