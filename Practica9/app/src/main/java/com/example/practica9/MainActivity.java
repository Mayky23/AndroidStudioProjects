package com.example.practica9;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private ControladorMonumento controladorMonumento = new ControladorMonumento(this);
    private EditText editTextID;
    private Button buttonBuscar;
    private TextView textNombreMonumento, textFecha, textDescripcion, textUbicacion, textViewLatitud, textViewLongitud, textMedia;
    private ImageView imagenMonumento;
    private WebView videoMain;
    private ScrollView scrollView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextID = findViewById(R.id.EditText_ID);
        buttonBuscar = findViewById(R.id.buttonBuscar);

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


        buttonBuscar.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        String MonumentoID = editTextID.getText().toString().trim();

        if (MonumentoID.isEmpty()) {
            avisar("Escribe el ID de un monumento");
            return;
        }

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
