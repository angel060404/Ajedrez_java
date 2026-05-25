package interfaz.menu;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import juego.PartidaRapida;

public class FilaRankingPartida extends HBox {

	/**
	 * Componente visual que representa una fila del ranking de partidas más rápidas.
	 * Extiende HBox para mostrar en una línea: posición/medalla, nombre del ganador y tiempo empleado.
	 * Las tres primeras posiciones reciben estilos CSS especiales (oro, plata, bronce),
	 * igual que FilaRanking pero mostrando tiempo en lugar de puntos.
	 */
	public FilaRankingPartida(PartidaRapida partida, int posicion) {
		this.setAlignment(Pos.CENTER_LEFT);
		this.setPadding(new Insets(10, 20, 10, 20));
		this.setSpacing(15);

		configurarEstiloYMedalla(posicion);

		Label etiquetaPosicion = new Label(obtenerTextoMedalla(posicion));
		etiquetaPosicion.getStyleClass().addAll("etiqueta-posicion", obtenerClaseColor(posicion));
		etiquetaPosicion.setPrefWidth(60);

		Label etiquetaNombre = new Label(partida.getNombreGanador());
		etiquetaNombre.getStyleClass().addAll("etiqueta-nombre", obtenerClaseColor(posicion));

		Region espacioFlexible = new Region();
		HBox.setHgrow(espacioFlexible, Priority.ALWAYS);

		Label etiquetaTiempo = new Label(partida.getTiempoFormateado());
		etiquetaTiempo.getStyleClass().addAll("etiqueta-puntos", obtenerClaseColor(posicion));

		this.getChildren().addAll(etiquetaPosicion, etiquetaNombre, espacioFlexible, etiquetaTiempo);
	}

	private void configurarEstiloYMedalla(int posicion) {
		if (posicion == 1)
			this.getStyleClass().add("tarjeta-oro");
		else if (posicion == 2)
			this.getStyleClass().add("tarjeta-plata");
		else if (posicion == 3)
			this.getStyleClass().add("tarjeta-bronce");
		else
			this.getStyleClass().add("tarjeta-ranking");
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