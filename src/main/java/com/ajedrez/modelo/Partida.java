package com.ajedrez.modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class Partida {
    private Tablero tablero;
    private Bando turno;
    private int filaAlPaso;
    private int colAlPaso;
    private EstadoPartida estado;
    private final List<String> historial = new ArrayList<>();
    private final List<Pieza> capturadas = new ArrayList<>();
    private final Deque<Instantanea> pilaDeshacer = new ArrayDeque<>();

    public Partida() {
        nueva();
    }

    public void nueva() {
        tablero = Tablero.inicial();
        turno = Bando.BLANCO;
        filaAlPaso = -1;
        colAlPaso = -1;
        historial.clear();
        capturadas.clear();
        pilaDeshacer.clear();
        actualizarEstado();
    }

    public Tablero getTablero() {
        return tablero;
    }

    public Bando getTurno() {
        return turno;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public List<String> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    public List<Pieza> getCapturadas() {
        return Collections.unmodifiableList(capturadas);
    }

    public boolean puedeDeshacer() {
        return !pilaDeshacer.isEmpty();
    }

    public boolean esCasillaAlPaso(int fila, int columna) {
        return filaAlPaso == fila && colAlPaso == columna;
    }

    public List<Movimiento> movimientosLegales() {
        return Reglas.movimientosLegales(this);
    }

    public List<Movimiento> movimientosLegalesDesde(int fila, int columna) {
        List<Movimiento> resultado = new ArrayList<>();
        for (Movimiento movimiento : movimientosLegales()) {
            if (movimiento.getFilaOrigen() == fila && movimiento.getColOrigen() == columna) {
                resultado.add(movimiento);
            }
        }
        return resultado;
    }

    public boolean mover(int filaOrigen, int columnaOrigen, int filaDestino, int columnaDestino,
                         TipoPieza promocionElegida) {
        if (estado.estaTerminada()) {
            return false;
        }

        List<Movimiento> legales = movimientosLegales();
        List<Movimiento> opciones = new ArrayList<>();
        for (Movimiento movimiento : legales) {
            if (movimiento.getFilaOrigen() == filaOrigen
                    && movimiento.getColOrigen() == columnaOrigen
                    && movimiento.getFilaDestino() == filaDestino
                    && movimiento.getColDestino() == columnaDestino) {
                opciones.add(movimiento);
            }
        }

        if (opciones.isEmpty()) {
            return false;
        }

        Movimiento elegido = opciones.get(0);
        if (elegido.esPromocion()) {
            TipoPieza tipo = promocionElegida != null ? promocionElegida : TipoPieza.REINA;
            for (Movimiento opcion : opciones) {
                if (opcion.getPromocion() == tipo) {
                    elegido = opcion;
                    break;
                }
            }
        }

        ejecutar(elegido, desambiguar(elegido, legales));
        return true;
    }

    public boolean deshacer() {
        if (pilaDeshacer.isEmpty()) {
            return false;
        }

        Instantanea instantanea = pilaDeshacer.pop();
        tablero = instantanea.tablero;
        turno = instantanea.turno;
        filaAlPaso = instantanea.filaAlPaso;
        colAlPaso = instantanea.colAlPaso;
        estado = instantanea.estado;

        while (historial.size() > instantanea.tamHistorial) {
            historial.remove(historial.size() - 1);
        }
        while (capturadas.size() > instantanea.tamCapturadas) {
            capturadas.remove(capturadas.size() - 1);
        }

        return true;
    }

    private void ejecutar(Movimiento movimiento, String origen) {
        pilaDeshacer.push(new Instantanea(tablero.copia(), turno, filaAlPaso, colAlPaso,
                estado, historial.size(), capturadas.size()));

        Pieza pieza = movimiento.getPieza();
        boolean doblePeon = pieza.getTipo() == TipoPieza.PEON
                && Math.abs(movimiento.getFilaDestino() - movimiento.getFilaOrigen()) == 2;

        if (movimiento.getCapturada() != null) {
            capturadas.add(movimiento.getCapturada());
        }

        tablero.aplicar(movimiento);

        if (doblePeon) {
            filaAlPaso = (movimiento.getFilaOrigen() + movimiento.getFilaDestino()) / 2;
            colAlPaso = movimiento.getColOrigen();
        } else {
            filaAlPaso = -1;
            colAlPaso = -1;
        }

        Bando bandoMovedor = turno;
        turno = turno.contrario();
        actualizarEstado();
        historial.add(notacion(movimiento, bandoMovedor, origen));
    }

    private void actualizarEstado() {
        List<Movimiento> legales = movimientosLegales();
        boolean jaque = Reglas.enJaque(tablero, turno);

        if (legales.isEmpty()) {
            estado = jaque ? EstadoPartida.JAQUE_MATE : EstadoPartida.TABLAS;
        } else if (jaque) {
            estado = EstadoPartida.JAQUE;
        } else if (Reglas.materialInsuficiente(tablero)) {
            estado = EstadoPartida.TABLAS;
        } else {
            estado = EstadoPartida.EN_JUEGO;
        }
    }

    private String desambiguar(Movimiento elegido, List<Movimiento> legales) {
        TipoPieza tipo = elegido.getPieza().getTipo();
        if (tipo == TipoPieza.PEON || tipo == TipoPieza.REY) {
            return "";
        }

        boolean hayOtraPieza = false;
        boolean comparteColumna = false;
        boolean comparteFila = false;
        for (Movimiento opcion : legales) {
            if (opcion == elegido || opcion.getPieza().getTipo() != tipo
                    || opcion.getFilaDestino() != elegido.getFilaDestino()
                    || opcion.getColDestino() != elegido.getColDestino()) {
                continue;
            }
            hayOtraPieza = true;
            comparteColumna |= opcion.getColOrigen() == elegido.getColOrigen();
            comparteFila |= opcion.getFilaOrigen() == elegido.getFilaOrigen();
        }

        if (!hayOtraPieza) {
            return "";
        }
        String columna = String.valueOf((char) ('a' + elegido.getColOrigen()));
        String fila = String.valueOf(8 - elegido.getFilaOrigen());
        if (!comparteColumna) {
            return columna;
        }
        return comparteFila ? columna + fila : fila;
    }

    private String notacion(Movimiento movimiento, Bando bandoMovedor, String origen) {
        String base;

        if (movimiento.getTipo() == TipoMovimiento.ENROQUE_CORTO) {
            base = "O-O";
        } else if (movimiento.getTipo() == TipoMovimiento.ENROQUE_LARGO) {
            base = "O-O-O";
        } else {
            Pieza pieza = movimiento.getPieza();
            String columnaOrigen = String.valueOf((char) ('a' + movimiento.getColOrigen()));
            String destino = String.valueOf((char) ('a' + movimiento.getColDestino()))
                    + (8 - movimiento.getFilaDestino());

            if (pieza.getTipo() == TipoPieza.PEON) {
                base = (movimiento.getCapturada() != null ? columnaOrigen + "x" : "") + destino;
                if (movimiento.getPromocion() != null) {
                    base += "=" + movimiento.getPromocion().getLetra();
                }
            } else {
                base = pieza.getTipo().getLetra() + origen;
                if (movimiento.getCapturada() != null) {
                    base += "x";
                }
                base += destino;
            }

            if (movimiento.getTipo() == TipoMovimiento.AL_PASO) {
                base += " a.p.";
            }
        }

        if (estado == EstadoPartida.JAQUE_MATE) {
            base += "#";
        } else if (estado == EstadoPartida.JAQUE) {
            base += "+";
        }

        int numero = historial.size() / 2 + 1;
        String prefijo = bandoMovedor == Bando.BLANCO ? numero + ". " : "";
        return prefijo + base;
    }

    private static final class Instantanea {
        private final Tablero tablero;
        private final Bando turno;
        private final int filaAlPaso;
        private final int colAlPaso;
        private final EstadoPartida estado;
        private final int tamHistorial;
        private final int tamCapturadas;

        private Instantanea(Tablero tablero, Bando turno, int filaAlPaso, int colAlPaso,
                            EstadoPartida estado, int tamHistorial, int tamCapturadas) {
            this.tablero = tablero;
            this.turno = turno;
            this.filaAlPaso = filaAlPaso;
            this.colAlPaso = colAlPaso;
            this.estado = estado;
            this.tamHistorial = tamHistorial;
            this.tamCapturadas = tamCapturadas;
        }
    }
}
