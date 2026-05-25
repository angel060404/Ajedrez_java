package juego;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import modelo.jugador.Jugador;
import modelo.tablero.Tablero;

/**
 * Clase central que agrupa todos los elementos de una partida en curso:
 * el tablero, los jugadores, el gestor de turno y los historiales de movimientos.
 * Es serializable para poder guardarse y cargarse desde disco.
 */
public class Partida implements Serializable {
	private static final long serialVersionUID = 1964888417784246798L;
	private Tablero tableroDeJuego;
	private List<Jugador> listaDeJugadores;
	private Turno gestorDeTurno;
	private RegistroMovimientos historialBlancas;
	private RegistroMovimientos historialNegras;

	public Partida(Jugador jugadorUno, Jugador jugadorDos) {
		this.tableroDeJuego = new Tablero();
		this.gestorDeTurno = new Turno();
		this.listaDeJugadores = new ArrayList<>();
		this.historialBlancas = new RegistroMovimientos();
		this.historialNegras = new RegistroMovimientos();

		this.listaDeJugadores.add(jugadorUno);
		this.listaDeJugadores.add(jugadorDos);
	}
	
	/**
	 * Constructor de copia para restaurar una partida desde disco.
	 * Transfiere todos los datos de la partida guardada a esta nueva instancia.
	 */
	public Partida(Partida partidaGuardada) {
		this.tableroDeJuego = partidaGuardada.getTablero();
		this.gestorDeTurno = partidaGuardada.getTurno();

		this.listaDeJugadores = new ArrayList<>();
		this.listaDeJugadores.addAll(partidaGuardada.getJugadores());

		this.historialBlancas = partidaGuardada.getHistorialBlancas();
		this.historialNegras = partidaGuardada.getHistorialNegras();
	}

	public Tablero getTablero() {
		return this.tableroDeJuego;
	}

	public Turno getTurno() {
		return this.gestorDeTurno;
	}

	public List<Jugador> getJugadores() {
		return this.listaDeJugadores;
	}

	public RegistroMovimientos getHistorialBlancas() {
		return this.historialBlancas;
	}

	public RegistroMovimientos getHistorialNegras() {
		return this.historialNegras;
	}
}