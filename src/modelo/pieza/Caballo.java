package modelo.pieza;

import java.util.ArrayList;

import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.tablero.Casilla;
import modelo.tablero.Tablero;

/**
 * Representa el caballo. Se mueve en "L": dos casillas en una dirección y una en perpendicular.
 * El caballo es la única pieza que puede saltar sobre otras.
 */
public class Caballo extends Pieza {
	private static final long serialVersionUID = -7181163082021126471L;
	public static int[][] DIRECCIONES = { { -1, 2 }, { 1, 2 }, { -1, -2 }, { 1, -2 }, { 2, -1 }, { 2, 1 }, { -2, -1 }, { -2, 1 } };

	public Caballo(Color color) {
		super(color, TipoDePieza.CABALLO);
		this.simbolo = '♞';
	}

	@Override
	public ArrayList<Casilla> obtenerMovimientosValidos(Tablero tablero, int fila, int columna) {
		ArrayList<Casilla> movimientos = new ArrayList<>();

		for (int[] direccion : Caballo.DIRECCIONES) {
			int filaPosible = fila + direccion[0];
			int columnaPosible = columna + direccion[1];

			if (tablero.casillaDentroDelTablero(filaPosible, columnaPosible)) {
				
				Casilla casilla = tablero.getCasilla(filaPosible, columnaPosible);
				
				// Si la casilla está vacía puede moverse
				if (!casilla.estaOcupada()) {
					movimientos.add(casilla);
				// Si hay una pieza enemiga, puede capturarla
				} else if (casilla.getPieza().getColor() != this.color) {
					movimientos.add(casilla);
				}
			}
		}
		return movimientos;
	}
}