package com.example.practica5;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private static final String CLAVE_CORREO = "correo";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText editTextCorreo = findViewById(R.id.cajaTextoCorreo);
        EditText editTextContraseña = findViewById(R.id.cajaTextoPass);
        Switch switchRecuerdame = findViewById(R.id.Recuerdame);
        Button buttonContinuar = findViewById(R.id.buttonContinuar);
        TextView resultText = findViewById(R.id.resultText);

        // Si la última vez se marcó "Recuérdame", el correo ya aparece escrito.
        // La contraseña no se guarda nunca.
        SharedPreferences preferencias = getPreferences(MODE_PRIVATE);
        String correoGuardado = preferencias.getString(CLAVE_CORREO, "");
        if (!correoGuardado.isEmpty()) {
            editTextCorreo.setText(correoGuardado);
            switchRecuerdame.setChecked(true);
        }

        buttonContinuar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String correo = editTextCorreo.getText().toString().trim();
                String contraseña = editTextContraseña.getText().toString().trim();
                boolean recordar = switchRecuerdame.isChecked();

                if (correo.equals("correo@correo.com") && contraseña.equals("123")) {
                    if (recordar) {
                        preferencias.edit().putString(CLAVE_CORREO, correo).apply();
                        resultText.setText("Usuario y contraseña correctos, se recordará el correo para el siguiente acceso.");
                    } else {
                        preferencias.edit().remove(CLAVE_CORREO).apply();
                        resultText.setText("Usuario y contraseña correctos");
                    }
                    resultText.setVisibility(View.VISIBLE);
                    resultText.setTextColor(Color.GREEN);
                } else {
                    resultText.setVisibility(View.VISIBLE);
                    resultText.setText("Usuario o contraseña incorrectos");
                    resultText.setTextColor(Color.RED);
                }
            }
        });
    }
}
