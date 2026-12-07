package de.hilfe.nuernbergoffline.data;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import de.hilfe.nuernbergoffline.model.HilfeOrt;
import de.hilfe.nuernbergoffline.model.HilfeOrt.Kategorie;

public class NuernbergDatenbank {

    public static List<HilfeOrt> getAlleOrte(Context context) throws IOException, JSONException {
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                context.getAssets().open("orte.json"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }

        JSONArray jsonOrte = new JSONArray(json.toString());
        List<HilfeOrt> orte = new ArrayList<>(jsonOrte.length());
        for (int i = 0; i < jsonOrte.length(); i++) {
            JSONObject jsonOrt = jsonOrte.getJSONObject(i);
            orte.add(new HilfeOrt(
                    jsonOrt.getString("name"),
                    Kategorie.valueOf(jsonOrt.getString("kategorie")),
                    jsonOrt.getDouble("lat"),
                    jsonOrt.getDouble("lon"),
                    jsonOrt.getString("beschreibung")
            ));
        }
        return orte;
    }
}
