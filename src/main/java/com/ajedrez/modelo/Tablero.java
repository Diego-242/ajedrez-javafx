package com.ajedrez.modelo;

public class Tablero {
    public static final int TAM = 8;

    private final Pieza[][] casillas;

    private Tablero() {
        this.casillas = new Pieza[TAM][TAM];
    }

    private Tablero(Pieza[][] casillas) {
        this.casillas = casillas;
    }

    public static Tablero inicial() {
        Tablero tablero = new Tablero();
        tablero.colocarFila(0, Bando.NEGRO);
        tablero.colocarPeones(1, Bando.NEGRO);
        tablero.colocarPeones(6, Bando.BLANCO);
        tablero.colocarFila(7, Bando.BLANCO);
        return tablero;
    }

    private void colocarFila(int fila, Bando bando) {
        TipoPieza[] orden = {
                TipoPieza.TORRE, TipoPieza.CABALLO, TipoPieza.ALFIL, TipoPieza.REINA,
                TipoPieza.REY, TipoPieza.ALFIL, TipoPieza.CABALLO, TipoPieza.TORRE
        };
        for (int columna = 0; columna < TAM; columna++) {
            casillas[fila][columna] = new Pieza(orden[columna], bando);
        }
    }

    private void colocarPeones(int fila, Bando bando) {
        for (int columna = 0; columna < TAM; columna++) {
            casillas[fila][columna] = new Pieza(TipoPieza.PEON, bando);
        }
    }

    public boolean dentro(int fila, int columna) {
        return fila >= 0 && fila < TAM && columna >= 0 && columna < TAM;
    }

    public Pieza get(int fila, int columna) {
        if (!dentro(fila, columna)) {
            return null;
        }
        return casillas[fila][columna];
    }

    public void set(int fila, int columna, Pieza pieza) {
        if (dentro(fila, columna)) {
            casillas[fila][columna] = pieza;
        }
    }

    public Tablero copia() {
        Pieza[][] copia = new Pieza[TAM][TAM];
        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                Pieza pieza = casillas[fila][columna];
                if (pieza != null) {
                    copia[fila][columna] = pieza.copia();
                }
            }
        }
        return new Tablero(copia);
    }

    public void aplicar(Movimiento movimiento) {
        int filaOrigen = movimiento.getFilaOrigen();
        int colOrigen = movimiento.getColOrigen();
        int filaDestino = movimiento.getFilaDestino();
        int colDestino = movimiento.getColDestino();

        Pieza pieza = get(filaOrigen, colOrigen);
        if (pieza == null) {
            return;
        }

        set(filaOrigen, colOrigen, null);

        if (movimiento.getTipo() == TipoMovimiento.AL_PASO) {
            set(filaOrigen, colDestino, null);
        } else if (movimiento.getTipo() == TipoMovimiento.ENROQUE_CORTO) {
            moverTorre(filaOrigen, 7, 5);
        } else if (movimiento.getTipo() == TipoMovimiento.ENROQUE_LARGO) {
            moverTorre(filaOrigen, 0, 3);
        }

        pieza.setMovida(true);

        if (movimiento.getPromocion() != null) {
            Pieza promovida = new Pieza(movimiento.getPromocion(), pieza.getBando());
            promovida.setMovida(true);
            set(filaDestino, colDestino, promovida);
        } else {
            set(filaDestino, colDestino, pieza);
        }
    }

    private void moverTorre(int fila, int columnaOrigen, int columnaDestino) {
        Pieza torre = get(fila, columnaOrigen);
        set(fila, columnaOrigen, null);
        if (torre != null) {
            torre.setMovida(true);
            set(fila, columnaDestino, torre);
        }
    }
}
