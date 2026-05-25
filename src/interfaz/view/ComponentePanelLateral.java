package interfaz.view;

import interfaz.menu.MenuFinal;
import interfaz.menu.MenuRegistro;
import javafx.geometry.Pos;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import juego.Partida;
import juego.Temporizador;
import modelo.enums.Color;
import modelo.jugador.Jugador;

/**
 * Panel lateral de la partida que muestra la información de ambos jugadores:
 * nombre, reloj de cuenta atrás y último movimiento registrado.
 *
 * Gestiona los dos temporizadores (uno por jugador) y los alterna en cada
 * cambio de turno. Cuando un reloj llega a cero, muestra el MenuFinal
 * automáticamente.
 */
public class ComponentePanelLateral extends VBox {

	private Partida partidaActual;
	private Stage escenarioPrincipal;

	private Temporizador temporizadorBlancas;
	private Temporizador temporizadorNegras;

	private PanelInformacionJugador panelNegras;
	private PanelInformacionJugador panelBlancas;

	private Runnable alReiniciar;
	private Runnable alVolverAlMenu;

	public ComponentePanelLateral(Partida partidaActual, Stage escenarioPrincipal, Runnable alReiniciar,
			Runnable alVolverAlMenu) {
		super(0);
		this.partidaActual = partidaActual;
		this.escenarioPrincipal = escenarioPrincipal;
		this.alReiniciar = alReiniciar;
		this.alVolverAlMenu = alVolverAlMenu;

		this.setAlignment(Pos.TOP_LEFT);
		this.setPrefWidth(300);

		this.inicializarPanelesYTemporizadores();
		this.ensamblarInterfaz();
	}

	/*
	 * Crea los paneles visuales de ambos jugadores e inicializa sus temporizadores.
	 */
	private void inicializarPanelesYTemporizadores() {
		Jugador jugadorBlancas = obtenerJugadorPorColor(Color.BLANCAS);
		Jugador jugadorNegras = obtenerJugadorPorColor(Color.NEGRAS);

		this.panelNegras = new PanelInformacionJugador("NEGRAS: ", jugadorNegras);
		this.panelBlancas = new PanelInformacionJugador("BLANCAS: ", jugadorBlancas);

		inicializarTemporizadorNegras(jugadorNegras);
		inicializarTemporizadorBlancas(jugadorBlancas);
	}

	private Jugador obtenerJugadorPorColor(Color colorBuscado) {
		for (Jugador jugador : partidaActual.getJugadores()) {
			if (jugador.getColor() == colorBuscado) {
				return jugador;
			}
		}
		return null;
	}

	private void inicializarTemporizadorNegras(Jugador jugador) {
		if (jugador != null) {
			this.temporizadorNegras = new Temporizador(jugador, () -> {
				this.panelNegras.actualizarTiempoEnPantalla(this.temporizadorNegras.getTiempoFormateado());
				Color colorGanador = this.temporizadorNegras.getColorGanador();
				if (colorGanador != null) {
					mostrarMenuVictoria(colorGanador);
				}
			});
			this.panelNegras.actualizarTiempoEnPantalla(this.temporizadorNegras.getTiempoFormateado());
		}
	}

	private void inicializarTemporizadorBlancas(Jugador jugador) {
		if (jugador != null) {
			this.temporizadorBlancas = new Temporizador(jugador, () -> {
				this.panelBlancas.actualizarTiempoEnPantalla(this.temporizadorBlancas.getTiempoFormateado());
				Color colorGanador = this.temporizadorBlancas.getColorGanador();
				if (colorGanador != null) {
					mostrarMenuVictoria(colorGanador);
				}
			});
			this.panelBlancas.actualizarTiempoEnPantalla(this.temporizadorBlancas.getTiempoFormateado());
		}
	}

	private void ensamblarInterfaz() {
		Region separadorCentral = new Region();
		separadorCentral.setPrefHeight(180);

		this.getChildren().addAll(this.panelNegras, separadorCentral, this.panelBlancas);
	}

	/*
	 * Actualiza en el panel de cada jugador el texto del último movimiento
	 * registrado en el historial.
	 */
	public void actualizarUltimosMovimientos() {
		this.panelBlancas
				.actualizarUltimoMovimientoEnPantalla(partidaActual.getHistorialBlancas().obtenerUltimoMovimiento());
		this.panelNegras
				.actualizarUltimoMovimientoEnPantalla(partidaActual.getHistorialNegras().obtenerUltimoMovimiento());
	}

	/**
	 * Para ambos temporizadores, guarda el resultado en BD y muestra el MenuFinal.
	 * Los Runnables de reiniciar y volver son los inyectados en el constructor.
	 */
	private void mostrarMenuVictoria(Color colorGanador) {
		this.pararTemporizadores();

		// Guardar en BD si la victoria es por tiempo
		servicios.ServiciosJugador serviciosJugador = new servicios.ServiciosJugador();

		Jugador ganadorPartida = obtenerJugadorPorColor(colorGanador);
		Jugador perdedorPartida = obtenerJugadorPorColor(colorGanador == Color.BLANCAS ? Color.NEGRAS : Color.BLANCAS);

		Jugador ganadorBD = serviciosJugador.obtenerOCrearJugador(ganadorPartida.getNombre());
		Jugador perdedorBD = serviciosJugador.obtenerOCrearJugador(perdedorPartida.getNombre());

		// Transferimos el tiempo de la partida real a los objetos de la base de datos
		ganadorBD.setTiempoRestanteSegundos(ganadorPartida.getTiempoRestanteSegundos());

		serviciosJugador.procesarFinDePartida(ganadorBD, perdedorBD);

		MenuFinal menuFinal = new MenuFinal(escenarioPrincipal, colorGanador, alReiniciar, alVolverAlMenu, () -> {
			pararTemporizadores();
			new MenuRegistro(escenarioPrincipal).mostrar();
		});

		menuFinal.mostrar();
	}

	/**
	 * Arranca el temporizador del jugador que tiene el turno inicial. Se llama una
	 * sola vez al comenzar la partida desde PartidaView.
	 */
	public void arrancarTemporizadorInicial() {
		if (this.partidaActual.getTurno().aQuienLeToca() == Color.BLANCAS) {
			if (temporizadorBlancas != null)
				temporizadorBlancas.activarTemporizador();
		} else {
			if (temporizadorNegras != null)
				temporizadorNegras.activarTemporizador();
		}
	}

	/**
	 * Para el reloj del jugador que acaba de mover y arranca el del siguiente.
	 */
	public void cambiarTurnoRelojes(Color turnoActual) {
		if (turnoActual == Color.BLANCAS) {
			if (temporizadorNegras != null)
				temporizadorNegras.pararTemportizador();
			if (temporizadorBlancas != null)
				temporizadorBlancas.activarTemporizador();
		} else {
			if (temporizadorBlancas != null)
				temporizadorBlancas.pararTemportizador();
			if (temporizadorNegras != null)
				temporizadorNegras.activarTemporizador();
		}
	}

	public void pararTemporizadores() {
		if (temporizadorBlancas != null)
			temporizadorBlancas.pararTemportizador();
		if (temporizadorNegras != null)
			temporizadorNegras.pararTemportizador();
	}
}