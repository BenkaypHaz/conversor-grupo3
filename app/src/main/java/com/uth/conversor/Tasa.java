package com.uth.conversor;

public class Tasa {

    private int id;
    private String origen;
    private String destino;
    private double valor;
    private boolean favorito;

    public Tasa() {
    }

    public Tasa(int id, String origen, String destino, double valor, boolean favorito) {
        this.id = id;
        this.origen = origen;
        this.destino = destino;
        this.valor = valor;
        this.favorito = favorito;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }
}
