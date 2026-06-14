package com.uth.conversor;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;
import java.util.Locale;

public class TasasActivity extends AppCompatActivity {

    private Spinner spnOrigen;
    private Spinner spnDestino;
    private EditText edtValor;
    private ListView listaTasas;
    private TextView txtVacio;

    private DatabaseHelper bd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tasas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bd = new DatabaseHelper(this);

        spnOrigen = findViewById(R.id.spnOrigen);
        spnDestino = findViewById(R.id.spnDestino);
        edtValor = findViewById(R.id.edtValor);
        listaTasas = findViewById(R.id.listaTasas);
        txtVacio = findViewById(R.id.txtVacio);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, DatabaseHelper.MONEDAS);
        spnOrigen.setAdapter(adapter);
        spnDestino.setAdapter(adapter);
        spnOrigen.setSelection(1);
        spnDestino.setSelection(0);

        Button btnAgregar = findViewById(R.id.btnAgregar);
        btnAgregar.setOnClickListener(v -> agregar());

        listaTasas.setOnItemClickListener((parent, view, position, id) -> {
            Tasa tasa = (Tasa) parent.getItemAtPosition(position);
            mostrarOpciones(tasa);
        });

        listarTasas();
    }

    private void agregar() {
        String textoValor = edtValor.getText().toString().trim();
        if (TextUtils.isEmpty(textoValor)) {
            edtValor.setError("Ingresa el valor de la tasa");
            return;
        }

        double valor = Double.parseDouble(textoValor);
        if (valor <= 0) {
            edtValor.setError("El valor debe ser mayor a cero");
            return;
        }

        String origen = spnOrigen.getSelectedItem().toString();
        String destino = spnDestino.getSelectedItem().toString();
        if (origen.equals(destino)) {
            Toast.makeText(this, "Elige monedas diferentes", Toast.LENGTH_SHORT).show();
            return;
        }

        Tasa tasa = new Tasa(0, origen, destino, valor, false);
        bd.agregarTasa(tasa);
        edtValor.setText("");
        Toast.makeText(this, "Tasa agregada", Toast.LENGTH_SHORT).show();
        listarTasas();
    }

    private void listarTasas() {
        List<Tasa> tasas = bd.obtenerTasas();
        TasaAdapter adapter = new TasaAdapter(this, tasas);
        listaTasas.setAdapter(adapter);
        txtVacio.setVisibility(tasas.isEmpty() ? TextView.VISIBLE : TextView.GONE);
    }

    private void mostrarOpciones(Tasa tasa) {
        String detalle = String.format(Locale.getDefault(),
                "1 %s = %.4f %s", tasa.getOrigen(), tasa.getValor(), tasa.getDestino());
        String textoFavorito = tasa.isFavorito() ? "Quitar de favoritos" : "Marcar como favorito";

        new AlertDialog.Builder(this)
                .setTitle("Tasa personalizada")
                .setMessage(detalle)
                .setPositiveButton(textoFavorito, (dialog, which) -> {
                    bd.cambiarFavoritoTasa(tasa.getId(), !tasa.isFavorito());
                    listarTasas();
                })
                .setNegativeButton("Eliminar", (dialog, which) -> {
                    bd.eliminarTasa(tasa.getId());
                    listarTasas();
                })
                .setNeutralButton("Cerrar", null)
                .show();
    }
}
