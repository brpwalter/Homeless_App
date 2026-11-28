# Nürnberg Offline Hilfe App (`Homeless_App`)

Eine 100 % offline-fähige Android-App zur Unterstützung von obdachlosen und hilfsbedürftigen Menschen in Nürnberg. Die Anwendung bietet eine interaktive OpenStreetMap-Karte, Offline-Standortbestimmung via GPS sowie einen hardwarebasierten Offline-Kompass zur direkten Navigation zu Hilfsangeboten (Essen, Duschen, Schlafplätze, medizinische Versorgung, Bibliotheken, Wärmestuben und Beratungsstellen).

---

## 1. App-Details & Systemvoraussetzungen

- **App-Name (Anzeigename)**: `Homeless_App`
- **Package-ID / Application ID**: `com.example.homeless_app`
- **Haupt-Activity**: `de.hilfe.nuernbergoffline.MainActivity`
- **Systemvoraussetzungen**:
  - Android 7.0 (API 24) oder höher (`minSdk = 24`, `compileSdk = 37`).
  - Ein Android-Smartphone mit GPS-Modul und Kompass-Sensoren (Beschleunigungsmesser & Magnetometer).
  - Internetverbindung (optional/einmalig zum Laden von Basiskartenkacheln, danach komplett offline nutzbar).

---

## 2. Abgedeckte Kategorien & Hilfsangebote
- 🚿 **Dusche / WC**: Kostenlose Duschen und Hygieneartikel (z.B. Ökumenische Wärmestube).
- 🍲 **Essen**: Günstige und kostenlose Mahlzeiten.
- 🛏️ **Schlafplatz**: Notübernachtungen für Männer und Frauen.
- 🔌 **Strom / Trinkwasser**: Steckdosen in Wartebereichen und Trinkwasserbrunnen.
- 🩺 **Arzt**: Medizinische Hilfe auch ohne Krankenversicherung (Caritas-Straßenambulanz).
- 📚 **WLAN & Bibliothek**: Kostenloses Internet und ruhige Aufenthaltsräume (Stadtbibliothek).
- ☕ **Wärmestube**: Kälteschutz im Winter und sozialer Aufenthalt.
- 🏢 **Beratung & Arbeit**: Agentur für Arbeit und Sozialberatungsstellen.

---

## 3. Wie man die App startet & auf das Smartphone überträgt

### Methode A: Direkt aus Android Studio (Empfohlen für Entwicklung)
1. **Projekt öffnen**: Starten Sie Android Studio und öffnen Sie den Projektordner `Homeless_App`.
2. **Gerät verbinden**: Schließen Sie Ihr Android-Smartphone per USB an und aktivieren Sie das **USB-Debugging** in den Android-Entwickleroptionen.
3. **Ausführen**: Klicken Sie in Android Studio oben auf den grünen **Run**-Button (▶️). Die App wird automatisch kompiliert, auf Ihr Smartphone übertragen und gestartet.

### Methode B: Über die Befehlszeile / Gradle
1. Öffnen Sie ein Terminal im Projektstamm.
2. Installieren Sie die Debug-Version direkt auf dem verbundenen Gerät:
   ```bash
   .\gradlew installDebug
   ```
3. Starten Sie die App per ADB:
   ```bash
   adb shell am start -n com.example.homeless_app/de.hilfe.nuernbergoffline.MainActivity
   ```

---

## 4. Veröffentlichung im Google Play Store

Um diese App in den Google Play Store zu bringen, gehen Sie wie folgt vor:

1. **Google Play Console Account**:
   - Erstellen Sie einen Entwickleraccount bei der [Google Play Console](https://play.google.com/console) (einmalige Registrierungsgebühr von 25 USD).
2. **Release-Signierung einrichten**:
   - Generieren Sie einen Upload-Keystore in Android Studio (`Build > Generate Signed Bundle / APK`).
   - Konfigurieren Sie die Signierung in der `app/build.gradle.kts`.
3. **App Bundle erstellen (AAB)**:
   - Erstellen Sie ein optimiertes Android App Bundle für den Release:
     ```bash
     .\gradlew bundleRelease
     ```
4. **Store-Eintrag erstellen**:
   - Laden Sie die `.aab`-Datei in der Play Console hoch.
   - Füllen Sie Grafiken, Screenshots, Kurzbeschreibung und Datenschutzrichtlinie (Privacy Policy) aus.
   - Reichen Sie die App zur Überprüfung und Veröffentlichung ein.

---

## 5. Dokumentation & Tests
- **Entwicklerdokumentation**: Siehe [Entwicklerdokumentation.md](doc/Entwicklerdokumentation.md)
- **Benutzerdokumentation**: Siehe [Benutzerdokumentation.md](doc/Benutzerdokumentation.md)
- **Testprotokoll**: Siehe [Testprotokoll.md](test/Testprotokoll.md)
