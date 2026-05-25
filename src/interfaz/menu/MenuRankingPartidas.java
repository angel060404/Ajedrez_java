package interfaz.menu;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import juego.PartidaRapida;
import modelo.jugador.Jugador;
import servicios.ServiciosPartidaRapida;

/**
 * Menú que muestra el ranking de las 10 partidas ganadas en menos tiempo.
 * Cada fila se representa con un componente FilaRankingPartida que muestra
 * el nombre del ganador y el tiempo que tardó en ganar, con estilos diferenciados
 * para el top 3 (oro, plata, bronce). Los resultados se ordenan de menor a mayor tiempo.
 */
public class MenuRankingPartidas extends Menu {
	
	/** Jugador activo, usado para volver al menú de inicio con su sesión. */
	private Jugador jugadorActual;

	public MenuRankingPartidas(Stage escenario, Jugador jugadorActual) {
		super(escenario);
		this.jugadorActual = jugadorActual;
	}

	@Override
	public Scene getEscena() {
		VBox layoutPrincipal = new VBox(25);
		layoutPrincipal.setAlignment(Pos.CENTER);
		layoutPrincipal.setPadding(new Insets(40));
		layoutPrincipal.getStyleClass().add("fondo-ranking");

		Label titulo = new Label("⚡ TOP 10 PARTIDAS RÁPIDAS ⚡");
		titulo.getStyleClass().add("titulo-ranking");

		VBox contenedorLista = new VBox(12);
		contenedorLista.setAlignment(Pos.CENTER);
		contenedorLista.setMaxWidth(600);
		
		// Cargamos las partidas desde la BD y añadimos una fila por cada una
		ServiciosPartidaRapida serviciosPartida = new ServiciosPartidaRapida();
		List<PartidaRapida> mejoresPartidas = serviciosPartida.obtenerTopDiezPartidasRapidas();

		int posicionActual = 1;
		for (PartidaRapida partida : mejoresPartidas) {
			contenedorLista.getChildren().add(new FilaRankingPartida(partida, posicionActual));
			posicionActual++;
		}

		Button botonVolver = new Button("Volver al Menú");
		botonVolver.getStyleClass().add("boton-menu");
		botonVolver.setOnAction(evento -> {
			MenuInicio menuInicio = new MenuInicio(escenario, jugadorActual);
			menuInicio.mostrar();
		});

		layoutPrincipal.getChildren().addAll(titulo, contenedorLista, botonVolver);

		Scene escena = new Scene(layoutPrincipal, 800, 650);
		try {
			escena.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
		} catch (Exception excepcion) {
			excepcion.printStackTrace();
		}

		return escena;
	}
}