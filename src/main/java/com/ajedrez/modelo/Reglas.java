package com.ajedrez.modelo;

import java.util.ArrayList;
import java.util.List;

public final class Reglas {
    private static final int[][] SALTOS_CABALLO = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    private static final int[][] DIRECCIONES_REY = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1}, {0, 1},
            {1, -1}, {1, 0}, {1, 1}
    };

    private static final int[][] DIRECCIONES_DIAGONALES = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    private static final int[][] DIRECCIONES_RECTAS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    private static final TipoPieza[] PROMOCIONES = {
            TipoPieza.REINA, TipoPieza.TORRE, TipoPieza.ALFIL, TipoPieza.CABALLO
    };

    private Reglas() {
    }

    public static List<Movimiento> movimientosLegales(Partida partida) {
        List<Movimiento> legales = new ArrayList<>();
        Tablero tablero = partida.getTablero();
        Bando turno = partida.getTurno();

        for (int fila = 0; fila < Tablero.TAM; fila++) {
            for (int columna = 0; columna < Tablero.TAM; columna++) {
                Pieza pieza = tablero.get(fila, columna);
                if (pieza == null || pieza.getBando() != turno) {
                    continue;
                }
                for (Movimiento movimiento : movimientosPseudoLegales(partida, fila, columna)) {
                    Tablero copia = tablero.copia();
                    copia.aplicar(movimiento);
                    if (!enJaque(copia, turno)) {
                        legales.add(movimiento);
                    }
                }
            }
        }

        return legales;
    }

    private static List<Movimiento> movimientosPseudoLegales(Partida partida, int fila, int columna) {
        List<Movimiento> movimientos = new ArrayList<>();
        Tablero tablero = partida.getTablero();
        Pieza pieza = tablero.get(fila, columna);
        if (pieza == null) {
            return movimientos;
        }

        switch (pieza.getTipo()) {
            case PEON:
                movimientosPeon(partida, fila, columna, pieza, movimientos);
                break;
            case CABALLO:
                movimientosCaballo(tablero, fila, columna, pieza, movimientos);
                break;
            case ALFIL:
                movimientosDeslizantes(tablero, fila, columna, pieza, DIRECCIONES_DIAGONALES, movimientos);
                break;
            case TORRE:
                movimientosDeslizantes(tablero, fila, columna, pieza, DIRECCIONES_RECTAS, movimientos);
                break;
            case REINA:
                movimientosDeslizantes(tablero, fila, columna, pieza, DIRECCIONES_DIAGONALES, movimientos);
                movimientosDeslizantes(tablero, fila, columna, pieza, DIRECCIONES_RECTAS, movimientos);
                break;
            case REY:
                movimientosRey(partida, fila, columna, pieza, movimientos);
                break;
            default:
                break;
        }

        return movimientos;
    }

    private static void movimientosPeon(Partida partida, int fila, int columna, Pieza pieza,
                                        List<Movimiento> movimientos) {
        Tablero tablero = partida.getTablero();
        int direccion = pieza.getBando() == Bando.BLANCO ? -1 : 1;
        int filaInicio = pieza.getBando() == Bando.BLANCO ? 6 : 1;
        int filaPromocion = pieza.getBando() == Bando.BLANCO ? 0 : 7;
        int filaAvance = fila + direccion;

        if (tablero.dentro(filaAvance, columna) && tablero.get(filaAvance, columna) == null) {
            agregarMovimientoPeon(pieza, fila, columna, filaAvance, columna, null,
                    filaPromocion, movimientos);

            int filaDoble = fila + 2 * direccion;
            if (fila == filaInicio && tablero.get(filaDoble, columna) == null) {
                movimientos.add(new Movimiento(pieza, fila, columna, filaDoble, columna,
                        TipoMovimiento.NORMAL, null, null));
            }
        }

        for (int desplazamiento : new int[]{-1, 1}) {
            int columnaCaptura = columna + desplazamiento;
            if (!tablero.dentro(filaAvance, columnaCaptura)) {
                continue;
            }

            Pieza enDestino = tablero.get(filaAvance, columnaCaptura);
            if (enDestino != null && enDestino.getBando() != pieza.getBando()) {
                agregarMovimientoPeon(pieza, fila, columna, filaAvance, columnaCaptura,
                        enDestino, filaPromocion, movimientos);
            } else if (enDestino == null && partida.esCasillaAlPaso(filaAvance, columnaCaptura)) {
                Pieza capturada = tablero.get(fila, columnaCaptura);
                if (capturada != null && capturada.getTipo() == TipoPieza.PEON
                        && capturada.getBando() != pieza.getBando()) {
                    movimientos.add(new Movimiento(pieza, fila, columna, filaAvance, columnaCaptura,
                            TipoMovimiento.AL_PASO, null, capturada));
                }
            }
        }
    }

    private static void agregarMovimientoPeon(Pieza pieza, int filaOrigen, int columnaOrigen,
                                              int filaDestino, int columnaDestino, Pieza capturada,
                                              int filaPromocion, List<Movimiento> movimientos) {
        if (filaDestino == filaPromocion) {
            for (TipoPieza promocion : PROMOCIONES) {
                movimientos.add(new Movimiento(pieza, filaOrigen, columnaOrigen, filaDestino,
                        columnaDestino, TipoMovimiento.NORMAL, promocion, capturada));
            }
        } else {
            movimientos.add(new Movimiento(pieza, filaOrigen, columnaOrigen, filaDestino,
                    columnaDestino, TipoMovimiento.NORMAL, null, capturada));
        }
    }

    private static void movimientosCaballo(Tablero tablero, int fila, int columna, Pieza pieza,
                                          List<Movimiento> movimientos) {
        for (int[] salto : SALTOS_CABALLO) {
            int filaDestino = fila + salto[0];
            int columnaDestino = columna + salto[1];
            if (!tablero.dentro(filaDestino, columnaDestino)) {
                continue;
            }
            Pieza enDestino = tablero.get(filaDestino, columnaDestino);
            if (enDestino == null || enDestino.getBando() != pieza.getBando()) {
                movimientos.add(new Movimiento(pieza, fila, columna, filaDestino, columnaDestino,
                        TipoMovimiento.NORMAL, null, enDestino));
            }
        }
    }

    private static void movimientosDeslizantes(Tablero tablero, int fila, int columna, Pieza pieza,
                                                int[][] direcciones, List<Movimiento> movimientos) {
        for (int[] direccion : direcciones) {
            int filaDestino = fila + direccion[0];
            int columnaDestino = columna + direccion[1];

            while (tablero.dentro(filaDestino, columnaDestino)) {
                Pieza enDestino = tablero.get(filaDestino, columnaDestino);
                if (enDestino == null) {
                    movimientos.add(new Movimiento(pieza, fila, columna, filaDestino, columnaDestino,
                            TipoMovimiento.NORMAL, null, null));
                } else {
                    if (enDestino.getBando() != pieza.getBando()) {
                        movimientos.add(new Movimiento(pieza, fila, columna, filaDestino, columnaDestino,
                                TipoMovimiento.NORMAL, null, enDestino));
                    }
                    break;
                }
                filaDestino += direccion[0];
                columnaDestino += direccion[1];
            }
        }
    }

    private static void movimientosRey(Partida partida, int fila, int columna, Pieza pieza,
                                       List<Movimiento> movimientos) {
        Tablero tablero = partida.getTablero();

        for (int[] direccion : DIRECCIONES_REY) {
            int filaDestino = fila + direccion[0];
            int columnaDestino = columna + direccion[1];
            if (!tablero.dentro(filaDestino, columnaDestino)) {
                continue;
            }
            Pieza enDestino = tablero.get(filaDestino, columnaDestino);
            if (enDestino == null || enDestino.getBando() != pieza.getBando()) {
                movimientos.add(new Movimiento(pieza, fila, columna, filaDestino, columnaDestino,
                        TipoMovimiento.NORMAL, null, enDestino));
            }
        }

        if (pieza.isMovida()) {
            return;
        }

        int filaInicial = pieza.getBando() == Bando.BLANCO ? 7 : 0;
        if (fila != filaInicial || columna != 4) {
            return;
        }
        if (enJaque(tablero, pieza.getBando())) {
            return;
        }

        Bando contrario = pieza.getBando().contrario();
        Pieza torreCorta = tablero.get(filaInicial, 7);
        if (torreCorta != null && torreCorta.getTipo() == TipoPieza.TORRE
                && torreCorta.getBando() == pieza.getBando()
                && !torreCorta.isMovida()
                && tablero.get(filaInicial, 5) == null
                && tablero.get(filaInicial, 6) == null
                && !casillaAtacada(tablero, filaInicial, 5, contrario)
                && !casillaAtacada(tablero, filaInicial, 6, contrario)) {
            movimientos.add(new Movimiento(pieza, fila, columna, filaInicial, 6,
                    TipoMovimiento.ENROQUE_CORTO, null, null));
        }

        Pieza torreLarga = tablero.get(filaInicial, 0);
        if (torreLarga != null && torreLarga.getTipo() == TipoPieza.TORRE
                && torreLarga.getBando() == pieza.getBando()
                && !torreLarga.isMovida()
                && tablero.get(filaInicial, 1) == null
                && tablero.get(filaInicial, 2) == null
                && tablero.get(filaInicial, 3) == null
                && !casillaAtacada(tablero, filaInicial, 3, contrario)
                && !casillaAtacada(tablero, filaInicial, 2, contrario)) {
            movimientos.add(new Movimiento(pieza, fila, columna, filaInicial, 2,
                    TipoMovimiento.ENROQUE_LARGO, null, null));
        }
    }

    public static boolean enJaque(Tablero tablero, Bando bando) {
        for (int fila = 0; fila < Tablero.TAM; fila++) {
            for (int columna = 0; columna < Tablero.TAM; columna++) {
                Pieza pieza = tablero.get(fila, columna);
                if (pieza != null && pieza.getTipo() == TipoPieza.REY && pieza.getBando() == bando) {
                    return casillaAtacada(tablero, fila, columna, bando.contrario());
                }
            }
        }
        return false;
    }

    public static boolean casillaAtacada(Tablero tablero, int fila, int columna, Bando atacante) {
        for (int filaAtacante = 0; filaAtacante < Tablero.TAM; filaAtacante++) {
            for (int columnaAtacante = 0; columnaAtacante < Tablero.TAM; columnaAtacante++) {
                Pieza pieza = tablero.get(filaAtacante, columnaAtacante);
                if (pieza == null || pieza.getBando() != atacante) {
                    continue;
                }
                if (atacaCasilla(tablero, pieza, filaAtacante, columnaAtacante, fila, columna)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean atacaCasilla(Tablero tablero, Pieza pieza, int fila, int columna,
                                         int filaObjetivo, int columnaObjetivo) {
        int diferenciaFila = filaObjetivo - fila;
        int diferenciaColumna = columnaObjetivo - columna;

        switch (pieza.getTipo()) {
            case PEON:
                int direccion = pieza.getBando() == Bando.BLANCO ? -1 : 1;
                return diferenciaFila == direccion && Math.abs(diferenciaColumna) == 1;
            case CABALLO:
                for (int[] salto : SALTOS_CABALLO) {
                    if (salto[0] == diferenciaFila && salto[1] == diferenciaColumna) {
                        return true;
                    }
                }
                return false;
            case REY:
                return Math.abs(diferenciaFila) <= 1 && Math.abs(diferenciaColumna) <= 1
                        && (diferenciaFila != 0 || diferenciaColumna != 0);
            case ALFIL:
                return atacaEnDireccion(tablero, fila, columna, filaObjetivo, columnaObjetivo,
                        DIRECCIONES_DIAGONALES);
            case TORRE:
                return atacaEnDireccion(tablero, fila, columna, filaObjetivo, columnaObjetivo,
                        DIRECCIONES_RECTAS);
            case REINA:
                return atacaEnDireccion(tablero, fila, columna, filaObjetivo, columnaObjetivo,
                        DIRECCIONES_DIAGONALES)
                        || atacaEnDireccion(tablero, fila, columna, filaObjetivo, columnaObjetivo,
                        DIRECCIONES_RECTAS);
            default:
                return false;
        }
    }

    private static boolean atacaEnDireccion(Tablero tablero, int fila, int columna,
                                            int filaObjetivo, int columnaObjetivo,
                                            int[][] direcciones) {
        int diferenciaFila = filaObjetivo - fila;
        int diferenciaColumna = columnaObjetivo - columna;

        for (int[] direccion : direcciones) {
            if (Integer.signum(diferenciaFila) != direccion[0]
                    || Integer.signum(diferenciaColumna) != direccion[1]) {
                continue;
            }

            boolean diagonal = direccion[0] != 0 && direccion[1] != 0;
            if (diagonal && Math.abs(diferenciaFila) != Math.abs(diferenciaColumna)) {
                continue;
            }

            int filaActual = fila + direccion[0];
            int columnaActual = columna + direccion[1];
            boolean libre = true;

            while (filaActual != filaObjetivo || columnaActual != columnaObjetivo) {
                if (tablero.get(filaActual, columnaActual) != null) {
                    libre = false;
                    break;
                }
                filaActual += direccion[0];
                columnaActual += direccion[1];
            }

            if (libre) {
                return true;
            }
        }

        return false;
    }

    public static boolean materialInsuficiente(Tablero tablero) {
        List<TipoPieza> piezas = new ArrayList<>();

        for (int fila = 0; fila < Tablero.TAM; fila++) {
            for (int columna = 0; columna < Tablero.TAM; columna++) {
                Pieza pieza = tablero.get(fila, columna);
                if (pieza != null) {
                    piezas.add(pieza.getTipo());
                }
            }
        }

        if (piezas.contains(TipoPieza.PEON) || piezas.contains(TipoPieza.TORRE)
                || piezas.contains(TipoPieza.REINA)) {
            return false;
        }

        if (piezas.size() <= 2) {
            return true;
        }

        return piezas.size() == 3
                && (piezas.contains(TipoPieza.ALFIL) || piezas.contains(TipoPieza.CABALLO));
    }
}
