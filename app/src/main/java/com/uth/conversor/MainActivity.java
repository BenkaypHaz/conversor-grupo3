package com.uth.conversor;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText edtMonto;
    private Spinner spnOrigen;
    private Spinner spnDestino;

    private DatabaseHelper bd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new DatabaseHelper(this);

        edtMonto = findViewById(R.id.edtMonto);
        spnOrigen = findViewById(R.id.spnOrigen);
        spnDestino = findViewById(R.id.spnDestino);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, DatabaseHelper.MONEDAS);
        spnOrigen.setAdapter(adapter);
        spnDestino.setAdapter(adapter);
        spnOrigen.setSelection(1);
        spnDestino.setSelection(0);

        Button btnConvertir = findViewById(R.id.btnConvertir);
        Button btnHistorial = findViewById(R.id.btnHistorial);
        Button btnConversionesFavoritas = findViewById(R.id.btnConversionesFavoritas);
        Button btnFavoritas = findViewById(R.id.btnFavoritas);
        Button btnTasas = findViewById(R.id.btnTasas);

        btnConvertir.setOnClickListener(v -> convertir());
        btnHistorial.setOnClickListener(v ->
                startActivity(new Intent(this, HistorialActivity.class)));
        btnConversionesFavoritas.setOnClickListener(v -> mostrarConversionesFavoritas());
        btnFavoritas.setOnClickListener(v -> mostrarTasasFavoritas());
        btnTasas.setOnClickListener(v ->
                startActivity(new Intent(this, TasasActivity.class)));
    }

    private void mostrarConversionesFavoritas() {
        List<Conversion> favoritas = bd.obtenerConversionesFavoritas();
        if (favoritas.isEmpty()) {
            Toast.makeText(this, "Aún no tienes conversiones favoritas", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] opciones = new String[favoritas.size()];
        for (int i = 0; i < favoritas.size(); i++) {
            Conversion conversion = favoritas.get(i);
            opciones[i] = String.format(Locale.getDefault(), "%.2f %s = %.2f %s",
                    conversion.getMonto(), conversion.getOrigen(),
                    conversion.getResultado(), conversion.getDestino());
        }

        new AlertDialog.Builder(this)
                .setTitle("Conversiones favoritas")
                .setItems(opciones, (dialog, which) -> {
                    Conversion conversion = favoritas.get(which);
                    edtMonto.setText(String.format(Locale.getDefault(), "%.2f", conversion.getMonto()));
                    spnOrigen.setSelection(indiceMoneda(conversion.getOrigen()));
                    spnDestino.setSelection(indiceMoneda(conversion.getDestino()));
                    Toast.makeText(this, "Conversión favorita cargada", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void mostrarTasasFavoritas() {
        List<Tasa> favoritas = bd.obtenerTasasFavoritas();
        if (favoritas.isEmpty()) {
            Toast.makeText(this, "Aún no tienes tasas favoritas", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] opciones = new String[favoritas.size()];
        for (int i = 0; i < favoritas.size(); i++) {
            Tasa tasa = favoritas.get(i);
            opciones[i] = String.format(Locale.getDefault(), "1 %s = %.4f %s",
                    tasa.getOrigen(), tasa.getValor(), tasa.getDestino());
        }

        new AlertDialog.Builder(this)
                .setTitle("Tasas favoritas")
                .setItems(opciones, (dialog, which) -> {
                    Tasa tasa = favoritas.get(which);
                    spnOrigen.setSelection(indiceMoneda(tasa.getOrigen()));
                    spnDestino.setSelection(indiceMoneda(tasa.getDestino()));
                    Toast.makeText(this, "Tasa favorita aplicada", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private int indiceMoneda(String codigo) {
        for (int i = 0; i < DatabaseHelper.MONEDAS.length; i++) {
            if (DatabaseHelper.MONEDAS[i].equals(codigo)) {
                return i;
            }
        }
        return 0;
    }

    private void convertir() {
        String textoMonto = edtMonto.getText().toString().trim();
        if (TextUtils.isEmpty(textoMonto)) {
            edtMonto.setError("Ingresa un monto");
            return;
        }

        double monto = Double.parseDouble(textoMonto);
        if (monto <= 0) {
            edtMonto.setError("El monto debe ser mayor a cero");
            return;
        }

        String origen = spnOrigen.getSelectedItem().toString();
        String destino = spnDestino.getSelectedItem().toString();

        double tasa = bd.obtenerTasa(origen, destino);
        if (tasa == 0) {
            Toast.makeText(this, "No hay tasa disponible para esa conversión", Toast.LENGTH_SHORT).show();
            return;
        }

        double resultado = monto * tasa;
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        Conversion conversion = new Conversion(0, origen, destino, monto, resultado, fecha, false);
        bd.guardarConversion(conversion);

        Intent intent = new Intent(this, ResultadoActivity.class);
        intent.putExtra("origen", origen);
        intent.putExtra("destino", destino);
        intent.putExtra("monto", monto);
        intent.putExtra("tasa", tasa);
        intent.putExtra("resultado", resultado);
        startActivity(intent);
    }
}
