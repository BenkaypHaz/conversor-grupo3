package com.uth.conversor;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class ResultadoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_resultado);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String origen = getIntent().getStringExtra("origen");
        String destino = getIntent().getStringExtra("destino");
        double monto = getIntent().getDoubleExtra("monto", 0);
        double tasa = getIntent().getDoubleExtra("tasa", 0);
        double resultado = getIntent().getDoubleExtra("resultado", 0);

        TextView txtMonto = findViewById(R.id.txtMonto);
        TextView txtMonedas = findViewById(R.id.txtMonedas);
        TextView txtTasa = findViewById(R.id.txtTasa);
        TextView txtResultado = findViewById(R.id.txtResultado);

        txtMonto.setText(String.format(Locale.getDefault(), "Monto: %.2f %s", monto, origen));
        txtMonedas.setText(String.format(Locale.getDefault(), "De %s  a  %s", origen, destino));
        txtTasa.setText(String.format(Locale.getDefault(), "Tasa aplicada: 1 %s = %.4f %s",
                origen, tasa, destino));
        txtResultado.setText(String.format(Locale.getDefault(), "%.2f %s", resultado, destino));

        Button btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> finish());
    }
}
