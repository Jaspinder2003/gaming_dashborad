module ca.ucalgary.seng.p3.client {
    // Core Java & JavaFX
    requires java.desktop;  // For AWT/Swing (if used)
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;   // Optional (only if explicitly needed)

    // JSON library
    requires org.json;

    // Networking (if needed)
    requires java.net.http; // For HttpClient (optional)

    // Exports
    exports ca.ucalgary.seng.p3.client;
    exports ca.ucalgary.seng.p3.client.controllers;
    exports ca.ucalgary.seng.p3.client.games; // If you have a games package

    // Opens for FXML & Reflection (if using JavaFX FXML)
    opens ca.ucalgary.seng.p3.client to javafx.fxml;
    opens ca.ucalgary.seng.p3.client.controllers to javafx.fxml;
}