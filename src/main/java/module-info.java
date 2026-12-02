module ro.ubb.retea {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens main to javafx.fxml;
    opens controller to javafx.fxml;
    opens domain to javafx.base;

    exports main;
    exports controller;
}