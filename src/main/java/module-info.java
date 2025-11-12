module SmartCampusResourceManagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports com.smartcampus;
    exports com.smartcampus.ui;
    exports com.smartcampus.models;

    opens com.smartcampus.ui to javafx.fxml;
    opens com.smartcampus.models to javafx.base;
}

