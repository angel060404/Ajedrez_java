package interfaz.menu;

import java.io.File;
import java.util.Arrays;

import interfaz.view.PartidaView;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import juego.Partida;
import modelo.jugador.Jugador;
import persistencia.PartidaRepositorio;

/**
 * Menú que lista las partidas guardadas del jugador actual y permite cargar una de ellas.
 * Filtra los archivos .sav del directorio ./data por el nombre del jugador y los ordena
 * del más reciente al más antiguo. Cada elemento del ListView se muestra como fecha legible
 * gracias a la clase ArchivoPartida.
 */
public class MenuSeleccionarPartidaGuardada extends Menu {
	private Jugador jugadorActual;
	private Scene escenaAnterior;

	public MenuSeleccionarPartidaGuardada(Stage escenario, Jugador jugadorActual, Scene escenaAnterior) {
		super(escenario);
		this.jugadorActual = jugadorActual;
		this.escenaAnterior = escenaAnterior;
	}

	@Override
	public Scene getEscena() {
		VBox layout = new VBox(20);
		layout.setAlignment(Pos.CENTER);

		Label titulo = new Label("Mis Partidas Guardadas");
		titulo.getStyleClass().add("titulo");

		ListView<ArchivoPartida> lista = crearListaArchivos();
		Button botonCargar = crearBotonCargar(lista);

		Button botonVolver = new Button("Volver");
		botonVolver.getStyleClass().add("boton-menu");
		botonVolver.setOnAction(e -> escenario.setScene(escenaAnterior));

		layout.getChildren().addAll(titulo, lista, botonCargar, botonVolver);

		return crearEscenaConEstilo(layout);
	}

	/**
	 * Busca en ./data los archivos .sav que contienen el nombre del jugador,
	 * los ordena del más reciente al más antiguo y los añade al ListView.
	 * Si no hay archivos, deshabilita la lista.
	 */
	private ListView<ArchivoPartida> crearListaArchivos() {
		ListView<ArchivoPartida> lista = new ListView<>();
		lista.setMaxWidth(350);
		lista.setMaxHeight(250);

		File directorio = new File("./data");
		File[] archivos = directorio
				.listFiles((dir, nombre) -> nombre.endsWith(".sav") && nombre.contains(jugadorActual.getNombre()));

		if (archivos != null && archivos.length > 0) {
			// Orden descendente: la partida más reciente aparece primero
			Arrays.sort(archivos, (f1, f2) -> f2.getName().compareTo(f1.getName()));
			for (File archivo : archivos) {
				lista.getItems().add(new ArchivoPartida(archivo));
			}
		} else {
			lista.setDisable(true);
		}
		return lista;
	}

	/**
	 * Crea el botón "Cargar Seleccionada". Valida que haya una selección activa
	 * y delega en cargarPartida(String) para lanzar la partida.
	 */
	private Button crearBotonCargar(ListView<ArchivoPartida> lista) {
		Button boton = new Button("Cargar Seleccionada");
		boton.getStyleClass().add("boton-menu");
		boton.setOnAction(e -> {
			ArchivoPartida seleccion = lista.getSelectionModel().getSelectedItem();
			if (seleccion == null) {
				mostrarAlertaSinSeleccion();
				return;
			}
			cargarPartida(seleccion.getArchivo().getName());
		});
		return boton;
	}

	private void mostrarAlertaSinSeleccion() {
		Alert alerta = new Alert(Alert.AlertType.WARNING);
		alerta.setTitle("Atención");
		alerta.setHeaderText(null);
		alerta.setContentText("Por favor, selecciona una partida válida de la lista.");
		alerta.show();
	}

	private Scene crearEscenaConEstilo(VBox layout) {
		Scene escena = new Scene(layout, 800, 600);
		try {
			escena.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
		} catch (Exception ex) {
			System.err.println("Error al cargar CSS: " + ex.getMessage());
		}
		return escena;
	}

	/**
	 * Deserializa el archivo .sav, crea la PartidaView y configura el evento ESCAPE
	 * para la pausa antes de mostrar la escena de juego.
	 */
	private void cargarPartida(String nombreArchivo) {
		Partida partidaCargada = new Partida(PartidaRepositorio.cargarPartida(nombreArchivo));

		if (partidaCargada != null) {
			PartidaView partidaView = new PartidaView(partidaCargada, escenario);
			Scene escenaJuego = new Scene(partidaView, 900, 650);

			try {
				escenaJuego.getStylesheets()
						.add(getClass().getResource("/application/application.css").toExternalForm());
			} catch (Exception ex) {
			}

			// Configuramos ESCAPE para mostrar el menú de pausa con la partida cargada
			escenaJuego.setOnKeyPressed(evento -> {
				if (evento.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
					Jugador j1 = partidaCargada.getJugadores().get(0);
					MenuPausa menuPausa = new MenuPausa(escenario, escenaJuego, j1, partidaCargada);
					menuPausa.setAlSalir(() -> partidaView.pararTemporizadores());
					menuPausa.mostrar();
				}
			});

			escenario.setScene(escenaJuego);
		}
	}
}