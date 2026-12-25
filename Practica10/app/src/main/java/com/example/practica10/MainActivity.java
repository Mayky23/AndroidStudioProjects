package com.example.practica10;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Picasso;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements Marker.OnMarkerClickListener {

    private ControladorMonumento controladorMonumento = new ControladorMonumento(this);
    private TextView textNombreMonumento, textFecha, textDescripcion, textUbicacion, textViewLatitud, textViewLongitud, textMedia;
    private ImageView imagenMonumento;
    private WebView videoMain;
    private ScrollView scrollView;
    private MapView mapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Antes de crear el mapa: OpenStreetMap rechaza a quien no se identifica
        Configuration.getInstance().setUserAgentValue("appIdMapPractice");
        setContentView(R.layout.activity_main);

        textNombreMonumento = findViewById(R.id.textNombreMonumento);
        textFecha = findViewById(R.id.textFecha);
        imagenMonumento = findViewById(R.id.imagenMonumento);
        textDescripcion = findViewById(R.id.textDescripcion);
        textUbicacion = findViewById(R.id.textUbicacion);
        textViewLatitud = findViewById(R.id.textViewLatitud);
        textViewLongitud = findViewById(R.id.textViewLongitud);
        textMedia = findViewById(R.id.textMedia);
        videoMain = findViewById(R.id.viewVideo);
        scrollView = findViewById(R.id.scrollView);

        mapView = findViewById(R.id.smmap);
        MapController mapController = (MapController) mapView.getController();
        GeoPoint granadaPoint = new GeoPoint(37.1761617, -3.5970244,16);
        mapController.setCenter(granadaPoint);
        mapController.setZoom(16);

        // Pone en el mapa un marcador por cada monumento
        controladorMonumento.obtenerTodosMonumentos(new VolleyCallBack() {
            @Override
            public void onSuccess(Context context, ArrayList<Monumento> monumentos) {
                for (Monumento monumento : monumentos) {
                    monumentoPoint(monumento);
                }
                mapView.invalidate();
            }

            @Override
            public void onError(Context context, String mensaje) {
                avisar(mensaje);
            }
        });
    }

    // El mapa necesita saber cuándo se ve la pantalla para no gastar batería ni datos
    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
    }

    // Crear el marcador
    private void monumentoPoint(Monumento monumento) {
        GeoPoint geoPoint;
        try {
            geoPoint = new GeoPoint(Double.parseDouble(monumento.getLatitud()),
                    Double.parseDouble(monumento.getLongitud()));
        } catch (NumberFormatException e) {
            Log.w("Monumentos", "Coordenadas no válidas: " + monumento.getNombre());
            return;
        }

        Marker marker = new Marker(mapView);
        marker.setPosition(geoPoint);
        marker.setId(monumento.getId());
        marker.setOnMarkerClickListener(this);
        mapView.getOverlays().add(marker);
    }

    @Override
    public boolean onMarkerClick(Marker marker, MapView mapView) {
        // Obtener el ID asociado al marcador y cargar la información del monumento
        cargarInformacionMonumento(marker.getId());
        return true;
    }

    // Método para cargar la información del monumento
    private void cargarInformacionMonumento(String MonumentoID) {
        controladorMonumento.obtenerMonumentoID(MonumentoID, new VolleyCallBack() {
            @Override
            public void onSuccess(Context context, ArrayList<Monumento> monumentos) {
                if (monumentos.isEmpty()) {
                    avisar("No hay ningún monumento con ese ID");
                } else {
                    mostrar(monumentos.get(0));
                }
            }

            @Override
            public void onError(Context context, String mensaje) {
                avisar(mensaje);
            }
        });
    }

    // Muestra los datos del monumento en la pantalla
    private void mostrar(Monumento monumento) {
        textNombreMonumento.setText(monumento.getNombre());
        textFecha.setText("Fecha de construcción: " + monumento.getFecha());
        // Picasso falla si la dirección está vacía
        if (monumento.getImagen().trim().isEmpty()) {
            imagenMonumento.setImageDrawable(null);
        } else {
            Picasso.get().load(monumento.getImagen()).into(imagenMonumento);
        }
        textDescripcion.setText(monumento.getDescripcion());
        textUbicacion.setText(monumento.getCiudad());
        textViewLatitud.setText("Latitud: " + monumento.getLatitud());
        textViewLongitud.setText("Longitud: " + monumento.getLongitud());

        // loadData corta el HTML al encontrar un #; loadDataWithBaseURL no
        videoMain.getSettings().setJavaScriptEnabled(true);
        videoMain.loadDataWithBaseURL(null, monumento.getVideo(), "text/html", "UTF-8", null);

        scrollView.setVisibility(View.VISIBLE);
    }

    private void avisar(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }
}
