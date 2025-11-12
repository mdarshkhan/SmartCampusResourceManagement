package com.smartcampus.util;

import com.smartcampus.MainApp;

import java.io.IOException;
import java.util.Objects;

public final class SceneManager {

    private static MainApp mainApp;

    private SceneManager() {
    }

    public static void initialize(MainApp app) {
        mainApp = Objects.requireNonNull(app, "MainApp reference cannot be null");
    }

    public static void goToLogin() {
        ensureInitialized();
        try {
            mainApp.showLogin();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load login screen", e);
        }
    }

    public static void goToAdminDashboard() {
        ensureInitialized();
        try {
            mainApp.showAdminDashboard();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load admin dashboard", e);
        }
    }

    public static void goToStudentDashboard() {
        ensureInitialized();
        try {
            mainApp.showStudentDashboard();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load student dashboard", e);
        }
    }

    public static void logout() {
        ensureInitialized();
        try {
            mainApp.logout();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to logout", e);
        }
    }

    private static void ensureInitialized() {
        if (mainApp == null) {
            throw new IllegalStateException("SceneManager has not been initialized");
        }
    }
}

