package de.hilfe.nuernbergoffline;

import static com.example.homeless_app.R.*;
import static com.example.homeless_app.R.id.btnSchlafplatz;
import static com.example.homeless_app.R.id.txtZielName;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.homeless_app.R;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.io.File;
import java.io.IOException;

import de.hilfe.nuernbergoffline.data.NuernbergDatenbank;
import de.hilfe.nuernbergoffline.model.HilfeOrt;
import de.hilfe.nuernbergoffline.model.HilfeOrt.Kategorie;

public class MainActivity extends AppCompatActivity implements SensorEventListener, LocationListener {

    private MapView map;
    private MyLocationNewOverlay locationOverlay;
    private Polyline luftlinie;
    private List<HilfeOrt> alleOrte;

    // UI für Kompass & Ziel
    private TextView txtKompassPfeil;
    private TextView txtZielName;
    private TextView txtZielInfo;

    // GPS & Sensoren (100 % offline)
    private LocationManager locationManager;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private final float[] lastAccelerometer = new float[3];
    private final float[] lastMagnetometer = new float[3];
    private boolean hasAccelerometer = false;
    private boolean hasMagnetometer = false;
    private float aktuellerKompassWinkel = 0f;

    // Fallback-Startpunkt: Nürnberg Hauptbahnhof (falls GPS indoor noch sucht)
    private GeoPoint aktuellerStandort = new GeoPoint(49.4458, 11.0822);
    private HilfeOrt ausgewaehltesZiel = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().setUserAgentValue("NuernbergOfflineHilfe/1.0 (https://de.hilfe.nuernbergoffline)");
        Configuration.getInstance().setOsmdroidBasePath(new File(ctx.getCacheDir(), "osmdroid"));
        Configuration.getInstance().setOsmdroidTileCache(new File(ctx.getCacheDir(), "osmdroid/tiles"));
        clearTileCache();

        setContentView(layout.activity_main);

        txtKompassPfeil = findViewById(id.txtKompassPfeil);
        txtZielName = findViewById(id.txtZielName);
        txtZielInfo = findViewById(id.txtZielInfo);

        map = findViewById(id.map);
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
        map.setUseDataConnection(true);
        map.setMultiTouchControls(true);
        map.getController().setZoom(15.0);
        map.getController().setCenter(aktuellerStandort);
        map.invalidate();

        // Sensoren für Offline-Kompass initialisieren
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }

        // GPS initialisieren
        aktiviereGps();

        // Daten laden
        try {
            alleOrte = NuernbergDatenbank.getAlleOrte(this);
        } catch (IOException | JSONException e) {
            throw new IllegalStateException("Die gebündelten Ortsdaten konnten nicht geladen werden.", e);
        }
        zeigeOrteAufKarte(null);

        // Filter-Buttons: Zeigen Kategorie und wählen sofort den NÄCHSTEN Ort aus
        findViewById(id.btnAlle).setOnClickListener(v -> zeigeOrteAufKarte(null));
        findViewById(id.btnDusche).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.DUSCHE));
        findViewById(id.btnEssen).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.ESSEN));
        findViewById(btnSchlafplatz).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.SCHLAFPLATZ));
        findViewById(id.btnSteckdose).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.STECKDOSE));
        findViewById(id.btnArzt).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.ARZT));
        findViewById(id.btnBibliothek).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.BIBLIOTHEK_WLAN));
        findViewById(id.btnWaerme).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.WAERMESTUBE));
        findViewById(id.btnBeratung).setOnClickListener(v -> filtereUndWaehleNaechsten(Kategorie.BERATUNG_ARBEIT));
    }

    private void filtereUndWaehleNaechsten(Kategorie kategorie) {
        zeigeOrteAufKarte(kategorie);

        HilfeOrt naechsterOrt = null;
        double kuerzesteDistanz = Double.MAX_VALUE;

        for (HilfeOrt ort : alleOrte) {
            if (ort.getKategorie() == kategorie) {
                GeoPoint zielPunkt = new GeoPoint(ort.getLat(), ort.getLon());
                double distanz = aktuellerStandort.distanceToAsDouble(zielPunkt);
                if (distanz < kuerzesteDistanz) {
                    kuerzesteDistanz = distanz;
                    naechsterOrt = ort;
                }
            }
        }

        if (naechsterOrt != null) {
            setzeZielUndRoute(naechsterOrt);
            map.getController().animateTo(new GeoPoint(naechsterOrt.getLat(), naechsterOrt.getLon()));
        }
    }

    private void zeigeOrteAufKarte(Kategorie filter) {
        map.getOverlays().clear();
        if (locationOverlay != null) {
            map.getOverlays().add(locationOverlay);
        }

        for (HilfeOrt ort : alleOrte) {
            if (filter == null || ort.getKategorie() == filter) {
                Marker marker = new Marker(map);
                marker.setPosition(new GeoPoint(ort.getLat(), ort.getLon()));
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                marker.setTitle(ort.getName());
                marker.setSnippet(ort.getBeschreibung());

                // Klick auf Marker startet sofort Kompass-Navigation zu diesem Ort
                marker.setOnMarkerClickListener((m, mapView) -> {
                    setzeZielUndRoute(ort);
                    m.showInfoWindow();
                    return true;
                });

                map.getOverlays().add(marker);
            }
        }

        if (ausgewaehltesZiel != null) {
            zeichneLuftlinie();
        }
        map.invalidate();
    }

    private void setzeZielUndRoute(HilfeOrt ziel) {
        this.ausgewaehltesZiel = ziel;
        zeichneLuftlinie();
        aktualisiereZielAnzeige();
    }

    private void zeichneLuftlinie() {
        if (luftlinie != null) {
            map.getOverlays().remove(luftlinie);
        }
        if (ausgewaehltesZiel == null) return;

        List<GeoPoint> punkte = new ArrayList<>();
        punkte.add(aktuellerStandort);
        punkte.add(new GeoPoint(ausgewaehltesZiel.getLat(), ausgewaehltesZiel.getLon()));

        luftlinie = new Polyline();
        luftlinie.setPoints(punkte);
        luftlinie.getOutlinePaint().setColor(Color.parseColor("#00E676"));
        luftlinie.getOutlinePaint().setStrokeWidth(8f);

        map.getOverlays().add(luftlinie);
        map.invalidate();
    }

    private void aktualisiereZielAnzeige() {
        if (ausgewaehltesZiel == null) return;

        GeoPoint zielPunkt = new GeoPoint(ausgewaehltesZiel.getLat(), ausgewaehltesZiel.getLon());
        double distanzMeter = aktuellerStandort.distanceToAsDouble(zielPunkt);

        String distanzText;
        if (distanzMeter < 1000) {
            distanzText = String.format(Locale.GERMANY, "%.0f m Luftlinie", distanzMeter);
        } else {
            distanzText = String.format(Locale.GERMANY, "%.1f km Luftlinie", distanzMeter / 1000.0);
        }

        txtZielName.setText(ausgewaehltesZiel.getName());
        txtZielInfo.setText(distanzText + " • " + ausgewaehltesZiel.getBeschreibung());

        // Peilwinkel (Bearing) vom aktuellen Standort zum Ziel berechnen (0-360 Grad)
        double peilung = aktuellerStandort.bearingTo(zielPunkt);
        // Pfeil relativ zur aktuellen Blickrichtung des Smartphones drehen
        float pfeilRotation = (float) (peilung - aktuellerKompassWinkel);
        txtKompassPfeil.setRotation(pfeilRotation);
    }

    private void aktiviereGps() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        locationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), map);
        locationOverlay.enableMyLocation();
        map.getOverlays().add(locationOverlay);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locationManager != null) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000, 5, this);
            Location lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (lastKnown != null) {
                aktuellerStandort = new GeoPoint(lastKnown.getLatitude(), lastKnown.getLongitude());
            }
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        aktuellerStandort = new GeoPoint(location.getLatitude(), location.getLongitude());
        zeichneLuftlinie();
        aktualisiereZielAnzeige();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, lastAccelerometer, 0, event.values.length);
            hasAccelerometer = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, lastMagnetometer, 0, event.values.length);
            hasMagnetometer = true;
        }

        if (hasAccelerometer && hasMagnetometer) {
            float[] r = new float[9];
float[] i = new float[9];
if (SensorManager.getRotationMatrix(r, i, lastAccelerometer, lastMagnetometer)) {
float[] orientation = new float[3];
SensorManager.getOrientation(r, orientation);
// Azimut (Blickrichtung in Grad: 0 = Nord, 90 = Ost, 180 = Süd, 270 = West)
aktuellerKompassWinkel = (float) Math.toDegrees(orientation[0]);
aktualisiereZielAnzeige();
}
}
}
@Override
public void onAccuracyChanged(Sensor sensor, int accuracy) {
// Nicht benötigt
}
@Override
protected void onResume() {
super.onResume();
map.onResume();
if (sensorManager != null) {
if (accelerometer != null) {
sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
}
if (magnetometer != null) {
sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
}
}
}
@Override
protected void onPause() {
super.onPause();
map.onPause();
if (sensorManager != null) {
sensorManager.unregisterListener(this);
}
}

    private void clearTileCache() {
        try {
            File cacheDir = Configuration.getInstance().getOsmdroidTileCache();
            if (cacheDir != null && cacheDir.exists()) {
                deleteRecursive(cacheDir);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory()) {
            File[] files = fileOrDirectory.listFiles();
            if (files != null) {
                for (File child : files) {
                    if (child != null) {
                        deleteRecursive(child);
                    }
                }
            }
        }
        fileOrDirectory.delete();
    }
}