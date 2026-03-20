module com.eventms {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.eventms.view       to javafx.fxml;
    opens com.eventms.model      to javafx.base, javafx.fxml;
    opens com.eventms.controller to javafx.fxml;
    opens com.eventms.database   to javafx.fxml;
    opens com.eventms.util       to javafx.fxml;

    exports com.eventms.view;
    exports com.eventms.model;
    exports com.eventms.controller;
    exports com.eventms.database;
    exports com.eventms.util;
}
