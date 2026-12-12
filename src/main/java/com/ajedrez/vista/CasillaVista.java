package com.ajedrez.vista;

import com.ajedrez.modelo.Bando;
import com.ajedrez.modelo.Pieza;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CasillaVista extends StackPane {
    private static final double TAMANO = 70;
    private static final Color COLOR_CLARA = Color.web("#EED8B6");
    private static final Color COLOR_OSCURA = Color.web("#B58863");
    private static final Color COORDENADA_CLARA = Color.web("#46321E", 0.55);
    private static final Color COORDENADA_OSCURA = Color.web("#FAEBD7", 0.62);

    private final Label etiquetaPieza = new Label();
    private final Region marcaSeleccion = new Region();
    private final Region marcaUltimo = new Region();
    private final Circle puntoMovimiento = new Circle(7.5);
    private final Circle anilloCaptura = new Circle(26);

    public CasillaVista(int fila, int columna) {
        boolean clara = (fila + columna) % 2 == 0;
        setBackground(new Background(new BackgroundFill(clara ? COLOR_CLARA : COLOR_OSCURA,
                CornerRadii.EMPTY, Insets.EMPTY)));
        setPrefSize(TAMANO, TAMANO);
        setMinSize(TAMANO, TAMANO);
        setMaxSize(TAMANO, TAMANO);
        setAlignment(Pos.CENTER);
        setPadding(Insets.EMPTY);

        marcaUltimo.setBackground(new Background(new BackgroundFill(
                Color.rgb(255, 205, 40, 0.24), CornerRadii.EMPTY, Insets.EMPTY)));
        marcaUltimo.setMouseTransparent(true);
        marcaUltimo.setVisible(false);
        marcaUltimo.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        marcaSeleccion.setBackground(new Background(new BackgroundFill(
                Color.rgb(255, 205, 40, 0.45), CornerRadii.EMPTY, Insets.EMPTY)));
        marcaSeleccion.setMouseTransparent(true);
        marcaSeleccion.setVisible(false);
        marcaSeleccion.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        puntoMovimiento.setFill(Color.rgb(35, 35, 35, 0.30));
        puntoMovimiento.setMouseTransparent(true);
        puntoMovimiento.setVisible(false);

        anilloCaptura.setFill(Color.TRANSPARENT);
        anilloCaptura.setStroke(Color.rgb(190, 40, 40, 0.85));
        anilloCaptura.setStrokeWidth(5);
        anilloCaptura.setMouseTransparent(true);
        anilloCaptura.setVisible(false);

        etiquetaPieza.setFont(Font.font("Segoe UI Symbol", 54));
        etiquetaPieza.setMouseTransparent(true);

        getChildren().addAll(marcaUltimo, marcaSeleccion, puntoMovimiento, anilloCaptura, etiquetaPieza);

        if (columna == 0) {
            Label coordenada = new Label(String.valueOf(8 - fila));
            coordenada.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
            coordenada.setTextFill(clara ? COORDENADA_CLARA : COORDENADA_OSCURA);
            coordenada.setMouseTransparent(true);
            StackPane.setAlignment(coordenada, Pos.TOP_LEFT);
            StackPane.setMargin(coordenada, new Insets(2, 0, 0, 4));
            getChildren().add(coordenada);
        }

        if (fila == 7) {
            Label coordenada = new Label(String.valueOf((char) ('a' + columna)));
            coordenada.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
            coordenada.setTextFill(clara ? COORDENADA_CLARA : COORDENADA_OSCURA);
            coordenada.setMouseTransparent(true);
            StackPane.setAlignment(coordenada, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(coordenada, new Insets(0, 4, 2, 0));
            getChildren().add(coordenada);
        }
    }

    public void mostrarPieza(Pieza pieza) {
        if (pieza == null) {
            etiquetaPieza.setText("");
            etiquetaPieza.setEffect(null);
            return;
        }

        etiquetaPieza.setText(pieza.getSimbolo());

        if (pieza.getBando() == Bando.BLANCO) {
            etiquetaPieza.setTextFill(Color.web("#FAFAFA"));
            etiquetaPieza.setEffect(new DropShadow(3, 0, 1, Color.rgb(0, 0, 0, 0.85)));
        } else {
            etiquetaPieza.setTextFill(Color.web("#141414"));
            etiquetaPieza.setEffect(new DropShadow(2, 0, 0, Color.rgb(255, 255, 255, 0.22)));
        }
    }

    public void marcarSeleccion(boolean activa) {
        marcaSeleccion.setVisible(activa);
    }

    public void marcarUltimoMovimiento(boolean activo) {
        marcaUltimo.setVisible(activo);
    }

    public void marcarMovimiento(boolean activo) {
        puntoMovimiento.setVisible(activo);
    }

    public void marcarCaptura(boolean activa) {
        anilloCaptura.setVisible(activa);
    }
}
