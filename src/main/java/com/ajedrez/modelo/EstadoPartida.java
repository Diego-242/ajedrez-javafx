package com.ajedrez.modelo;

public enum EstadoPartida {
    EN_JUEGO,
    JAQUE,
    JAQUE_MATE,
    TABLAS;

    public boolean estaTerminada() {
        return this == JAQUE_MATE || this == TABLAS;
    }
}
