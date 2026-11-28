package de.hilfe.nuernbergoffline.data;

import java.util.ArrayList;
import java.util.List;
import de.hilfe.nuernbergoffline.model.HilfeOrt;
import de.hilfe.nuernbergoffline.model.HilfeOrt.Kategorie;

public class NuernbergDatenbank {

    public static List<HilfeOrt> getAlleOrte() {
        List<HilfeOrt> orte = new ArrayList<>();

        // Essen & Dusche
        orte.add(new HilfeOrt(
            "Ökumenische Wärmestube",
            Kategorie.ESSEN,
            49.4468, 11.0772,
            "Köhnstr. 3 | Günstige/kostenlose Mahlzeiten, Aufenthalt, Duschen & Wäsche."
        ));

        orte.add(new HilfeOrt(
            "Duschen & Waschmöglichkeit (Wärmestube)",
            Kategorie.DUSCHE,
            49.4468, 11.0772,
            "Köhnstr. 3 | Kostenlose Duschen & Hygieneartikel."
        ));

        // Arzt ohne Krankenversicherung
        orte.add(new HilfeOrt(
            "Caritas-Straßenambulanz Franz von Assisi",
            Kategorie.ARZT,
            49.4375, 11.0894,
            "Straßburger Str. 14 | Medizinische Hilfe auch ohne Krankenversicherung + Tagestreff."
        ));

        // Schlafplätze
        orte.add(new HilfeOrt(
            "Bramwell-Booth-Haus (Notübernachtung Männer)",
            Kategorie.SCHLAFPLATZ,
            49.4491, 11.0617,
            "Gostenhofer Hauptstr. 53 | Notübernachtung für Männer."
        ));

        orte.add(new HilfeOrt(
            "Domus Misericordiae (Notübernachtung Frauen)",
            Kategorie.SCHLAFPLATZ,
            49.4628, 11.0815,
            "Pirckheimerstr. 12 | Notübernachtung für Frauen."
        ));

        // Steckdose & Trinkwasser (OpenStreetMap POIs Nürnberg Zentrum)
        orte.add(new HilfeOrt(
            "Hauptbahnhof Nürnberg (Wartebereich / WC)",
            Kategorie.STECKDOSE,
            49.4458, 11.0822,
            "Bahnhofsplatz 9 | Steckdosen in Wartebereichen & Sanitäranlagen."
        ));

        orte.add(new HilfeOrt(
            "Trinkwasserbrunnen Lorenzkirche / Zentrum",
            Kategorie.STECKDOSE,
            49.4511, 11.0781,
            "Lorenzer Platz | Kostenloses Trinkwasser (saisonal April–Oktober)."
        ));

        // Bibliotheken & Öffentliches WLAN
        orte.add(new HilfeOrt(
            "Stadtbibliothek Zentrum",
            Kategorie.BIBLIOTHEK_WLAN,
            49.4532, 11.0825,
            "Gewerbemuseumsplatz 4 | Kostenloses WLAN, ruhiger Aufenthalt, Internet-PCs, Bücher & Zeitschriften."
        ));

        // Wärmestuben & Kälteschutz / Aufenthaltsorte
        orte.add(new HilfeOrt(
            "Tagestreff & Kälteschutz (Wärmestube)",
            Kategorie.WAERMESTUBE,
            49.4468, 11.0772,
            "Köhnstr. 3 | Aufenthaltsraum, Schutz vor Kälte im Winter, Kaffee & soziale Beratung."
        ));

        // Arbeitsamt & Beratungsstellen
        orte.add(new HilfeOrt(
            "Agentur für Arbeit Nürnberg",
            Kategorie.BERATUNG_ARBEIT,
            49.4402, 11.0876,
            "Scharrerstr. 1 | Arbeitsvermittlung, Bürgergeld-Informationen & Beratung."
        ));

        orte.add(new HilfeOrt(
            "Caritas Beratungsstelle für Wohnungslose",
            Kategorie.BERATUNG_ARBEIT,
            49.4380, 11.0890,
            "Straßburger Str. 12 | Sozialberatung, Postadresse einrichten & Unterstützung."
        ));

        return orte;
    }
}
