package modelo.pieza;

import java.util.ArrayList;

import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.pieza.interfaces.CasillaInicial;
import modelo.tablero.Casilla;
import modelo.tablero.Tablero;

/**
 * Representa el rey. Se mueve exactamente una casilla en cualquier dirección.
 * Implementa CasillaInicial para controlar si el enroque es posible.
 * El enroque se valida y ejecuta en el ControladorMovimientos; aquí solo se incluye
 * como movimiento candidato (dos columnas a izquierda o derecha).
 */
public class Rey extends Pieza implements CasillaInicial {
	private static final long serialVersionUID = 1382945068104149712L;
	public static int[][] DIRECCIONES = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 }, { -1, -1 }, { -1, 1 }, { 1, -1 },
			{ 1, 1 } };

	public Rey(Color color) {
		super(color, TipoDePieza.REY);
		this.simbolo = '♚';
	}

	@Override
	public ArrayList<Casilla> obtenerMovimientosValidos(Tablero tablero, int fila, int columna) {
		ArrayList<Casilla> movimientos = new ArrayList<>();

		for (int[] direccion : Rey.DIRECCIONES) {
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
		aniadirEnroques(tablero, fila, columna, movimientos);

		return movimientos;
	}

	public void aniadirEnroques(Tablero tablero, int fila, int columna, ArrayList<Casilla> movimientos) {
		Casilla casillaTorreIzquierda = tablero.getCasilla(fila, 0);
		Casilla casillaTorreDerecha = tablero.getCasilla(fila, 7);

		if (casillaTorreIzquierda.estaOcupada() && casillaTorreIzquierda.getPieza().getTipoDePieza() == TipoDePieza.TORRE) {
			Torre torre = (Torre) casillaTorreIzquierda.getPieza();
			if (puedeEnrocar(tablero, torre, tablero.getCasilla(fila, columna), casillaTorreIzquierda)) {
				movimientos.add(tablero.getCasilla(fila, columna - 2));
			}
		}

		if (casillaTorreDerecha.estaOcupada() && casillaTorreDerecha.getPieza().getTipoDePieza() == TipoDePieza.TORRE) {
			Torre torre = (Torre) casillaTorreDerecha.getPieza();
			if (puedeEnrocar(tablero, torre, tablero.getCasilla(fila, columna), casillaTorreDerecha)) {
				movimientos.add(tablero.getCasilla(fila, columna + 2));
			}
		}
	}

	public boolean puedeEnrocar(Tablero tablero, Torre torre, Casilla casillaRey, Casilla casillaTorre) {

		if (torre.getColor() != this.color) {
			return false;
		}

		// Verifica que el rey y la torre sigan en sus posiciones iniciales
		if (!this.piezaEnCasillaInicial(casillaRey.getFila(), casillaRey.getColumna())
				|| !torre.piezaEnCasillaInicial(casillaTorre.getFila(), casillaTorre.getColumna())) {
			return false;
		}

		// Determina hacia qué lado se realiza el enroque:
		int direccion = (casillaTorre.getColumna() > casillaRey.getColumna()) ? 1 : -1;
		// Recorre las casillas intermedias para ver si están vacías
		int columna = casillaRey.getColumna() + direccion;
		while (columna != casillaTorre.getColumna()) {
			if (tablero.getCasilla(casillaRey.getFila(), columna).estaOcupada()) {
				return false;
			}
			columna += direccion;
		}
		return true;
	}

	@Override
	public boolean piezaEnCasillaInicial(int filaActual, int colActual) {
		return colActual == 4 && ((this.color == Color.BLANCAS && filaActual == 7)
				|| (this.color == Color.NEGRAS && filaActual == 0));
	}

}