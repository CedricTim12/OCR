module be.he2b.esi.traductionocr {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires java.net.http;



    opens be.he2b.esi.traductionocr to javafx.fxml;
    exports be.he2b.esi.traductionocr;
}