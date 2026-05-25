package modelo.pieza;

import java.util.ArrayList;

import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.tablero.Casilla;
import modelo.tablero.Tablero;

/**
 * Representa la reina. Combina los movimientos del alfil y la torre:
 * se mueve en las cuatro diagonales y en las cuatro direcciones rectas,
 * sin límite de casillas hasta encontrar una pieza o el borde del tablero.
 */
public class Reina extends Pieza {
	private static final long serialVersionUID = -2411160879406425181L;
	public static int[][] DIRECCIONES = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 }, { -1, -1 }, { -1, 1 }, { 1, -1 },
			{ 1, 1 } };

	public Reina(Color color) {
		super(color, TipoDePieza.REINA);
		this.simbolo = '♛';
	}

	@Override
	public ArrayList<Casilla> obtenerMovimientosValidos(Tablero tablero, int fila, int columna) {

		ArrayList<Casilla> movimientos = new ArrayList<>();
		for (int[] direccion : Reina.DIRECCIONES) {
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