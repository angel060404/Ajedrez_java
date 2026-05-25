package modelo.pieza;

import java.util.ArrayList;

import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.tablero.Casilla;
import modelo.tablero.Tablero;

/**
 * Representa el alfil. Se mueve en las cuatro diagonales sin límite de casillas,
 * deteniéndose al encontrar una pieza aliada (no puede pasar) o enemiga (puede capturar).
 */
public class Alfil extends Pieza {
	private static final long serialVersionUID = 2946721346160976747L;
	public static int[][] DIRECCIONES = { { -1, -1 }, { 1, 1 }, { 1, -1 }, { -1, 1 } };

	public Alfil(Color color) {
		super(color, TipoDePieza.ALFIL);
		this.simbolo = '♝';
	}

	@Override
	public ArrayList<Casilla> obtenerMovimientosValidos(Tablero tablero, int fila, int columna) {

		ArrayList<Casilla> movimientos = new ArrayList<>();
		for (int[] direccion : Alfil.DIRECCIONES) {
			int i = 1;
			boolean seguir = true;
			while (seguir) {
				int filaPosible = fila + direccion[0] * i;
				int columnaPosible = columna + direccion[1] * i;

				// Si se sale de los límites, no seguir recorriendo
				if (!tablero.casillaDentroDelTablero(filaPosible, columnaPosible)) {
					seguir = false;

					// Si la casilla no está ocupada, añadir movimiento posible
				} else {
					Casilla casilla = tablero.getCasilla(filaPosible, columnaPosible);
					if (!casilla.estaOcupada()) {
						movimientos.add(casilla);

						// Si la casilla está ocupada por una pieza de color contrario,
						// añadir movimiento posible, y no seguir recorriendo
					} else {
						if (casilla.getPieza().getColor() != this.color) {
							movimientos.add(casilla);
						}
						seguir = false;
					}
				}
				i++;
			}
		}
		return movimientos;
	}

}