package com.ajedrez.modelo;

public enum TipoPieza {
    REY("R", "Rey", "\u265A"),
    REINA("D", "Reina", "\u265B"),
    TORRE("T", "Torre", "\u265C"),
    ALFIL("A", "Alfil", "\u265D"),
    CABALLO("C", "Caballo", "\u265E"),
    PEON("", "Pe\u00f3n", "\u265F");

    private final String letra;
    private final String nombre;
    private final String simbolo;

    TipoPieza(String letra, String nombre, String simbolo) {
        this.letra = letra;
        this.nombre = nombre;
        this.simbolo = simbolo;
    }

    public String getLetra() {
        return letra;
    }

    public String getNombre() {
        return nombre;
    }

    public String getSimbolo() {
        return simbolo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
