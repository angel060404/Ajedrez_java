package modelo.jugador;

import java.io.Serializable;

import excepciones.TiempoInvalidoExcepcion;
import modelo.enums.Color;
import modelo.enums.Ranking;

/**
 * Clase abstracta base para los jugadores del juego.
 * Encapsula los datos comunes a todos los jugadores (humanos e IA):
 * identificador de base de datos, nombre, color, puntos, tiempo restante y estadísticas.
 * Es serializable para poder guardarse junto con la partida.
 */
public abstract class Jugador implements Serializable {
	private static final long serialVersionUID = -7930770262284685803L;
	protected int id;
	protected String nombre;
	protected Color color;
	protected int puntos;
	protected int tiempoRestanteSegundos;
	protected int partidasJugadas;
	protected int partidasGanadas;

	public Jugador(String nombre, Color color, Ranking ranking) {
		this.nombre = nombre;
		this.color = color;
		this.puntos = 0;
		this.partidasJugadas = 0;
		this.partidasGanadas = 0;
		this.tiempoRestanteSegundos = 600;
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombre() {
		return this.nombre;
	}

	public Color getColor() {
		return this.color;
	}

	public int getPuntos() {
		return this.puntos;
	}

	public void modificarPuntos(int cantidad) {
		this.puntos += cantidad;
		if (this.puntos < 0) {
			this.puntos = 0;
		}
	}

	public Ranking getRanking() {
		return Ranking.obtenerRankingPorPuntos(this.puntos);
	}

	public int getTiempoRestanteSegundos() {
		return this.tiempoRestanteSegundos;
	}

	public void setTiempoRestanteSegundos(int tiempoRestanteSegundos) {
		if (tiempoRestanteSegundos < 0) {
			throw new TiempoInvalidoExcepcion(
					"El tiempo restante del jugador no puede ser negativo: " + tiempoRestanteSegundos);
		}
		this.tiempoRestanteSegundos = tiempoRestanteSegundos;
	}

	public int getPartidasJugadas() {
		return this.partidasJugadas;
	}

	public void incrementarPartidasJugadas() {
		this.partidasJugadas++;
	}

	public void setPartidasJugadas(int partidasJugadas) {
		this.partidasJugadas = partidasJugadas;
	}

	public int getPartidasGanadas() {
		return this.partidasGanadas;
	}

	public void incrementarPartidasGanadas() {
		this.partidasGanadas++;
	}

	public void setPartidasGanadas(int partidasGanadas) {
		this.partidasGanadas = partidasGanadas;
	}
}