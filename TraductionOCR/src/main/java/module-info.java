module be.he2b.esi.traductionocr {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires tess4j;
    requires java.desktop;
    requires java.net.http;
    requires json;
    requires com.google.gson;
    requires okhttp3;


    opens be.he2b.esi.traductionocr;
    exports be.he2b.esi.traductionocr;
    exports be.he2b.esi.traductionocr.utils;
    exports be.he2b.esi.traductionocr.controller;
    exports be.he2b.esi.traductionocr.dto;
    opens be.he2b.esi.traductionocr.controller to javafx.fxml, json;
}