package interfaz.view;

import interfaz.controlador.ControladorMovimientos;
import interfaz.menu.MenuInicio;
import interfaz.menu.MenuPausa;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import juego.Partida;
import modelo.jugador.Jugador;

/**
 * Vista principal de la partida. Extiende BorderPane para organizar el tablero
 * y el panel lateral en la misma fila horizontal.
 *
 * Es el único punto que conoce cómo navegar al reiniciar o al volver al menú,
 * e inyecta esas acciones como Runnables en el controlador y en el panel lateral.
 * También configura el evento ESCAPE para el menú de pausa cuando se reinicia la partida.
 */
public class PartidaView extends BorderPane {

	private TableroComponente tableroComponente;
	private ComponentePanelLateral componentePanelLateral;
	private ControladorMovimientos controlador;

	public PartidaView(Partida partida, Stage escenario) {
		this.inicializarComponentes(partida, escenario);
		this.configurarDiseno();
		this.iniciarPartida();
	}

	/**
	 * Crea los Runnables de navegación e instancia el panel lateral, el tablero y el controlador,
	 * pasándoles los mismos Runnables para que todos actúen de forma coordinada.
	 */	
	private void inicializarComponentes(Partida partida, Stage escenario) {
		Runnable reiniciar = () -> reiniciarPartida(partida, escenario);
		Runnable volverAlMenu = () -> volverAlMenuInicio(partida, escenario);

		this.componentePanelLateral = new ComponentePanelLateral(partida, escenario, reiniciar, volverAlMenu);

		// El tablero delega cada clic al controlador una vez que esté inicializado
		this.tableroComponente = new TableroComponente(partida, (fila, columna) -> {
			if (controlador != null) {
				controlador.procesarClick(fila, columna);
			}
		});

		this.controlador = new ControladorMovimientos(partida, tableroComponente, componentePanelLateral, escenario,
				reiniciar, volverAlMenu);
	}

	private void configurarDiseno() {
		HBox contenedorCentral = new HBox(0);
		contenedorCentral.setAlignment(Pos.TOP_CENTER);
		contenedorCentral.setPadding(new Insets(20, 0, 0, 0));

		contenedorCentral.getChildren().addAll(tableroComponente, componentePanelLateral);

		this.setCenter(contenedorCentral);
	}

	/**
	 * Arranca el temporizador del jugador que tiene el turno inicial.
	 * Se llama una vez tras construir la vista.
	 */
	private void iniciarPartida() {
		if (this.componentePanelLateral != null) {
			this.componentePanelLateral.arrancarTemporizadorInicial();
		}
	}

	public void pararTemporizadores() {
		if (this.componentePanelLateral != null) {
			this.componentePanelLateral.pararTemporizadores();
		}
	}

	/**
	 * Reinicia la partida con los mismos jugadores, restableciendo sus tiempos a 10 minutos.
	 * Crea una nueva PartidaView y configura el evento ESCAPE para la pausa.
	 */
	private void reiniciarPartida(Partida partida, Stage escenario) {
		Jugador jugadorUno = partida.getJugadores().get(0);
		Jugador jugadorDos = partida.getJugadores().get(1);
		jugadorUno.setTiempoRestanteSegundos(600);
		jugadorDos.setTiempoRestanteSegundos(600);

		Partida nuevaPartida = new Partida(jugadorUno, jugadorDos);
		PartidaView nuevaVista = new PartidaView(nuevaPartida, escenario);
		Scene escenaJuego = new Scene(nuevaVista, 900, 650);

		try {
			escenaJuego.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
		} catch (Exception e) {
			e.printStackTrace();
		}

		configurarEscape(escenaJuego, jugadorUno, nuevaPartida, nuevaVista, escenario);
		escenario.setScene(escenaJuego);
	}

	/**
	 * Navega al menú de inicio con el primer jugador de la partida.
	 */
	private void volverAlMenuInicio(Partida partida, Stage escenario) {
		MenuInicio menuInicio = new MenuInicio(escenario, partida.getJugadores().get(0));
		menuInicio.mostrar();
	}

	private void configurarEscape(Scene escena, Jugador jugador, Partida partida, PartidaView vista, Stage escenario) {
		escena.setOnKeyPressed(evento -> {
			if (evento.getCode() == KeyCode.ESCAPE) {
				MenuPausa menu = new MenuPausa(escenario, escena, jugador, partida);
				menu.setAlSalir(vista::pararTemporizadores);
				menu.mostrar();
			}
		});
	}
}