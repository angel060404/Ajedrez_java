package modelo.tablero;

import java.io.Serializable;

import modelo.pieza.Pieza;

/**
 * Representa una casilla del tablero de ajedrez.
 * Almacena su posición (fila, columna), la posición en notación algebraica ("1A"–"8H")
 * y la pieza que la ocupa (null si está vacía).
 * Es serializable para poder guardarse junto con la partida.
 */
public class Casilla implements Serializable {
	private static final long serialVersionUID = -2888202712719541000L;
	private int fila;
	private int columna;
	private Pieza piezaActual;
	private String posicion;

	public Casilla(int fila, int columna, Pieza piezaActual) {
		this.fila = fila;
		this.columna = columna;
		this.piezaActual = piezaActual;
		this.posicion = 8 - fila + "" + (char) ('A' + columna);
	}

	public String getPosicion() {
		return this.posicion;
	}

	public int getFila() {
		return this.fila;
	}

	public int getColumna() {
		return this.columna;
	}

	public Pieza getPieza() {
		return this.piezaActual;
	}

	public void setPieza(Pieza pieza) {
		this.piezaActual = pieza;
	}

	public void vaciarCasilla() {
		this.setPieza(null);
	}

	public boolean estaOcupada() {
		return this.piezaActual != null;
	}

	// Para que compare los atributos en vez de la posiciÃ³n de memoria
	@Override
	public boolean equals(Object o) {

		if (this == o)
			return true;

		if (o == null || getClass() != o.getClass())
			return false;

		Casilla casilla = (Casilla) o;
		return this.fila == casilla.getFila() && this.columna == casilla.getColumna();
	}

}