module be.he2b.esi.traductionocr {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens be.he2b.esi.traductionocr to javafx.fxml;
    exports be.he2b.esi.traductionocr;
}