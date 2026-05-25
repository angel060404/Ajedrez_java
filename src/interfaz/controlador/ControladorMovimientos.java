package interfaz.controlador;

import java.util.ArrayList;

import interfaz.menu.MenuFinal;
import interfaz.menu.MenuRegistro;
import interfaz.view.ComponentePanelLateral;
import interfaz.view.TableroComponente;
import javafx.stage.Stage;
import juego.Movimiento;
import juego.Partida;
import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.jugador.Jugador;
import modelo.tablero.Casilla;
import servicios.GestorSonidos;
import servicios.ServiciosJugador;

/*
 * Controlador de la lógica de movimientos durante una partida.
 * Gestiona los clics del jugador sobre el tablero, valida y ejecuta movimientos,
 * detecta el jaque mate y coordina el fin de la partida.
 */
public class ControladorMovimientos {

	private Partida partida;
	private TableroComponente tableroComponente;
	private ComponentePanelLateral componentePanelLateral;
	private Stage escenario;
	/* Acción a ejecutar cuando el jugador pulsa "Volver a jugar" */
	private Runnable alReiniciar;
	/* Acción a ejecutar cuando el jugador pulsa "Menú inicial" */
	private Runnable alSalir;
	private Casilla casillaSeleccionada;

	public ControladorMovimientos(Partida partida, TableroComponente tableroComponente,
			ComponentePanelLateral componentePanelLateral, Stage escenario, Runnable alReiniciar, Runnable alSalir) {
		this.partida = partida;
		this.tableroComponente = tableroComponente;
		this.componentePanelLateral = componentePanelLateral;
		this.escenario = escenario;
		this.casillaSeleccionada = null;
		this.alReiniciar = alReiniciar;
		this.alSalir = alSalir;
	}

	public void procesarClick(int fila, int columna) {
		this.tableroComponente.limpiarEfectosVisuales();

		Casilla casillaClicada = this.partida.getTablero().getCasilla(fila, columna);

		if (casillaClicada.getPieza() != null
				&& esSeleccionDePiezaAliada(casillaClicada, this.partida.getTurno().aQuienLeToca())) {
			// El jugador ha clicado sobre una de sus propias piezas: la seleccionamos
			seleccionarPieza(casillaClicada);
		} else if (esMovimientoValido(casillaClicada)) {
			// El jugador ha clicado sobre un destino legal para la pieza seleccionada
			ejecutarMovimiento(casillaClicada);
		} else {
			// Clic en casilla sin utilidad: deseleccionamos
			this.casillaSeleccionada = null;
		}
	}

	public boolean esSeleccionDePiezaAliada(Casilla casilla, Color colorTurnoActual) {
		return casilla.estaOcupada() && colorTurnoActual == casilla.getPieza().getColor();
	}

	/*
	 * Marca una pieza como seleccionada y resalta visualmente sus movimientos
	 * legales.
	 */
	private void seleccionarPieza(Casilla casilla) {
		this.casillaSeleccionada = casilla;
		this.tableroComponente.resaltarCasilla(casilla.getFila(), casilla.getColumna());

		ArrayList<Casilla> movimientosLegales = casilla.getPieza().obtenerMovimientosLegales(partida.getTablero(),
				casilla);

		this.tableroComponente.mostrarMovimientosPosibles(movimientosLegales);
	}

	private boolean esMovimientoValido(Casilla casillaDestino) {
		if (this.casillaSeleccionada == null)
			return false;

		ArrayList<Casilla> movimientosLegales = this.casillaSeleccionada.getPieza()
				.obtenerMovimientosLegales(this.partida.getTablero(), this.casillaSeleccionada);
		return movimientosLegales.contains(casillaDestino);
	}

	private void ejecutarMovimiento(Casilla casillaDestino) {
		int filaOrigen = this.casillaSeleccionada.getFila();
		int columnaOrigen = this.casillaSeleccionada.getColumna();

		boolean habiaPiezaEnemiga = casillaDestino.estaOcupada();

		// Gestionamos el tipo de movimiento (normal o enroque) y lo registramos en el
		// historial
		gestionarMovimiento(casillaDestino, filaOrigen, columnaOrigen);

		// Aplicamos el movimiento en el modelo lógico del tablero
		this.partida.getTablero().ejecutarMovimientoLogico(this.casillaSeleccionada, casillaDestino);

		if (habiaPiezaEnemiga) {
			GestorSonidos.reproducirSonidoComer();
		} else {
			GestorSonidos.reproducirSonidoMover();
		}

		this.tableroComponente.actualizarCasillaVisual(filaOrigen, columnaOrigen);
		this.tableroComponente.actualizarCasillaVisual(casillaDestino.getFila(), casillaDestino.getColumna());

		this.partida.getTurno().cambiarDeTurno();

		// Comprobamos si el jugador que acaba de recibir el turno está en jaque mate
		Color colorEnPeligro = this.partida.getTurno().aQuienLeToca();
		if (this.partida.getTablero().hayJaqueMate(colorEnPeligro)) {
			gestionarMenuFinal(colorEnPeligro);
		}

		this.componentePanelLateral.cambiarTurnoRelojes(colorEnPeligro);
		this.componentePanelLateral.actualizarUltimosMovimientos();

		this.casillaSeleccionada = null;
	}

	/*
	 * Determina si el movimiento es normal o enroque, y lo registra en el
	 * historial.
	 */
	private Movimiento gestionarMovimiento(Casilla destino, int filaOrigen, int columnaOrigen) {
		boolean esEnroque = esEnroque(destino, columnaOrigen);

		Movimiento movimiento;

		if (esEnroque) {
			enrocar(destino, columnaOrigen, filaOrigen);
			movimiento = new Movimiento(this.casillaSeleccionada.getPosicion(), destino.getPosicion(),
					this.casillaSeleccionada.getPieza().getSimbolo(), "Enroque");
		} else {
			movimiento = new Movimiento(this.casillaSeleccionada.getPosicion(), destino.getPosicion(),
					this.casillaSeleccionada.getPieza().getSimbolo());
		}

		registrarMovimiento(movimiento);

		return movimiento;
	}

	private boolean esEnroque(Casilla destino, int columnaOrigen) {
		return this.casillaSeleccionada.getPieza().getTipoDePieza() == TipoDePieza.REY
				&& (destino.getColumna() - columnaOrigen == 2 || destino.getColumna() - columnaOrigen == -2);
	}

	/*
	 * Ejecuta el movimiento de la torre en un enroque, colocándola al lado del rey.
	 */
	private void enrocar(Casilla casillaDestino, int columnaOrigen, int filaOrigen) {
		if (casillaDestino.getColumna() > columnaOrigen) {
			Casilla torreOrigen = this.partida.getTablero().getCasilla(filaOrigen, 7);
			Casilla torreDestino = this.partida.getTablero().getCasilla(filaOrigen, 5);
			torreDestino.setPieza(torreOrigen.getPieza());
			torreOrigen.vaciarCasilla();
			this.tableroComponente.actualizarCasillaVisual(filaOrigen, 7);
			this.tableroComponente.actualizarCasillaVisual(filaOrigen, 5);

		} else {
			Casilla torreOrigen = this.partida.getTablero().getCasilla(filaOrigen, 0);
			Casilla torreDestino = this.partida.getTablero().getCasilla(filaOrigen, 3);
			torreDestino.setPieza(torreOrigen.getPieza());
			torreOrigen.vaciarCasilla();
			this.tableroComponente.actualizarCasillaVisual(filaOrigen, 0);
			this.tableroComponente.actualizarCasillaVisual(filaOrigen, 3);
		}
	}

	private void registrarMovimiento(Movimiento movimiento) {
		if (this.casillaSeleccionada.getPieza().getColor() == Color.BLANCAS) {
			this.partida.getHistorialBlancas().agregarMovimiento(movimiento);
		} else {
			this.partida.getHistorialNegras().agregarMovimiento(movimiento);
		}
	}

	/**
	 * Gestiona el final de la partida por jaque mate: para los relojes, actualiza
	 * la base de datos, reproduce el sonido de victoria y muestra el menú final con
	 * las opciones de reiniciar, volver al menú o cerrar sesión.
	 */
	private void gestionarMenuFinal(Color colorEnPeligro) {
		this.componentePanelLateral.pararTemporizadores();

		Color colorGanador = (colorEnPeligro == Color.BLANCAS) ? Color.NEGRAS : Color.BLANCAS;

		procesarResultadoEnBD(colorGanador);

		MenuFinal menuFinal = new MenuFinal(escenario, colorGanador, alReiniciar, alSalir, () -> {
			this.componentePanelLateral.pararTemporizadores();
			new MenuRegistro(escenario).mostrar();
		});

		menuFinal.mostrar();
	}

	private Jugador obtenerJugadorPorColor(Color color) {
		for (Jugador jugador : this.partida.getJugadores()) {
			if (jugador.getColor() == color)
				return jugador;
		}
		return null;
	}

	/**
	 * Obtiene los jugadores ganador y perdedor desde la base de datos y llama a
	 * ServiciosJugador para la actualización de puntos y estadísticas.
	 */

	private void procesarResultadoEnBD(Color colorGanador) {
		ServiciosJugador serviciosJugador = new ServiciosJugador();

		// Obtenemos los jugadores reales de la partida (los que tienen el tiempo
		// real de los relojes)
		Jugador ganadorPartida = obtenerJugadorPorColor(colorGanador);
		Jugador perdedorPartida = obtenerJugadorPorColor(colorGanador == Color.BLANCAS ? Color.NEGRAS : Color.BLANCAS);

		// Obtenemos los jugadores de la BD para sumarles los puntos
		Jugador ganadorBD = serviciosJugador.obtenerOCrearJugador(ganadorPartida.getNombre());
		Jugador perdedorBD = serviciosJugador.obtenerOCrearJugador(perdedorPartida.getNombre());

		// Le copiamos el tiempo restante de la partida real al jugador de
		// la BD
		ganadorBD.setTiempoRestanteSegundos(ganadorPartida.getTiempoRestanteSegundos());

		// Ahora sí, calculamos y guardamos
		serviciosJugador.procesarFinDePartida(ganadorBD, perdedorBD);
	}

}