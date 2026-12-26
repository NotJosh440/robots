module robots {
    requires transitive javafx.controls;
    requires transitive javafx.fxml;
    requires javafx.graphics;

    requires transitive google.api.client;
    requires transitive com.google.api.client;
    requires transitive com.google.api.client.json.gson;
    requires transitive com.google.auth.oauth2;
    requires transitive com.google.auth;
    requires transitive com.google.api.services.sheets;

    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires javafx.base;

    opens robots to javafx.fxml;
    exports robots;
}
