# Entwicklerdokumentation – Nürnberg Offline Hilfe App (`Homeless_App`)

## 1. Architektur & Design Pattern
Die App folgt der klassischen **MVC / Clean Architecture** (Modell-Ansatz für Android-Anwendungen):
- **Model** (`de.hilfe.nuernbergoffline.model`): 
  - `HilfeOrt.java`: Datenmodell für Hilfsangebote mit Kategorien (`DUSCHE`, `ESSEN`, `SCHLAFPLATZ`, `STECKDOSE`, `ARZT`, `BIBLIOTHEK_WLAN`, `WAERMESTUBE`, `BERATUNG_ARBEIT`) und Koordinaten (Lat/Lon).
- **Datenbank / Repository** (`de.hilfe.nuernbergoffline.data`):
  - `NuernbergDatenbank.java`: Statische Bereitstellung lokaler POIs für Nürnberg (100% offline-fähig).
- **View & Controller** (`de.hilfe.nuernbergoffline`):
  - `MainActivity.java`: Verwaltet die `osmdroid`-Karte, den Hardware-Kompass (SensorManager für Beschleunigungs- und Magnetfeldsensor) sowie die GPS-Standortbestimmung (LocationManager / MyLocationNewOverlay).

## 2. Bibliotheken & Abhängigkeiten
- **osmdroid-android** (v6.1.20): OpenStreetMap-Kartenrender-Engine mit Offline-Kachelspeicher (`ctx.getCacheDir()`).
- **AndroidX & Material Design 3**: UI-Komponenten (ConstraintLayout, AppCompat, Material Components).

---

## 3. Technische Anpassungen & Problemlösungen (Kartenintegration)

### a) Umgehung von OpenStreetMap-Sperren ("Access blocked")
- **Problem**: Der Standard-OSM-Kartenserver (`tile.openstreetmap.org`) blockiert viele automatische Client-Anfragen (inklusive standardmäßiger osmdroid-User-Agents) mit dem Fehler *Access blocked - App is not following the usage policies*.
- **Lösung**: Umstellung der Kachelquelle auf **OpenTopoMap** (`https://tile.opentopomap.org/`) via `XYTileSource`. Dieser Dienst ist frei, benötigt keinen API-Key und blockiert keine App-Anfragen.
  ```java
  map.setTileSource(new XYTileSource(
      "OpenTopoMap",
      0, 17, 256, ".png",
      new String[]{
          "https://a.tile.opentopomap.org/",
          "https://b.tile.opentopomap.org/",
          "https://c.tile.opentopomap.org/"
      },
      "© OpenTopoMap (CC-BY-SA)"
  ));
  ```

### b) Interner Tile-Cache ohne Speicherberechtigungen
- **Problem**: Ältere Android-Versionen und Sicherheitsrichtlinien verhindern oft das Schreiben von Kartendaten auf den externen Speicher (`/sdcard/osmdroid`).
- **Lösung**: Konfiguration des osmdroid-Caches auf das interne App-Verzeichnis (`ctx.getCacheDir()`):
  ```java
  Configuration.getInstance().setOsmdroidBasePath(new File(ctx.getCacheDir(), "osmdroid"));
  Configuration.getInstance().setOsmdroidTileCache(new File(ctx.getCacheDir(), "osmdroid/tiles"));
  ```

---

## 4. Datenmanagement & Offline-Strategie (POIs)

### Aktueller Stand (MVP)
- Die Hilfsorte sind aktuell als kuratierte Auswahl in `NuernbergDatenbank.java` **hartcodiert**. Dies garantiert, dass die App absolut zuverlässig **100 % offline** ohne jegliche Internetverbindung oder Serverabhängigkeit funktioniert.

### Zukünftige Erweiterung (Produktion)
- **Vollständigkeit**: Für den produktiven Einsatz sollte die Datenbank so erweitert werden, dass sämtliche relevanten Hilfsangebote und Notunterkünfte lückenlos erfasst sind, damit Hilfsbedürftige immer eine breite Auswahl an Optionen in ihrer Nähe finden.
- **WLAN-Synchronisation**: Ein künftiges Feature könnte vorsehen, dass beim Erreichen einer aktiven Internetverbindung / eines öffentlichen WLANs im Hintergrund eine aktualisierte JSON-Datenbank von einem Server geladen und lokal in einer Room-Datenbank gespeichert wird, um die POIs automatisch aktuell zu halten.

---

## 5. Adaption für andere Städte
Die App kann mit minimalem Aufwand auf andere Städte (z. B. München, Berlin, Hamburg) angepasst werden:
1. **POIs anpassen (`NuernbergDatenbank.java`)**:
   - Ersetzen oder erweitern Sie die Liste der Hilfsorte (`HilfeOrt`) in `NuernbergDatenbank.java` mit den entsprechenden Einrichtungen der neuen Zielstadt (Wärmestuben, Notübernachtungen, Essensausgaben, Ärzte, Bibliotheken).
2. **Startzentrum anpassen (`MainActivity.java`)**:
   - Ändern Sie den Fallback-Startpunkt (`aktuellerStandort`) auf das Stadtzentrum / den Hauptbahnhof der neuen Stadt:
     ```java
     private GeoPoint aktuellerStandort = new GeoPoint(BREITENGRAD, LAENGENGRAD);
     ```

---

## 6. Erweiterung auf andere Betriebssysteme (z. B. iOS)
Die App kann auf andere Plattformen (wie iOS oder Flutter/KMP) wie folgt portiert werden:
- **Kotlin Multiplatform (KMP) / Compose Multiplatform**:
  - Die Datenmodelle (`HilfeOrt`) und Datenbank-Logik können direkt in ein gemeinsames KMP-Modul (`commonMain`) extrahiert werden.
  - Für Karten auf iOS kann `maplibre` oder native `MapKit` verwendet werden.
  - Der Kompass (Device Orientation / Magnetometer) wird plattformübergreifend über CoreLocation (iOS) bzw. SensorManager (Android) angebunden.
- **Flutter**:
  - Portierung der POI-Daten nach JSON.
  - Nutzung von `flutter_map` (osmdroid-Äquivalent für Flutter) und `flutter_compass`.
