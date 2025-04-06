module seng300.project {
    requires javafx.controls;
    requires javafx.fxml;

    opens controllers to javafx.fxml;
    exports controllers;

    opens authentication to javafx.fxml;
    exports authentication;
}
