package interfaz.menu;

import interfaz.view.PartidaView;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import juego.Partida;
import modelo.enums.Color;
import modelo.jugador.Humano;
import modelo.jugador.Jugador;
import servicios.ServiciosJugador;

/**
 * Menú de registro de jugadores. Se usa en dos contextos distintos:
 * - Constructor sin jugador1: registro del primer jugador (muestra también "Cerrar Juego").
 * - Constructor con jugador1: registro del segundo jugador, previo al inicio de la partida.
 *
 * Al registrarse, el jugador se busca o crea en la base de datos y se transfieren
 * todos sus datos (id, puntos, estadísticas) al objeto Humano que entra en partida.
 */
public class MenuRegistro extends Menu {
	private Jugador jugador1;
	private Color colorJugador2;

	public MenuRegistro(Stage escenario) {
		super(escenario);
		this.jugador1 = null;
	}

	public MenuRegistro(Stage escenario, Jugador jugador1, Color colorJugador2) {
		super(escenario);
		this.jugador1 = jugador1;
		this.colorJugador2 = colorJugador2;
	}

	@Override
	public Scene getEscena() {
		VBox layout = crearContenedorPrincipal();

		Label labelTitulo = crearLabelTitulo();
		TextField textoNombre = crearCampoTexto();
		Button botonContinuar = crearBotonContinuar(textoNombre);

		layout.getChildren().addAll(labelTitulo, textoNombre, botonContinuar);

		if (this.jugador1 == null) {
			Button botonCerrarJuego = crearBoton("Cerrar Juego", () -> System.exit(0));
			layout.getChildren().add(botonCerrarJuego);
		}

		return crearEscenaConEstilo(layout);
	}

	private VBox crearContenedorPrincipal() {
		VBox layout = new VBox(20);
		layout.setAlignment(Pos.CENTER);
		return layout;
	}

	private Label crearLabelTitulo() {
		String texto = (this.jugador1 == null) ? "Bienvenido, ¿cómo te llamas?"
				: "Jugador 2, te tocan las " + this.colorJugador2;
		Label labelTitulo = new Label(texto);
		labelTitulo.getStyleClass().add("labelTituloMenuRegistro");
		return labelTitulo;
	}

	private TextField crearCampoTexto() {
		TextField textoNombre = new TextField();
		textoNombre.setPromptText("Introduce tu nombre...");
		textoNombre.setMaxWidth(300);
		return textoNombre;
	}

	private Button crearBoton(String texto, Runnable accion) {
		Button boton = new Button(texto);
		boton.getStyleClass().add("boton-menu");
		boton.setOnAction(e -> accion.run());
		return boton;
	}

	private Button crearBotonContinuar(TextField textoNombre) {
		Button botonContinuar = crearBoton("Continuar", () -> procesarRegistro(textoNombre));
		botonContinuar.setOnKeyPressed(e -> {
			if (e.getCode() == KeyCode.ENTER) {
				procesarRegistro(textoNombre);
			}
		});
		return botonContinuar;
	}

	private Scene crearEscenaConEstilo(VBox layout) {
		Scene escena = new Scene(layout, 800, 600);
		aplicarEstilosCss(escena);
		return escena;
	}

	private void aplicarEstilosCss(Scene escena) {
		try {
			escena.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Procesa el nombre introducido, obtiene o crea el jugador en la base de datos,
	 * transfiere todos sus datos al objeto Humano y navega al siguiente paso:
	 * - Si es el jugador 1: va al MenuInicio.
	 * - Si es el jugador 2: inicia directamente la partida.
	 */
	private void procesarRegistro(TextField textoNombre) {
		String nombre = textoNombre.getText().trim();
		
		if (nombre.isEmpty()) {
			nombre = (this.jugador1 == null) ? "Jugador 1" : "Jugador 2";
		}

		ServiciosJugador serviciosJugador = new ServiciosJugador();
		Jugador jugadorDesdeBaseDeDatos = serviciosJugador.obtenerOCrearJugador(nombre);

		Color colorSesion = (this.jugador1 == null) ? Color.BLANCAS : this.colorJugador2;

		// Construimos el Humano con los datos reales de la BD (puntos, estadísticas, id)
		Humano jugadorFinal = new Humano(jugadorDesdeBaseDeDatos.getNombre(), colorSesion,
				jugadorDesdeBaseDeDatos.getRanking());
		jugadorFinal.setId(jugadorDesdeBaseDeDatos.getId());
		jugadorFinal.modificarPuntos(jugadorDesdeBaseDeDatos.getPuntos());
		jugadorFinal.setPartidasJugadas(jugadorDesdeBaseDeDatos.getPartidasJugadas());
		jugadorFinal.setPartidasGanadas(jugadorDesdeBaseDeDatos.getPartidasGanadas());

		if (this.jugador1 == null) {
			MenuInicio menuInicio = new MenuInicio(escenario, jugadorFinal);
			menuInicio.mostrar();
		} else {
			iniciarPartida(this.jugador1, jugadorFinal);
		}
	}

	/* Crea la partida y la vista, configura el evento ESCAPE para la pausa y cambia la escena. */
	private void iniciarPartida(Jugador jugador1, Jugador jugador2) {
		Partida nuevaPartida = new Partida(jugador1, jugador2);
		PartidaView partidaView = new PartidaView(nuevaPartida, escenario);

		Scene escenaJuego = new Scene(partidaView, 900, 650);
		aplicarEstilosCss(escenaJuego);

		configurarPausaConEscape(escenaJuego, partidaView, jugador1, nuevaPartida);

		escenario.setScene(escenaJuego);
	}

	/**
	 * Configura el evento de teclado ESCAPE sobre la escena de juego para mostrar el menú de pausa.
	 * Inyecta en el MenuPausa el callback de parar temporizadores.
	 */
	private void configurarPausaConEscape(Scene escenaJuego, PartidaView partidaView, Jugador jugador1,
			Partida partida) {
		escenaJuego.setOnKeyPressed(e -> {
			if (e.getCode() == KeyCode.ESCAPE) {
				MenuPausa menuPausa = new MenuPausa(escenario, escenaJuego, jugador1, partida);
				menuPausa.setAlSalir(() -> partidaView.pararTemporizadores());
				menuPausa.mostrar();
			}
		});
	}
}