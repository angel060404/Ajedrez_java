package interfaz.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import juego.Movimiento;
import modelo.jugador.Jugador;

/**
 * Componente visual que muestra la información de un jugador en el panel lateral:
 * su nombre, el reloj de cuenta atrás y el último movimiento que ha realizado.
 * Es actualizado externamente por ComponentePanelLateral mediante sus métodos públicos.
 */
public class PanelInformacionJugador extends VBox {

	private Label etiquetaJugador;
	private Label etiquetaReloj;
	private Label etiquetaUltimoMovimiento;

	public PanelInformacionJugador(String prefijoColor, Jugador jugador) {
		super(0);
		this.setAlignment(Pos.CENTER);

		inicializarComponentes(prefijoColor, jugador);
		this.getChildren().addAll(etiquetaJugador, etiquetaReloj, etiquetaUltimoMovimiento);
	}

	private void inicializarComponentes(String prefijoColor, Jugador jugador) {
		String nombreJugador = (jugador != null) ? jugador.getNombre() : "";

		// 1. Etiqueta del Jugador
		this.etiquetaJugador = new Label(prefijoColor + nombreJugador);
		this.etiquetaJugador.getStyleClass().add("jugadorLabel");
		this.etiquetaJugador.setPrefSize(250, 70);
		this.etiquetaJugador.setAlignment(Pos.CENTER);

		// 2. Etiqueta del Reloj
		this.etiquetaReloj = new Label("10:00");
		this.etiquetaReloj.getStyleClass().add("temporizadorLabel");
		this.etiquetaReloj.setPrefSize(150, 50);
		this.etiquetaReloj.setAlignment(Pos.CENTER);
		VBox.setMargin(this.etiquetaReloj, new Insets(0, 0, 0, 70)); // Margen para centrar visualmente

		// 3. Etiqueta del Último Movimiento
		this.etiquetaUltimoMovimiento = new Label("Último movimiento: -");
		this.etiquetaUltimoMovimiento.getStyleClass().add("jugadorLabel");
		this.etiquetaUltimoMovimiento.setPrefSize(250, 70);
		this.etiquetaUltimoMovimiento.setAlignment(Pos.CENTER);
	}
	
	/* Actualiza el texto del reloj con el tiempo formateado proporcionado por el Temporizador.	 */
	public void actualizarTiempoEnPantalla(String tiempoFormateado) {
		this.etiquetaReloj.setText(tiempoFormateado);
	}

	/* Actualiza el texto del último movimiento. Si el movimiento es null (inicio de partida), no hace nada. */
	public void actualizarUltimoMovimientoEnPantalla(Movimiento ultimoMovimiento) {
		if (ultimoMovimiento != null) {
			this.etiquetaUltimoMovimiento.setText("Último: " + ultimoMovimiento.getDescripcion());
		}
	}
}