package modelo.pieza;

import java.util.ArrayList;

import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.pieza.interfaces.CasillaInicial;
import modelo.tablero.Casilla;
import modelo.tablero.Tablero;

/**
 * Representa el peón. Es la pieza con las reglas de movimiento más complejas:
 * - Avanza una casilla hacia adelante si está libre.
 * - Puede avanzar dos casillas desde su posición inicial si ambas están libres.
 * - Captura en diagonal (una casilla) si hay una pieza enemiga.
 * - Las blancas avanzan hacia filas menores (dirección -1), las negras hacia filas mayores (+1).
 *
 * Implementa CasillaInicial para controlar el avance de dos casillas.
 */
public class Peon extends Pieza implements CasillaInicial {
	private static final long serialVersionUID = -7446790992858134378L;

	public Peon(Color color) {
		super(color, TipoDePieza.PEON);
		this.simbolo = '♟';
	}

	@Override
	public ArrayList<Casilla> obtenerMovimientosValidos(Tablero tablero, int filaActual, int columnaActual) {

		ArrayList<Casilla> movimientos = new ArrayList<>();

		movimientoSimple(tablero, movimientos, filaActual, columnaActual);
		dobleSaltoInicial(tablero, movimientos, filaActual, columnaActual);
		capturaDiagonal(tablero, movimientos, filaActual, columnaActual);

		return movimientos;
	}

	private void movimientoSimple(Tablero tablero, ArrayList<Casilla> movimientos, int filaActual, int columnaActual) {
		int nuevaFila = filaActual + this.direccion()[0];
		if (tablero.casillaDentroDelTablero(nuevaFila, columnaActual)) {
			Casilla nuevaCasilla = tablero.getCasilla(nuevaFila, columnaActual);
			if (!nuevaCasilla.estaOcupada()) {
				movimientos.add(nuevaCasilla);
			}
		}
	}

	private void dobleSaltoInicial(Tablero tablero, ArrayList<Casilla> movimientos, int filaActual, int columnaActual) {
		if (piezaEnCasillaInicial(filaActual, columnaActual)) {
			int filaIntermedia = filaActual + this.direccion()[0];
			int dobleSalto = filaActual + this.direccion()[0] * 2;
			if (tablero.casillaDentroDelTablero(dobleSalto, columnaActual)) {
				Casilla casillaIntermedia = tablero.getCasilla(filaIntermedia, columnaActual);
				Casilla casillaDobleSalto = tablero.getCasilla(dobleSalto, columnaActual);
				if (!casillaIntermedia.estaOcupada() && !casillaDobleSalto.estaOcupada()) {
					movimientos.add(casillaDobleSalto);
				}
			}
		}
	}

	private void capturaDiagonal(Tablero tablero, ArrayList<Casilla> movimientos, int filaActual, int columnaActual) {
		int nuevaFila = filaActual + this.direccion()[0];
		int[][] posicionesDiagonales = { { nuevaFila, columnaActual - 1 }, { nuevaFila, columnaActual + 1 } };
		for (int[] posicionDiagonal : posicionesDiagonales) {
			int filaDiagonal = posicionDiagonal[0];
			int columnaDiagonal = posicionDiagonal[1];
			if (tablero.casillaDentroDelTablero(filaDiagonal, columnaDiagonal)) {
				Casilla casillaDiagonal = tablero.getCasilla(filaDiagonal, columnaDiagonal);
				if (casillaDiagonal.estaOcupada() && casillaDiagonal.getPieza().getColor() != this.color) {
					movimientos.add(casillaDiagonal);
				}
			}
		}
	}

	private int[] direccion() {
		if (this.color == Color.BLANCAS) {
			return new int[] { -1, 0 };
		} else {
			return new int[] { 1, 0 };
		}
	}

	public void promocion(Casilla nuevaCasilla) {
		int fila = nuevaCasilla.getFila();
		if ((this.color == Color.BLANCAS && fila == 0) || (this.color == Color.NEGRAS && fila == 7)) {
			nuevaCasilla.setPieza(new Reina(color));
		}
	}

	@Override
	public boolean piezaEnCasillaInicial(int filaActual, int colActual) {
		return (this.color == Color.BLANCAS && filaActual == 6) || (this.color == Color.NEGRAS && filaActual == 1);
	}

}