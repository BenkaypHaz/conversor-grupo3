package com.uth.conversor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

public class ConversionAdapter extends BaseAdapter {

    private final Context context;
    private final List<Conversion> conversiones;

    public ConversionAdapter(Context context, List<Conversion> conversiones) {
        this.context = context;
        this.conversiones = conversiones;
    }

    @Override
    public int getCount() {
        return conversiones.size();
    }

    @Override
    public Object getItem(int position) {
        return conversiones.get(position);
    }

    @Override
    public long getItemId(int position) {
        return conversiones.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_conversion, parent, false);
        }

        TextView txtTitulo = convertView.findViewById(R.id.txtTituloItem);
        TextView txtDetalle = convertView.findViewById(R.id.txtDetalleItem);

        Conversion conversion = conversiones.get(position);

        String estrella = conversion.isFavorito() ? "★ " : "";
        txtTitulo.setText(String.format(Locale.getDefault(), "%s%.2f %s = %.2f %s",
                estrella, conversion.getMonto(), conversion.getOrigen(),
                conversion.getResultado(), conversion.getDestino()));
        txtDetalle.setText(conversion.getFecha());

        return convertView;
    }
}
