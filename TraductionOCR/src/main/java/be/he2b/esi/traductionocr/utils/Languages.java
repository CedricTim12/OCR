package be.he2b.esi.traductionocr.utils;

public enum Languages {
    ENGLISH("anglais", "eng", "en"),
    FRENCH("français", "fra", "fr"),
    DUTCH("néerlandais", "nld", "nl"),
    GERMAN("allemand", "deu", "de");

    public final String name;
    public final String ocrName;
    public final String lectoName;

    Languages(String name, String ocrName, String lectoName) {
        this.name = name;
        this.ocrName = ocrName;
        this.lectoName = lectoName;
    }
    //TODO: transformer en table
}


