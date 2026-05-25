package interfaz.menu;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import juego.Partida;
import modelo.jugador.Jugador;
import persistencia.PartidaRepositorio;

/**
 * Menú de pausa que se muestra al pulsar ESCAPE durante una partida.
 * Permite al jugador reanudar la partida, guardarla en disco o salir hacia el registro,
 * con opción de guardar antes de salir.
 */
public class MenuPausa extends Menu {

	private Scene escenaJuego;
	private Runnable alSalir;
	private Jugador jugadorAGuardar;
	private Partida partidaAGuardar;

	public MenuPausa(Stage escenario, Scene escenaJuego, Jugador j1, Partida partidaAGuardar) {
		super(escenario);
		this.jugadorAGuardar = j1;
		this.escenaJuego = escenaJuego;
		this.partidaAGuardar = partidaAGuardar;
	}

	@Override
	public Scene getEscena() {
		VBox layout = crearContenedorPrincipal();

		Button botonReanudar = crearBoton("Reanudar", this::reanudarPartida);
		Button botonGuardar = crearBoton("Guardar Partida", this::accionGuardarBoton);
		Button botonSalir = crearBoton("Salir", this::accionSalir);

		layout.getChildren().addAll(botonReanudar, botonGuardar, botonSalir);

		return crearEscenaConEstilo(layout);
	}

	private VBox crearContenedorPrincipal() {
		VBox layout = new VBox(25);
		layout.setAlignment(Pos.CENTER);
		return layout;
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

	private void reanudarPartida() {
		this.escenario.setScene(escenaJuego);
	}

	private void accionGuardarBoton() {
		guardarDatosPartida();
		mostrarAlertaGuardadoExitoso();
	}

	/**
	 * Al pulsar "Salir", muestra un diálogo con tres opciones:
	 * guardar y salir, salir sin guardar, o cancelar.
	 * Si se confirma la salida, ejecuta la limpieza y redirige al registro.
	 */
	private void accionSalir() {
		Alert alerta = crearAlertaConfirmacionSalir();

		ButtonType botonSi = new ButtonType("Sí, guardar");
		ButtonType botonNo = new ButtonType("No, salir sin guardar");
		ButtonType botonCancelar = new ButtonType("Cancelar", ButtonType.CANCEL.getButtonData());

		alerta.getButtonTypes().setAll(botonSi, botonNo, botonCancelar);
		Optional<ButtonType> resultado = alerta.showAndWait();

		if (resultado.isPresent() && resultado.get() != botonCancelar) {

			if (resultado.get() == botonSi) {
				guardarDatosPartida();
			}

			ejecutarLimpiezaYRedireccion();
		}
	}

	/**
	 * Serializa la partida a un archivo .sav cuyo nombre incluye el jugador y la fecha actual.
	 * Formato: nombre_yyyyMMddHHmmss.sav
	 */
	private void guardarDatosPartida() {
		DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
		String fechaFormateada = LocalDateTime.now().format(formato);
		String nombreArchivo = jugadorAGuardar.getNombre() + "_" + fechaFormateada + ".sav";

		PartidaRepositorio.guardarPartida(partidaAGuardar, nombreArchivo);
	}

	/* Para los temporizadores mediante el callback inyectado y navega al menú de registro. */
	private void ejecutarLimpiezaYRedireccion() {
		if (alSalir != null) {
			alSalir.run();
		}
		MenuRegistro menuRegistro = new MenuRegistro(escenario);
		menuRegistro.mostrar();
	}

	private void mostrarAlertaGuardadoExitoso() {
		Alert alerta = new Alert(Alert.AlertType.INFORMATION);
		alerta.setTitle("Juego Guardado");
		alerta.setHeaderText(null);
		alerta.setContentText("¡Tu progreso se ha guardado correctamente!");
		alerta.show();
	}

	private Alert crearAlertaConfirmacionSalir() {
		Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
		alerta.setTitle("Salir de la partida");
		alerta.setHeaderText("¿Quieres guardar la partida antes de salir?");
		alerta.setContentText("Selecciona una opción:");
		return alerta;
	}

	public void setAlSalir(Runnable callback) {
		this.alSalir = callback;
	}
}