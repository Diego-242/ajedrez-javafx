package com.ajedrez.controlador;

import com.ajedrez.modelo.Bando;
import com.ajedrez.modelo.EstadoPartida;
import com.ajedrez.modelo.Movimiento;
import com.ajedrez.modelo.Partida;
import com.ajedrez.modelo.Pieza;
import com.ajedrez.modelo.Tablero;
import com.ajedrez.modelo.TipoPieza;
import com.ajedrez.vista.CasillaVista;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ControladorJuego {
    private final Partida partida = new Partida();
    private final CasillaVista[][] casillas = new CasillaVista[Tablero.TAM][Tablero.TAM];

    @FXML private GridPane tableroGrid;
    @FXML private Circle indicadorTurno;
    @FXML private Label etiquetaTurno;
    @FXML private Label etiquetaEstado;
    @FXML private Label capturadasBlancas;
    @FXML private Label capturadasNegras;
    @FXML private VBox listaMovimientos;
    @FXML private ScrollPane scrollMovimientos;
    @FXML private Button botonDeshacer;
    @FXML private Button botonNueva;

    private int filaSeleccionada = -1;
    private int columnaSeleccionada = -1;
    private List<Movimiento> destinos = new ArrayList<>();

    private int ultimaFilaOrigen = -1;
    private int ultimaColumnaOrigen = -1;
    private int ultimaFilaDestino = -1;
    private int ultimaColumnaDestino = -1;

    @FXML
    public void initialize() {
        tableroGrid.setHgap(0);
        tableroGrid.setVgap(0);

        for (int fila = 0; fila < Tablero.TAM; fila++) {
            for (int columna = 0; columna < Tablero.TAM; columna++) {
                CasillaVista casilla = new CasillaVista(fila, columna);
                int filaFinal = fila;
                int columnaFinal = columna;
                casilla.setOnMouseClicked(evento -> alHacerClic(filaFinal, columnaFinal));
                casillas[fila][columna] = casilla;
                tableroGrid.add(casilla, columna, fila);
            }
        }

        actualizarTodo();
    }

    private void alHacerClic(int fila, int columna) {
        if (partida.getEstado().estaTerminada()) {
            return;
        }

        if (fila == filaSeleccionada && columna == columnaSeleccionada) {
            limpiarSeleccion();
            actualizarTodo();
            return;
        }

        if (filaSeleccionada >= 0 && esDestinoLegal(fila, columna)) {
            ejecutarMovimiento(fila, columna);
            return;
        }

        Pieza pieza = partida.getTablero().get(fila, columna);
        if (pieza != null && pieza.getBando() == partida.getTurno()) {
            filaSeleccionada = fila;
            columnaSeleccionada = columna;
            destinos = partida.movimientosLegalesDesde(fila, columna);
        } else {
            limpiarSeleccion();
        }

        actualizarTodo();
    }

    private boolean esDestinoLegal(int fila, int columna) {
        for (Movimiento movimiento : destinos) {
            if (movimiento.getFilaDestino() == fila && movimiento.getColDestino() == columna) {
                return true;
            }
        }
        return false;
    }

    private void ejecutarMovimiento(int filaDestino, int columnaDestino) {
        Movimiento destino = null;
        for (Movimiento movimiento : destinos) {
            if (movimiento.getFilaDestino() == filaDestino
                    && movimiento.getColDestino() == columnaDestino) {
                destino = movimiento;
                break;
            }
        }

        if (destino == null) {
            return;
        }

        TipoPieza promocion = null;
        if (destino.esPromocion()) {
            promocion = preguntarPromocion();
            if (promocion == null) {
                return;
            }
        }

        int filaOrigen = destino.getFilaOrigen();
        int columnaOrigen = destino.getColOrigen();

        if (partida.mover(filaOrigen, columnaOrigen, filaDestino, columnaDestino, promocion)) {
            ultimaFilaOrigen = filaOrigen;
            ultimaColumnaOrigen = columnaOrigen;
            ultimaFilaDestino = filaDestino;
            ultimaColumnaDestino = columnaDestino;
        }

        limpiarSeleccion();
        actualizarTodo();
    }

    private TipoPieza preguntarPromocion() {
        ChoiceDialog<TipoPieza> dialogo = new ChoiceDialog<>(TipoPieza.REINA,
                TipoPieza.REINA, TipoPieza.TORRE, TipoPieza.ALFIL, TipoPieza.CABALLO);
        dialogo.setTitle("Promoci\u00f3n de pe\u00f3n");
        dialogo.setHeaderText("Elige la pieza para coronar");
        dialogo.setContentText("Pieza:");

        if (tableroGrid.getScene() != null) {
            Window ventana = tableroGrid.getScene().getWindow();
            if (ventana != null) {
                dialogo.initOwner(ventana);
            }
        }

        Optional<TipoPieza> resultado = dialogo.showAndWait();
        return resultado.orElse(null);
    }

    @FXML
    public void nuevaPartida() {
        partida.nueva();
        limpiarSeleccion();
        ultimaFilaOrigen = -1;
        ultimaColumnaOrigen = -1;
        ultimaFilaDestino = -1;
        ultimaColumnaDestino = -1;
        actualizarTodo();
    }

    @FXML
    public void deshacerPartida() {
        if (partida.deshacer()) {
            limpiarSeleccion();
            ultimaFilaOrigen = -1;
            ultimaColumnaOrigen = -1;
            ultimaFilaDestino = -1;
            ultimaColumnaDestino = -1;
        }
        actualizarTodo();
    }

    private void limpiarSeleccion() {
        filaSeleccionada = -1;
        columnaSeleccionada = -1;
        destinos = new ArrayList<>();
    }

    private void actualizarTodo() {
        Tablero tablero = partida.getTablero();
        for (int fila = 0; fila < Tablero.TAM; fila++) {
            for (int columna = 0; columna < Tablero.TAM; columna++) {
                CasillaVista casilla = casillas[fila][columna];
                casilla.mostrarPieza(tablero.get(fila, columna));
                casilla.marcarSeleccion(fila == filaSeleccionada && columna == columnaSeleccionada);
                casilla.marcarUltimoMovimiento(
                        (fila == ultimaFilaOrigen && columna == ultimaColumnaOrigen)
                                || (fila == ultimaFilaDestino && columna == ultimaColumnaDestino));

                boolean esDestino = false;
                boolean esCaptura = false;
                for (Movimiento movimiento : destinos) {
                    if (movimiento.getFilaDestino() == fila && movimiento.getColDestino() == columna) {
                        esDestino = true;
                        esCaptura = movimiento.esCaptura();
                        break;
                    }
                }

                casilla.marcarMovimiento(esDestino && !esCaptura);
                casilla.marcarCaptura(esDestino && esCaptura);
            }
        }

        Bando turno = partida.getTurno();
        etiquetaTurno.setText("Turno de las " + turno.nombre());
        indicadorTurno.setFill(turno == Bando.BLANCO ? Color.web("#F5F5F5") : Color.web("#111214"));

        EstadoPartida estado = partida.getEstado();
        switch (estado) {
            case JAQUE:
                etiquetaEstado.setText("\u00a1Jaque al rey " + turno.nombre() + "!");
                etiquetaEstado.setStyle("-fx-background-color: #4A3412; -fx-text-fill: #FFC65C; -fx-padding: 9 12; -fx-background-radius: 8; -fx-font-size: 13px; -fx-font-weight: bold;");
                break;
            case JAQUE_MATE:
                etiquetaEstado.setText("Jaque mate \u00b7 Ganan las " + turno.contrario().nombre());
                etiquetaEstado.setStyle("-fx-background-color: #4A1B1B; -fx-text-fill: #FF9292; -fx-padding: 9 12; -fx-background-radius: 8; -fx-font-size: 13px; -fx-font-weight: bold;");
                break;
            case TABLAS:
                etiquetaEstado.setText("Tablas \u00b7 Sin movimientos legales o material insuficiente");
                etiquetaEstado.setStyle("-fx-background-color: #1E3A33; -fx-text-fill: #7FE0C3; -fx-padding: 9 12; -fx-background-radius: 8; -fx-font-size: 13px; -fx-font-weight: bold;");
                break;
            default:
                etiquetaEstado.setText("Partida en curso");
                etiquetaEstado.setStyle("-fx-background-color: #2B2F35; -fx-text-fill: #C5CBD3; -fx-padding: 9 12; -fx-background-radius: 8; -fx-font-size: 13px; -fx-font-weight: bold;");
                break;
        }

        capturadasBlancas.setText(textoCapturadas(partida, Bando.BLANCO));
        capturadasNegras.setText(textoCapturadas(partida, Bando.NEGRO));

        listaMovimientos.getChildren().clear();
        List<String> historial = partida.getHistorial();
        for (int i = 0; i < historial.size(); i++) {
            Label movimiento = new Label(historial.get(i));
            movimiento.setFont(Font.font("Segoe UI", 13));
            movimiento.setTextFill(Color.web(i % 2 == 0 ? "#F0F0F0" : "#B8BEC6"));
            VBox.setMargin(movimiento, new Insets(0, 0, i % 2 == 1 ? 4 : 0, i % 2 == 1 ? 18 : 0));
            listaMovimientos.getChildren().add(movimiento);
        }
        if (!historial.isEmpty()) {
            Platform.runLater(() -> scrollMovimientos.setVvalue(1.0));
        }

        botonDeshacer.setDisable(!partida.puedeDeshacer());
    }

    private String textoCapturadas(Partida partida, Bando captor) {
        StringBuilder texto = new StringBuilder();
        for (Pieza pieza : partida.getCapturadas()) {
            if (pieza.getBando() != captor) {
                texto.append(pieza.getSimbolo()).append(' ');
            }
        }
        return texto.length() == 0 ? "\u2014" : texto.toString().trim();
    }
}
