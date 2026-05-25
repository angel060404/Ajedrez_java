package juego;

import java.io.Serializable;

/**
 * Representa un movimiento realizado durante la partida.
 * Almacena el símbolo de la pieza, las posiciones de origen y destino,
 * y una descripción que se muestra en el panel lateral.
 * Es serializable para poder guardarse junto con la partida.
 */
public class Movimiento implements Serializable {
	private static final long serialVersionUID = -1796747551339567894L;
	private final char simbolo;
	private final String descripcion;
	private final String posicionOrigen;
	private final String posicionDestino;

	public Movimiento(String posicionOrigen, String posicionDestino, char simbolo) {
		this.simbolo = simbolo;
		this.posicionOrigen = posicionOrigen;
		this.posicionDestino = posicionDestino;
		this.descripcion = simbolo + ": " + posicionOrigen + " -> " + posicionDestino;
	}
	
	/* Constructor para movimientos especiales (enroque). */
	public Movimiento(String posicionOrigen, String posicionDestino, char simbolo, String movimientoEspecial) {
		this.simbolo = simbolo;
		this.posicionOrigen = posicionOrigen;
		this.posicionDestino = posicionDestino;
		this.descripcion = movimientoEspecial;
	}

	public String getDescripcion() {
		return this.descripcion;
	}

	public char getSimbolo() {
		return this.simbolo;
	}

	public String getPosicionOrigen() {
		return this.posicionOrigen;
	}

	public String getPosicionDestino() {
		return this.posicionDestino;
	}
}