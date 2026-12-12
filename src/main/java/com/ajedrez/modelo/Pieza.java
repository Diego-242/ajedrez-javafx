package com.ajedrez.modelo;

public class Pieza {
    private final TipoPieza tipo;
    private final Bando bando;
    private boolean movida;

    public Pieza(TipoPieza tipo, Bando bando) {
        this.tipo = tipo;
        this.bando = bando;
    }

    public TipoPieza getTipo() {
        return tipo;
    }

    public Bando getBando() {
        return bando;
    }

    public boolean isMovida() {
        return movida;
    }

    public void setMovida(boolean movida) {
        this.movida = movida;
    }

    public String getSimbolo() {
        return tipo.getSimbolo();
    }

    public Pieza copia() {
        Pieza copia = new Pieza(tipo, bando);
        copia.movida = movida;
        return copia;
    }
}
