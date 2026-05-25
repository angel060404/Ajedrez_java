package interfaz.menu;

import java.util.Optional;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.jugador.Jugador;
import servicios.ServiciosJugador;

/**
 * Menú principal de la aplicación, mostrado tras el registro del jugador.
 * Presenta las opciones: nueva partida, cargar partida guardada, ver el ranking
 * y salir. También muestra una barra superior con el nombre del jugador y la
 * opción de borrar su perfil.
 */
public class MenuInicio extends Menu {
	private Jugador jugadorActual;

	public MenuInicio(Stage escenario, Jugador jugadorActual) {
		super(escenario);
		this.jugadorActual = jugadorActual;
	}

	@Override
	public Scene getEscena() {
		VBox disenoPrincipal = crearContenedorPrincipal();

		HBox barraSuperior = crearBarraSuperior();

		VBox contenedorCentral = new VBox(25);
		contenedorCentral.setAlignment(Pos.CENTER);

		Label titulo = crearLabelTitulo();
		Button botonNuevaPartida = crearBoton("Nueva Partida", this::iniciarNuevaPartida);
		Button botonCargar = crearBoton("Cargar Partida", this::cargarPartida);
		Button botonTopJugadores = crearBoton("Ver Top 10 Jugadores", this::mostrarMenuRanking);
		// AÑADIDO: Botón para el nuevo menú de partidas rápidas
		Button botonTopPartidas = crearBoton("Ver Partidas Rápidas", this::mostrarMenuRankingPartidas);
		Button botonSalir = crearBoton("Salir", this::cerrar);

		contenedorCentral.getChildren().addAll(titulo, botonNuevaPartida, botonCargar, botonTopJugadores,
				botonTopPartidas, botonSalir);
		disenoPrincipal.getChildren().addAll(barraSuperior, contenedorCentral);

		return crearEscenaConEstilo(disenoPrincipal);
	}

	private HBox crearBarraSuperior() {
		HBox barraSuperior = new HBox(15);
		barraSuperior.setAlignment(Pos.TOP_RIGHT);

		barraSuperior.setPadding(new Insets(15, 20, 80, 0));

		Label etiquetaUsuario = new Label("👤 " + jugadorActual.getNombre());
		etiquetaUsuario.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

		Button botonBorrarPerfil = new Button("Borrar mi Perfil");
		botonBorrarPerfil.setStyle(
				"-fx-background-color: #ff4c4c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
		botonBorrarPerfil.setOnAction(evento -> confirmarBorradoDePerfil());

		barraSuperior.getChildren().addAll(etiquetaUsuario, botonBorrarPerfil);
		return barraSuperior;
	}

	private VBox crearContenedorPrincipal() {
		VBox layout = new VBox();

		layout.setAlignment(Pos.TOP_CENTER);
		layout.setStyle("-fx-background-color: #2b2b2b;");
		return layout;
	}

	private Label crearLabelTitulo() {
		Label titulo = new Label("AJEDREZ");
		titulo.getStyleClass().add("titulo");
		return titulo;
	}

	private Button crearBoton(String texto, Runnable accion) {
		Button boton = new Button(texto);
		boton.getStyleClass().add("boton-menu");
		boton.setOnAction(e -> accion.run());
		return boton;
	}

	private Scene crearEscenaConEstilo(VBox layout) {
		Scene escena = new Scene(layout, 800, 600);
		try {
			escena.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return escena;
	}

	private void confirmarBorradoDePerfil() {
		Alert alertaConfirmacion = new Alert(Alert.AlertType.CONFIRMATION);
		alertaConfirmacion.setTitle("Borrar Perfil");
		alertaConfirmacion.setHeaderText("¿Estás seguro de que quieres borrar a " + jugadorActual.getNombre() + "?");
		alertaConfirmacion.setContentText("Esta acción es irreversible. Perderás tus puntos y estadísticas.");

		Optional<ButtonType> resultado = alertaConfirmacion.showAndWait();

		if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
			ServiciosJugador serviciosJugador = new ServiciosJugador();
			serviciosJugador.eliminarJugador(jugadorActual.getId());

			MenuRegistro menuRegistro = new MenuRegistro(escenario);
			menuRegistro.mostrar();
		}
	}

	private void iniciarNuevaPartida() {
		MenuModoJuego modoJuego = new MenuModoJuego(escenario, jugadorActual);
		modoJuego.mostrar();
	}

	private void cargarPartida() {
		Scene escenaActual = escenario.getScene();
		MenuSeleccionarPartidaGuardada menuCargar = new MenuSeleccionarPartidaGuardada(escenario, jugadorActual,
				escenaActual);
		menuCargar.mostrar();
	}

	private void mostrarMenuRanking() {
		MenuRanking menuRanking = new MenuRanking(escenario, jugadorActual);
		menuRanking.mostrar();
	}

	// AÑADIDO: Método para mostrar la nueva pantalla de partidas rápidas
	private void mostrarMenuRankingPartidas() {
		MenuRankingPartidas menuPartidas = new MenuRankingPartidas(escenario, jugadorActual);
		menuPartidas.mostrar();
	}
}