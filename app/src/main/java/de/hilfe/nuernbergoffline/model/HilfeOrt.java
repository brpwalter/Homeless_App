package de.hilfe.nuernbergoffline.model;

public class HilfeOrt {
    public enum Kategorie {
        DUSCHE, ESSEN, SCHLAFPLATZ, STECKDOSE, ARZT, BIBLIOTHEK_WLAN, WAERMESTUBE, BERATUNG_ARBEIT
    }

    private final String name;
    private final Kategorie kategorie;
    private final double lat;
    private final double lon;
    private final String beschreibung;

    public HilfeOrt(String name, Kategorie kategorie, double lat, double lon, String beschreibung) {
        this.name = name;
        this.kategorie = kategorie;
        this.lat = lat;
        this.lon = lon;
        this.beschreibung = beschreibung;
    }

    public String getName() { return name; }
    public Kategorie getKategorie() { return kategorie; }
    public double getLat() { return lat; }
    public double getLon() { return lon; }
    public String getBeschreibung() { return beschreibung; }
}
