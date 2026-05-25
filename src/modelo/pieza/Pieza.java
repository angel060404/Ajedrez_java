package modelo.pieza;

import java.io.Serializable;
import java.util.ArrayList;

import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.tablero.Casilla;
import modelo.tablero.Tablero;

/**
 * Clase abstracta base para todas las piezas del juego.
 * Encapsula los atributos comunes (color, símbolo Unicode, tipo) y define
 * el metodo que cada pieza concreta debe implementar: calcular sus movimientos válidos.
 *
 * Es serializable para poder guardarse junto con la partida.
 */
public abstract class Pieza implements Serializable {
	private static final long serialVersionUID = 6789098656440508559L;
	protected Color color;
	protected TipoDePieza tipoDePieza;
	protected char simbolo;

	public Pieza(Color color, TipoDePieza tipo) {
		this.color = color;
		this.tipoDePieza = tipo;
	}

	public Color getColor() {
		return color;
	}

	public TipoDePieza getTipoDePieza() {
		return this.tipoDePieza;
	}

	public char getSimbolo() {
		return this.simbolo;
	}

	/**
	 * Calcula todos los movimientos que la pieza podría hacer según sus reglas de movimiento.
	 * Implementado por cada subclase.
	 */
	public abstract ArrayList<Casilla> obtenerMovimientosValidos(Tablero tablero, int fila, int columna);

	/**
	 * Filtra los movimientos pseudolegales eliminando los que dejarían al rey propio en jaque.
	 * Simula cada movimiento en una copia del tablero y descarta los que resultan en jaque.
	 */
	public ArrayList<Casilla> obtenerMovimientosLegales(Tablero tablero, Casilla origen) {
		ArrayList<Casilla> pseudoLegales = this.obtenerMovimientosValidos(tablero, origen.getFila(), origen.getColumna());
		ArrayList<Casilla> legales = new ArrayList<>();
		Color colorJugador = origen.getPieza().getColor();

		for (Casilla destino : pseudoLegales) {
			Pieza piezaOrigen = origen.getPieza();
			Pieza piezaDestino = destino.getPieza();

			// Simula el movimiento temporalmente
			origen.vaciarCasilla();
			destino.setPieza(piezaOrigen);

			// Comprueba si el rey propio queda en jaque tras el movimiento simulado
			if (!tablero.estaEnJaque(colorJugador)) {
				legales.add(destino);
			}
			
			// Deshace la simulación
			destino.setPieza(piezaDestino);
			origen.setPieza(piezaOrigen);
		}
		return legales;
	}

}