package com.uth.conversor;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "conversor.db";
    private static final int VERSION_BD = 1;

    public static final String[] MONEDAS = {"USD", "GTQ", "HNL", "NIO", "CRC", "PAB", "BZD"};

    public static final String TABLA_RATES = "rates";
    public static final String TABLA_CONVERSIONS = "conversions";
    public static final String TABLA_CUSTOM = "custom_rates";

    public DatabaseHelper(@Nullable Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLA_RATES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "from_code TEXT, " +
                "to_code TEXT, " +
                "rate REAL)");

        db.execSQL("CREATE TABLE " + TABLA_CONVERSIONS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "from_code TEXT, " +
                "to_code TEXT, " +
                "amount REAL, " +
                "result REAL, " +
                "date TEXT, " +
                "is_favorite INTEGER)");

        db.execSQL("CREATE TABLE " + TABLA_CUSTOM + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "from_code TEXT, " +
                "to_code TEXT, " +
                "rate REAL, " +
                "is_favorite INTEGER)");

        cargarTasas(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_RATES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CONVERSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CUSTOM);
        onCreate(db);
    }

    private void cargarTasas(SQLiteDatabase db) {
        insertarTasa(db, "USD", 1.0);
        insertarTasa(db, "GTQ", 0.13);
        insertarTasa(db, "HNL", 0.040);
        insertarTasa(db, "NIO", 0.027);
        insertarTasa(db, "CRC", 0.0019);
        insertarTasa(db, "PAB", 1.0);
        insertarTasa(db, "BZD", 0.50);
    }

    private void insertarTasa(SQLiteDatabase db, String codigo, double valor) {
        ContentValues valores = new ContentValues();
        valores.put("from_code", codigo);
        valores.put("to_code", "USD");
        valores.put("rate", valor);
        db.insert(TABLA_RATES, null, valores);
    }

    private double tasaHaciaUsd(String codigo) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_RATES, new String[]{"rate"},
                "from_code = ? AND to_code = ?",
                new String[]{codigo, "USD"}, null, null, null);
        double valor = 0;
        if (cursor.moveToFirst()) {
            valor = cursor.getDouble(0);
        }
        cursor.close();
        return valor;
    }

    public double obtenerTasa(String origen, String destino) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_CUSTOM, new String[]{"rate"},
                "from_code = ? AND to_code = ?",
                new String[]{origen, destino}, null, null, "id DESC", "1");
        if (cursor.moveToFirst()) {
            double personalizada = cursor.getDouble(0);
            cursor.close();
            return personalizada;
        }
        cursor.close();

        double tasaOrigen = tasaHaciaUsd(origen);
        double tasaDestino = tasaHaciaUsd(destino);
        if (tasaDestino == 0) {
            return 0;
        }
        return tasaOrigen / tasaDestino;
    }

    public long guardarConversion(Conversion conversion) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("from_code", conversion.getOrigen());
        valores.put("to_code", conversion.getDestino());
        valores.put("amount", conversion.getMonto());
        valores.put("result", conversion.getResultado());
        valores.put("date", conversion.getFecha());
        valores.put("is_favorite", conversion.isFavorito() ? 1 : 0);
        long id = db.insert(TABLA_CONVERSIONS, null, valores);
        db.close();
        return id;
    }

    public List<Conversion> obtenerConversiones() {
        List<Conversion> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_CONVERSIONS, null, null, null, null, null, "id DESC");

        if (cursor.moveToFirst()) {
            do {
                Conversion conversion = new Conversion(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("from_code")),
                        cursor.getString(cursor.getColumnIndexOrThrow("to_code")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("result")),
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("is_favorite")) == 1
                );
                lista.add(conversion);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public List<Conversion> obtenerConversionesFavoritas() {
        List<Conversion> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_CONVERSIONS, null, "is_favorite = ?",
                new String[]{"1"}, null, null, "id DESC");

        if (cursor.moveToFirst()) {
            do {
                Conversion conversion = new Conversion(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("from_code")),
                        cursor.getString(cursor.getColumnIndexOrThrow("to_code")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("amount")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("result")),
                        cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("is_favorite")) == 1
                );
                lista.add(conversion);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public void cambiarFavoritoConversion(int id, boolean favorito) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("is_favorite", favorito ? 1 : 0);
        db.update(TABLA_CONVERSIONS, valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public long agregarTasa(Tasa tasa) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("from_code", tasa.getOrigen());
        valores.put("to_code", tasa.getDestino());
        valores.put("rate", tasa.getValor());
        valores.put("is_favorite", tasa.isFavorito() ? 1 : 0);
        long id = db.insert(TABLA_CUSTOM, null, valores);
        db.close();
        return id;
    }

    public List<Tasa> obtenerTasas() {
        List<Tasa> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_CUSTOM, null, null, null, null, null, "id DESC");

        if (cursor.moveToFirst()) {
            do {
                Tasa tasa = new Tasa(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("from_code")),
                        cursor.getString(cursor.getColumnIndexOrThrow("to_code")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("rate")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("is_favorite")) == 1
                );
                lista.add(tasa);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public List<Tasa> obtenerTasasFavoritas() {
        List<Tasa> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLA_CUSTOM, null, "is_favorite = ?",
                new String[]{"1"}, null, null, "id DESC");

        if (cursor.moveToFirst()) {
            do {
                Tasa tasa = new Tasa(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("from_code")),
                        cursor.getString(cursor.getColumnIndexOrThrow("to_code")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("rate")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("is_favorite")) == 1
                );
                lista.add(tasa);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public void cambiarFavoritoTasa(int id, boolean favorito) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("is_favorite", favorito ? 1 : 0);
        db.update(TABLA_CUSTOM, valores, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void eliminarTasa(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLA_CUSTOM, "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }
}
