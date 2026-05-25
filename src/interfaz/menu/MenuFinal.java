package interfaz.menu;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.enums.Color;

/**
 * Menú que se muestra al finalizar una partida, ya sea por jaque mate o por tiempo agotado.
 * Presenta el color ganador y ofrece tres opciones: volver a jugar, ir al menú inicial o cerrar sesión.
 */
public class MenuFinal extends Menu {

	private Color ganador;
	private Runnable reiniciar;
	private Runnable menuInicial;
	private Runnable salir;

	public MenuFinal(Stage escenario, Color ganador, Runnable reiniciar, Runnable menuInicial, Runnable salir) {
		super(escenario);
		this.ganador = ganador;
		this.reiniciar = reiniciar;
		this.menuInicial = menuInicial;
		this.salir = salir;
	}

	@Override
	public Scene getEscena() {
		VBox layout = crearContenedorPrincipal();

		Label labelTitulo = crearLabelTitulo();
		Label labelGanador = crearLabelGanador();

		Button botonReiniciar = crearBoton("Volver a jugar", this::ejecutarReiniciar);
		Button botonMenu = crearBoton("Menú inicial", this::ejecutarMenuInicial);
		Button botonSalir = crearBoton("Cerrar sesion", this::ejecutarSalir);

		layout.getChildren().addAll(labelTitulo, labelGanador, botonReiniciar, botonMenu, botonSalir);

		return crearEscenaConEstilo(layout);
	}

	private VBox crearContenedorPrincipal() {
		VBox layout = new VBox(25);
		layout.setAlignment(Pos.CENTER);
		return layout;
	}

	private Label crearLabelTitulo() {
		Label label = new Label("FIN DE LA PARTIDA");
		label.setStyle("-fx-font-size: 28px; -fx-text-fill: white; -fx-font-weight: bold;");
		return label;
	}

	private Label crearLabelGanador() {
		Label label = new Label("Ganador: " + ganador);
		label.setStyle("-fx-font-size: 20px; -fx-text-fill: white;");
		return label;
	}

	/* Método reutilizable para crear cualquier botón con texto y acción asociada. */	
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

	private void ejecutarReiniciar() {
		if (reiniciar != null) {
			reiniciar.run();
		}
	}

	private void ejecutarMenuInicial() {
		if (menuInicial != null) {
			menuInicial.run();
		}
	}

	private void ejecutarSalir() {
		if (salir != null) {
			salir.run();
		}
	}

	public void setAlReiniciar(Runnable alReiniciar) {
		this.reiniciar = alReiniciar;
	}

	public void setAlMenuInicial(Runnable alMenuInicial) {
		this.menuInicial = alMenuInicial;
	}

	public void setAlSalir(Runnable alSalir) {
		this.salir = alSalir;
	}
}