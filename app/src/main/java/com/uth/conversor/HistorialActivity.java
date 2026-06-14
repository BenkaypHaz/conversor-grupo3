package com.uth.conversor;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;
import java.util.Locale;

public class HistorialActivity extends AppCompatActivity {

    private ListView listaHistorial;
    private TextView txtVacio;
    private DatabaseHelper bd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historial);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new DatabaseHelper(this);

        listaHistorial = findViewById(R.id.listaHistorial);
        txtVacio = findViewById(R.id.txtVacio);

        listaHistorial.setOnItemClickListener((parent, view, position, id) -> {
            Conversion conversion = (Conversion) parent.getItemAtPosition(position);
            mostrarDetalle(conversion);
        });

        listarConversiones();
    }

    private void listarConversiones() {
        List<Conversion> conversiones = bd.obtenerConversiones();
        ConversionAdapter adapter = new ConversionAdapter(this, conversiones);
        listaHistorial.setAdapter(adapter);
        txtVacio.setVisibility(conversiones.isEmpty() ? TextView.VISIBLE : TextView.GONE);
    }

    private void mostrarDetalle(Conversion conversion) {
        double tasa = conversion.getMonto() != 0 ? conversion.getResultado() / conversion.getMonto() : 0;
        String detalle = String.format(Locale.getDefault(),
                "Monto: %.2f %s\nResultado: %.2f %s\nTasa aplicada: 1 %s = %.4f %s\nFecha: %s",
                conversion.getMonto(), conversion.getOrigen(),
                conversion.getResultado(), conversion.getDestino(),
                conversion.getOrigen(), tasa, conversion.getDestino(),
                conversion.getFecha());

        String textoFavorito = conversion.isFavorito() ? "Quitar de favoritos" : "Marcar como favorito";

        new AlertDialog.Builder(this)
                .setTitle("Detalle de la conversión")
                .setMessage(detalle)
                .setPositiveButton(textoFavorito, (dialog, which) -> {
                    bd.cambiarFavoritoConversion(conversion.getId(), !conversion.isFavorito());
                    listarConversiones();
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }
}
