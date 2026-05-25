package modelo.pieza;

import java.util.ArrayList;

import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.pieza.interfaces.CasillaInicial;
import modelo.tablero.Casilla;
import modelo.tablero.Tablero;

/**
 * Representa la torre. Se mueve en las cuatro direcciones rectas (horizontal y vertical)
 * sin límite de casillas, deteniéndose al encontrar cualquier pieza.
 * Implementa CasillaInicial para controlar si el enroque con el rey es posible.
 */
public class Torre extends Pieza implements CasillaInicial {
	private static final long serialVersionUID = -2657323176583936953L;
	public static int[][] DIRECCIONES = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

	public Torre(Color color) {
		super(color, TipoDePieza.TORRE);
		this.simbolo = '♜';
	}

	@Override
	public ArrayList<Casilla> obtenerMovimientosValidos(Tablero tablero, int fila, int columna) {

		ArrayList<Casilla> movimientos = new ArrayList<>();
		for (int[] direccion : Torre.DIRECCIONES) {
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

	@Override
	public boolean piezaEnCasillaInicial(int filaActual, int colActual) {
		return (colActual == 0 || colActual == 7) && ((this.color == Color.BLANCAS && filaActual == 7)
				|| (this.color == Color.NEGRAS && filaActual == 0));
	}

}