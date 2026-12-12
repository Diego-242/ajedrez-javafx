package com.ajedrez.modelo;

public class Movimiento {
    private final Pieza pieza;
    private final int filaOrigen;
    private final int colOrigen;
    private final int filaDestino;
    private final int colDestino;
    private final TipoMovimiento tipo;
    private final TipoPieza promocion;
    private final Pieza capturada;

    public Movimiento(Pieza pieza, int filaOrigen, int colOrigen, int filaDestino, int colDestino,
                      TipoMovimiento tipo, TipoPieza promocion, Pieza capturada) {
        this.pieza = pieza;
        this.filaOrigen = filaOrigen;
        this.colOrigen = colOrigen;
        this.filaDestino = filaDestino;
        this.colDestino = colDestino;
        this.tipo = tipo;
        this.promocion = promocion;
        this.capturada = capturada;
    }

    public Pieza getPieza() {
        return pieza;
    }

    public int getFilaOrigen() {
        return filaOrigen;
    }

    public int getColOrigen() {
        return colOrigen;
    }

    public int getFilaDestino() {
        return filaDestino;
    }

    public int getColDestino() {
        return colDestino;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public TipoPieza getPromocion() {
        return promocion;
    }

    public Pieza getCapturada() {
        return capturada;
    }

    public boolean esPromocion() {
        return promocion != null;
    }

    public boolean esCaptura() {
        return capturada != null;
    }

    public boolean esEnroque() {
        return tipo == TipoMovimiento.ENROQUE_CORTO || tipo == TipoMovimiento.ENROQUE_LARGO;
    }
}
