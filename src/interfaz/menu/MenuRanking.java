package interfaz.menu;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.jugador.Jugador;
import servicios.ServiciosRanking;

/**
 * Menú que muestra el top 10 de jugadores ordenados por puntos.
 * Cada jugador se representa mediante un componente FilaRanking con estilos diferenciados
 * para las tres primeras posiciones (oro, plata y bronce).
 */
public class MenuRanking extends Menu {
	private Jugador jugadorActual;

	public MenuRanking(Stage escenario, Jugador jugadorActual) {
		super(escenario);
		this.jugadorActual = jugadorActual;
	}

	@Override
	public Scene getEscena() {
		VBox layoutPrincipal = new VBox(25);
		layoutPrincipal.setAlignment(Pos.CENTER);
		layoutPrincipal.setPadding(new Insets(40));
		layoutPrincipal.getStyleClass().add("fondo-ranking");

		Label titulo = new Label("🏆 TOP 10 JUGADORES 🏆");
		titulo.getStyleClass().add("titulo-ranking");

		// Contenedor de la lista (con Scroll por si hay muchos)
		VBox listaVBox = new VBox(12);
		listaVBox.setAlignment(Pos.CENTER);
		listaVBox.setMaxWidth(600);

		cargarDatosRanking(listaVBox);

		Button botonVolver = new Button("Volver al Menú");
		botonVolver.getStyleClass().add("boton-menu");
		botonVolver.setOnAction(e -> new MenuInicio(escenario, jugadorActual).mostrar());

		layoutPrincipal.getChildren().addAll(titulo, listaVBox, botonVolver);

		return crearEscenaConEstilo(layoutPrincipal);
	}

	/**
	 * Consulta el ranking desde la base de datos y añade un componente FilaRanking
	 * por cada jugador al contenedor proporcionado.
	 */
	private void cargarDatosRanking(VBox contenedor) {
		ServiciosRanking servicio = new ServiciosRanking();
		List<Jugador> mejores = servicio.obtenerTopDiezJugadores();

		int posicion = 1;
		for (Jugador jugador : mejores) {
			contenedor.getChildren().add(new FilaRanking(jugador, posicion));
			posicion++;
		}
	}

	private Scene crearEscenaConEstilo(VBox layout) {
		Scene escena = new Scene(layout, 800, 650);
		try {
			escena.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return escena;
	}
}