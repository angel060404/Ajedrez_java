package interfaz.view;

import java.util.ArrayList;
import java.util.function.BiConsumer;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import juego.Partida;
import modelo.enums.Color;
import modelo.pieza.Pieza;
import modelo.tablero.Casilla;

/**
 * Componente visual del tablero de ajedrez. Extiende GridPane para organizar
 * las casillas en cuadrícula. Dibuja el tablero inicial, los números de fila y
 * las letras de columna, y expone métodos públicos para actualizar casillas,
 * resaltar selecciones y mostrar movimientos posibles.
 *
 * Cada clic en una casilla se delega al ControladorMovimientos a través del
 * BiConsumer inyectado.
 */
public class TableroComponente extends GridPane {

	private final int TAMANIO_CASILLA = 70;
	private final int ESPACIO_COORDENADAS = 30;

	private final javafx.scene.paint.Color COLOR_CLARO = javafx.scene.paint.Color.web("#F0D9B5");
	private final javafx.scene.paint.Color COLOR_OSCURO = javafx.scene.paint.Color.web("#B58863");
	private final javafx.scene.paint.Color COLOR_SELECCION = javafx.scene.paint.Color.rgb(214, 214, 62);

	private StackPane[][] casillasVisuales;
	private Partida partida;

	/**
	 * Callback invocado con (fila, columna) cuando el usuario hace clic en una
	 * casilla.
	 */
	private BiConsumer<Integer, Integer> clickEnCasilla;

	public TableroComponente(Partida partida, BiConsumer<Integer, Integer> clickEnCasilla) {
		this.partida = partida;
		this.clickEnCasilla = clickEnCasilla;

		int tamanio = partida.getTablero().getTamanio();
		this.casillasVisuales = new StackPane[tamanio][tamanio];

		this.dibujarCasillas();
		this.dibujarNumerosFilas();
		this.dibujarLetrasColumna();
	}

	private void dibujarCasillas() {
		int tamanio = partida.getTablero().getTamanio();

		for (int fila = 0; fila < tamanio; fila++) {
			for (int columna = 0; columna < tamanio; columna++) {
				crearYAgregarCasillaVisual(fila, columna);
			}
		}
	}

	/**
	 * Crea el StackPane de una casilla, lo añade a la cuadrícula visual y configura
	 * su evento de clic. La columna se desplaza +1 para dejar espacio a los números
	 * de fila en la columna 0.
	 */
	private void crearYAgregarCasillaVisual(int fila, int columna) {
		StackPane casilla = new StackPane();
		this.casillasVisuales[fila][columna] = casilla;

		Rectangle fondo = crearFondoCasilla(fila, columna);
		casilla.getChildren().add(fondo);

		actualizarCasillaVisual(fila, columna);

		this.add(casilla, columna + 1, fila);

		configurarEventoClick(casilla, fila, columna);
	}

	private Rectangle crearFondoCasilla(int fila, int columna) {
		javafx.scene.paint.Color colorBase = obtenerColorBase(fila, columna);
		return new Rectangle(TAMANIO_CASILLA, TAMANIO_CASILLA, colorBase);
	}

	private javafx.scene.paint.Color obtenerColorBase(int fila, int columna) {
		return ((fila + columna) % 2 == 0) ? COLOR_CLARO : COLOR_OSCURO;
	}

	/**
	 * Elimina la etiqueta de pieza anterior de la casilla visual y la redibuja
	 * consultando el estado actual del modelo lógico del tablero.
	 */
	public void actualizarCasillaVisual(int fila, int columna) {
		StackPane casillaVisual = casillasVisuales[fila][columna];

		casillaVisual.getChildren().removeIf(hijo -> hijo.getClass() == Label.class);

		Casilla casillaLogica = partida.getTablero().getCasilla(fila, columna);
		if (casillaLogica.estaOcupada()) {
			Label labelPieza = crearLabelPieza(casillaLogica.getPieza());
			casillaVisual.getChildren().add(labelPieza);
		}
	}

	private Label crearLabelPieza(Pieza pieza) {
		Label labelPieza = new Label("" + pieza.getSimbolo());
		String claseCss = (pieza.getColor() == Color.BLANCAS) ? "piezaSimboloBlancas" : "piezaSimboloNegras";
		labelPieza.getStyleClass().add(claseCss);
		return labelPieza;
	}

	private void dibujarNumerosFilas() {
		int tamanio = partida.getTablero().getTamanio();
		for (int fila = 0; fila < tamanio; fila++) {
			Label labelNumero = new Label(String.valueOf(tamanio - fila));
			labelNumero.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill:#f0d9b5;");
			labelNumero.setAlignment(Pos.CENTER);
			labelNumero.setPrefSize(ESPACIO_COORDENADAS, TAMANIO_CASILLA);
			this.add(labelNumero, 0, fila);
		}
	}

	private void dibujarLetrasColumna() {
		char[] letras = { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H' };
		int tamanio = partida.getTablero().getTamanio();

		for (int columna = 0; columna < tamanio; columna++) {
			Label labelLetra = new Label(String.valueOf(letras[columna]));
			labelLetra.getStyleClass().add("labelLetras");
			labelLetra.setAlignment(Pos.CENTER);
			labelLetra.setPrefSize(TAMANIO_CASILLA, ESPACIO_COORDENADAS);
			this.add(labelLetra, columna + 1, tamanio);
		}
	}

	/*
	 * Registra el evento de clic del ratón sobre una casilla, delegando en el
	 * callback.
	 */
	private void configurarEventoClick(StackPane casilla, int fila, int columna) {
		casilla.setOnMouseClicked(e -> {
			if (clickEnCasilla != null) {
				clickEnCasilla.accept(fila, columna);
			}
		});
	}

	/*
	 * Cambia el color de fondo de la casilla seleccionada al color de selección
	 * (amarillo).
	 */
	public void resaltarCasilla(int fila, int columna) {
		StackPane casillaVisual = casillasVisuales[fila][columna];
		Rectangle fondo = (Rectangle) casillaVisual.getChildren().get(0);
		fondo.setFill(COLOR_SELECCION);
	}

	/* Dibuja un círculo semitransparente sobre cada casilla de destino posible. */
	public void mostrarMovimientosPosibles(ArrayList<Casilla> movimientos) {
		if (movimientos != null) {
			for (Casilla mov : movimientos) {
				StackPane casillaVisual = casillasVisuales[mov.getFila()][mov.getColumna()];
				Circle circulo = new Circle(15, javafx.scene.paint.Color.rgb(0, 0, 0, 0.4));
				casillaVisual.getChildren().add(circulo);
			}
		}
	}

	/* Restaura el estado del tablero entero */
	public void limpiarEfectosVisuales() {
		int tamanio = partida.getTablero().getTamanio();
		for (int fila = 0; fila < tamanio; fila++) {
			for (int columna = 0; columna < tamanio; columna++) {
				restaurarEstadoCasilla(fila, columna);
			}
		}
	}

	/*
	 * Elimina los círculos de movimiento posible y restaura el color base de la
	 * casilla.
	 */
	private void restaurarEstadoCasilla(int fila, int columna) {
		StackPane casillaVisual = casillasVisuales[fila][columna];
		casillaVisual.getChildren().removeIf(hijo -> hijo.getClass() == Circle.class);

		Rectangle fondo = (Rectangle) casillaVisual.getChildren().get(0);
		fondo.setFill(obtenerColorBase(fila, columna));
	}
}