package com.uth.conversor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

public class TasaAdapter extends BaseAdapter {

    private final Context context;
    private final List<Tasa> tasas;

    public TasaAdapter(Context context, List<Tasa> tasas) {
        this.context = context;
        this.tasas = tasas;
    }

    @Override
    public int getCount() {
        return tasas.size();
    }

    @Override
    public Object getItem(int position) {
        return tasas.get(position);
    }

    @Override
    public long getItemId(int position) {
        return tasas.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_tasa, parent, false);
        }

        TextView txtTitulo = convertView.findViewById(R.id.txtTituloItem);
        TextView txtDetalle = convertView.findViewById(R.id.txtDetalleItem);

        Tasa tasa = tasas.get(position);

        String estrella = tasa.isFavorito() ? "★ " : "";
        txtTitulo.setText(String.format(Locale.getDefault(), "%s1 %s = %.4f %s",
                estrella, tasa.getOrigen(), tasa.getValor(), tasa.getDestino()));
        txtDetalle.setText("Tasa personalizada");

        return convertView;
    }
}
