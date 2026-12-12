package com.ajedrez.modelo;

public enum Bando {
    BLANCO,
    NEGRO;

    public Bando contrario() {
        return this == BLANCO ? NEGRO : BLANCO;
    }

    public String nombre() {
        return this == BLANCO ? "blancas" : "negras";
    }
}
