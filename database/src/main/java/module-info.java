module gestionbibliotheque.demo {
    requires javafx.controls;
    requires javafx.fxml;


    opens gestionbibliotheque.demo to javafx.fxml;
    exports gestionbibliotheque.demo;
}