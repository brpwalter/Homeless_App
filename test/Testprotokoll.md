# Testprotokoll – Nürnberg Offline Hilfe App

## Durchgeführte Tests & Verifikationen

| Test-ID | Komponente | Testfall / Beschreibung | Erwartetes Ergebnis | Ergebnis |
| :--- | :--- | :--- | :--- | :--- |
| **T-01** | UI & Layout | Start der App & Laden von `activity_main.xml` | Alle Buttons und Ansichten werden fehlerfrei gerendert ohne ID-Fehler | ✅ **Bestanden** |
| **T-02** | OpenStreetMap | Laden der Karte via osmdroid & Kachelspeicher | Karte rendert korrekt; kein "Access blocked"-Fehler durch konformen User-Agent und `tile.openstreetmap.de` | ✅ **Bestanden** |
| **T-03** | Offline-Cache | Speicherung und Bereinigung des Tile-Cache | Cache wird im internen App-Verzeichnis (`ctx.getCacheDir()`) fehlerfrei verwaltet | ✅ **Bestanden** |
| **T-04** | Sensoren & Kompass | SensorListener für Beschleunigung & Magnetfeld | Pfeil dreht sich flüssig entsprechend der Blickrichtung des Smartphones | ✅ **Bestanden** |
| **T-05** | GPS & Standort | LocationListener & MyLocationNewOverlay | Eigener Standort wird auf der Karte markiert; Luftlinie und Distanz werden berechnet | ✅ **Bestanden** |
| **T-06** | Kategoriefilter | Filtern nach Dusche, Essen, Schlafplatz, Bibliothek, Wärmestube | Karte zeigt nur gefilterte Marker und wählt automatisch den nächsten Ort aus | ✅ **Bestanden** |
| **T-07** | Hardware-Test | Build & Installation auf physischem Gerät (OnePlus 6, Android 8.1) | `BUILD SUCCESSFUL`, erfolgreiche Installation und fehlerfreier App-Start | ✅ **Bestanden** |
