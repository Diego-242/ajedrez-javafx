# Ajedrez JavaFX

Juego de ajedrez local para dos personas. El modelo de Java calcula las jugadas legales y el estado de la partida. JavaFX y FXML presentan el tablero y el historial.

## Funcionalidades

- Tablero 8x8 interactivo con piezas Unicode.
- Movimientos legales para todas las piezas.
- Detección de jaque, jaque mate y tablas (ahogado o material insuficiente).
- Enroque corto y largo.
- Captura al paso.
- Promoción de peón con elección de pieza.
- Historial en notación algebraica en español. Cuando dos piezas del mismo tipo pueden llegar a una casilla, el historial identifica el origen de la pieza que se movió.
- Piezas capturadas por cada bando.
- Resaltado de selección, movimientos legales y última jugada.
- Botones para nueva partida y deshacer.

## Estructura

```
src/main/java/com/ajedrez/
├── Main.java
├── modelo/
│   ├── Bando.java
│   ├── TipoPieza.java
│   ├── Pieza.java
│   ├── Movimiento.java
│   ├── TipoMovimiento.java
│   ├── Tablero.java
│   ├── Reglas.java
│   ├── EstadoPartida.java
│   └── Partida.java
├── vista/
│   └── CasillaVista.java
└── controlador/
    └── ControladorJuego.java

src/main/resources/com/ajedrez/vista/
└── main.fxml
```

## Requisitos

- JDK 17 o superior (recomendado JDK 21).
- Maven no es obligatorio: el proyecto incluye el Maven Wrapper, que lo descarga automáticamente la primera vez (requiere internet).

## Ejecutar

En Windows:

```bat
run.bat
```

`run.bat` busca automáticamente un JDK en `%USERPROFILE%\.jdks` o en ubicaciones comunes si `JAVA_HOME` no está definido.

O directamente con el wrapper:

```bat
mvnw.cmd javafx:run
```

En Linux o macOS:

```bash
./mvnw javafx:run
```

## Compilar

```powershell
.\mvnw.cmd clean verify
```

En Linux o macOS, usa `./mvnw clean verify`.

## Probar una partida

Selecciona una pieza de tu turno y elige una de las casillas resaltadas. Después de una jugada, comprueba que cambie el turno y que el historial muestre el movimiento. **Deshacer** restaura el tablero y el turno anterior.

La entrada principal es `javafx:run`. El JAR de `target/` se genera con las clases del proyecto y requiere las dependencias de JavaFX para ejecutarse.

## Abrir en un IDE

Importar la carpeta como proyecto Maven y ejecutar la clase `com.ajedrez.Main`.
