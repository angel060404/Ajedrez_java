package interfaz.menu;

import java.util.Random;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.enums.Color;
import modelo.enums.Ranking;
import modelo.jugador.Humano;
import modelo.jugador.IA;
import modelo.jugador.Jugador;

/**
 * Menú de selección del modo de juego: contra la máquina o contra otro jugador humano.
 * Realiza el sorteo de colores aleatoriamente antes de iniciar la partida.
 */
public class MenuModoJuego extends Menu {
	private Jugador jugadorActual;
	private Random generadorAleatorio;

	public MenuModoJuego(Stage escenario, Jugador jugadorActual) {
		super(escenario);
		this.jugadorActual = jugadorActual;
		this.generadorAleatorio = new Random();
	}

	@Override
	public Scene getEscena() {
		VBox diseñoPrincipal = crearContenedorPrincipal();

		Label etiquetaTitulo = crearLabelTitulo();

		Button botonContraMaquina = crearBoton("Jugar contra la Máquina", this::jugarContraInteligenciaArtificial);
		Button botonContraHumano = crearBoton("Jugar contra un Amigo", this::jugarContraHumano);

		diseñoPrincipal.getChildren().addAll(etiquetaTitulo, botonContraMaquina, botonContraHumano);

		return crearEscenaConEstilo(diseñoPrincipal);
	}

	private VBox crearContenedorPrincipal() {
		VBox diseño = new VBox(25);
		diseño.setAlignment(Pos.CENTER);
		return diseño;
	}

	private Label crearLabelTitulo() {
		Label etiqueta = new Label("Selecciona el Modo de Juego");
		etiqueta.getStyleClass().add("labelTituloMenuRegistro");
		return etiqueta;
	}

	private Button crearBoton(String texto, Runnable accion) {
		Button boton = new Button(texto);
		boton.getStyleClass().add("boton-menu");
		boton.setOnAction(evento -> accion.run());
		return boton;
	}

	private Scene crearEscenaConEstilo(VBox diseño) {
		Scene escena = new Scene(diseño, 800, 600);
		try {
			escena.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());
		} catch (Exception excepcion) {
			excepcion.printStackTrace();
		}
		return escena;
	}

	private void jugarContraInteligenciaArtificial() {
		boolean elJugadorEsBlanco = this.generadorAleatorio.nextBoolean();

		Color colorJugadorUno = elJugadorEsBlanco ? Color.BLANCAS : Color.NEGRAS;
		Color colorMaquina = elJugadorEsBlanco ? Color.NEGRAS : Color.BLANCAS;

		Humano jugadorUnoFinal = new Humano(this.jugadorActual.getNombre(), colorJugadorUno,
				this.jugadorActual.getRanking());
		jugadorUnoFinal.setId(this.jugadorActual.getId());
		jugadorUnoFinal.modificarPuntos(this.jugadorActual.getPuntos());

		IA inteligenciaArtificial = new IA(colorMaquina, Ranking.PRINCIPIANTE);

		System.out.println("Sorteo: " + jugadorUnoFinal.getNombre() + " va con " + colorJugadorUno);

		// TODO: iniciar PartidaView con jugadorUnoFinal e inteligenciaArtificial

	}
	
	/**
	 * Sortea aleatoriamente los colores y navega al registro del segundo jugador,
	 * pasando los datos del primero para que no se pierdan durante el registro.
	 */
	private void jugarContraHumano() {
		boolean elJugadorUnoEsBlanco = this.generadorAleatorio.nextBoolean();

		Color colorJugadorUno = elJugadorUnoEsBlanco ? Color.BLANCAS : Color.NEGRAS;
		Color colorJugadorDos = elJugadorUnoEsBlanco ? Color.NEGRAS : Color.BLANCAS;

		// Preservamos el ID y los puntos del jugador 1 para no perderlos durante el registro del jugador 2
		Humano jugadorUnoSorteado = new Humano(this.jugadorActual.getNombre(), colorJugadorUno,
				this.jugadorActual.getRanking());
		jugadorUnoSorteado.setId(this.jugadorActual.getId());
		jugadorUnoSorteado.modificarPuntos(this.jugadorActual.getPuntos());

		// Abrimos el registro del segundo jugador pasándole el color que le ha tocado
		MenuRegistro registroJugadorDos = new MenuRegistro(escenario, jugadorUnoSorteado, colorJugadorDos);
		registroJugadorDos.mostrar();
	}
}