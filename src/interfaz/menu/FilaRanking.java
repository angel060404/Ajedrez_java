package interfaz.menu;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import modelo.jugador.Jugador;

/**
 * Clase que representa la representación visual de un jugador en el ranking.
 */
public class FilaRanking extends HBox {

	public FilaRanking(Jugador jugador, int posicion) {
		this.setAlignment(Pos.CENTER_LEFT);
		this.setPadding(new Insets(10, 20, 10, 20));
		this.setSpacing(15);

		configurarEstiloYMedalla(posicion);
		inicializarComponentes(jugador, posicion);
	}

	private void configurarEstiloYMedalla(int posicion) {
		if (posicion == 1) {
			this.getStyleClass().add("tarjeta-oro");
		} else if (posicion == 2) {
			this.getStyleClass().add("tarjeta-plata");
		} else if (posicion == 3) {
			this.getStyleClass().add("tarjeta-bronce");
		} else {
			this.getStyleClass().add("tarjeta-ranking");
		}
	}

	private void inicializarComponentes(Jugador jugador, int posicion) {
		String claseColorTexto = obtenerClaseColor(posicion);
		String textoMedalla = obtenerTextoMedalla(posicion);

		// Posición/Medalla
		Label etiquetaPosicion = new Label(textoMedalla);
		etiquetaPosicion.getStyleClass().addAll("etiqueta-posicion", claseColorTexto);
		etiquetaPosicion.setPrefWidth(60);

		// Información del Jugador (Nombre y Rango)
		VBox infoJugador = new VBox(2);
		Label etiquetaNombre = new Label(jugador.getNombre());
		etiquetaNombre.getStyleClass().addAll("etiqueta-nombre", claseColorTexto);

		Label etiquetaRanking = new Label(jugador.getRanking().toString());
		etiquetaRanking.getStyleClass().add("etiqueta-ranking-nivel");
		infoJugador.getChildren().addAll(etiquetaNombre, etiquetaRanking);

		// Espaciador flexible (empuja los puntos a la derecha)
		Region espacioBus = new Region();
		HBox.setHgrow(espacioBus, Priority.ALWAYS);

		// Estadísticas (Puntos y Partidas)
		VBox bloqueEstadisticas = new VBox(2);
		bloqueEstadisticas.setAlignment(Pos.CENTER_RIGHT);

		Label etiquetaPuntos = new Label(jugador.getPuntos() + " pts");
		etiquetaPuntos.getStyleClass().addAll("etiqueta-puntos", claseColorTexto);

		Label etiquetaDetalle = new Label(
				String.format("G: %d / J: %d", jugador.getPartidasGanadas(), jugador.getPartidasJugadas()));
		etiquetaDetalle.getStyleClass().add("etiqueta-estadisticas");

		bloqueEstadisticas.getChildren().addAll(etiquetaPuntos, etiquetaDetalle);

		// Añadimos todo al HBox (this)
		this.getChildren().addAll(etiquetaPosicion, infoJugador, espacioBus, bloqueEstadisticas);
	}

	private String obtenerClaseColor(int posicion) {
		if (posicion == 1)
			return "texto-oro";
		if (posicion == 2)
			return "texto-plata";
		if (posicion == 3)
			return "texto-bronce";
		return "texto-blanco";
	}

	private String obtenerTextoMedalla(int posicion) {
		if (posicion == 1)
			return "🥇 1º";
		if (posicion == 2)
			return "🥈 2º";
		if (posicion == 3)
			return "🥉 3º";
		return posicion + "º";
	}
}