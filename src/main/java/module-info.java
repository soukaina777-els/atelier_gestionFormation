module exrc.atelier_formation {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;   // ➜ IMPORTANT

    opens exrc.atelier_formation to javafx.fxml;
    opens exrc.atelier_formation.controller to javafx.fxml;

    exports exrc.atelier_formation;
    exports exrc.atelier_formation.controller;
}
