package modelo.tablero;

import java.io.Serializable;
import java.util.ArrayList;

import excepciones.CasillaVaciaExcepcion;
import excepciones.CoordenadaFueraDeRangoExcepcion;
import modelo.enums.Color;
import modelo.enums.TipoDePieza;
import modelo.pieza.Alfil;
import modelo.pieza.Caballo;
import modelo.pieza.Peon;
import modelo.pieza.Pieza;
import modelo.pieza.Reina;
import modelo.pieza.Rey;
import modelo.pieza.Torre;

/**
 * Representa el tablero de ajedrez: una cuadrícula de 8×8 casillas.
 * Responsabilidades:
 * - Inicializar las casillas y colocar las piezas en posición estándar.
 * - Ejecutar movimientos lógicos (mover pieza, gestionar CasillaInicial, promoción del peón).
 * - Detectar jaque (el rey de un color está amenazado).
 * - Detectar jaque mate (jaque sin ningún movimiento legal posible).
 * Es serializable para poder guardarse junto con la partida.
 */
public class Tablero implements Serializable {
	private static final long serialVersionUID = 1224330143175962475L;
	private Casilla[][] cuadricula;
	private static int TAMANIO = 8;

	public Tablero() {
		this.cuadricula = new Casilla[Tablero.TAMANIO][Tablero.TAMANIO];
		this.inicializarCasillas();
	}

	// Coloca las piezas en su casilla de inicio correspondiente
	private void inicializarCasillas() {
		Pieza[] negras = ordenarPiezas(Color.NEGRAS);
		Pieza[] blancas = ordenarPiezas(Color.BLANCAS);

		for (int fila = 0; fila < Tablero.TAMANIO; fila++) {
			for (int col = 0; col < Tablero.TAMANIO; col++) {
				if (fila == 0) {
					this.cuadricula[fila][col] = new Casilla(fila, col, negras[col]);
				} else if (fila == 1) {
					this.cuadricula[fila][col] = new Casilla(fila, col, new Peon(Color.NEGRAS));
				} else if (fila == 6) {
					this.cuadricula[fila][col] = new Casilla(fila, col, new Peon(Color.BLANCAS));
				} else if (fila == 7) {
					this.cuadricula[fila][col] = new Casilla(fila, col, blancas[col]);
				} else {
					this.cuadricula[fila][col] = new Casilla(fila, col, null);
				}
			}
		}
	}

	// Ordena las piezas según su posición en tablero
	private Pieza[] ordenarPiezas(Color color) {
		return new Pieza[] { new Torre(color), new Caballo(color), new Alfil(color), new Reina(color), new Rey(color),
				new Alfil(color), new Caballo(color), new Torre(color) };
	}

	public int getTamanio() {
		return Tablero.TAMANIO;
	}

	public Casilla getCasilla(int fila, int columna) {
		if (!casillaDentroDelTablero(fila, columna)) {
			throw new CoordenadaFueraDeRangoExcepcion(
					"Intento de acceso a coordenada inválida: Fila " + fila + ", Columna " + columna);
		}
		return this.cuadricula[fila][columna];
	}

	public boolean hayJaqueMate(Color colorTurno) {
		if (!estaEnJaque(colorTurno))
			return false;

		// Si estamos en jaque, comprobamos si ALGUIEN puede hacer ALGO para salvarnos
		for (int i = 0; i < TAMANIO; i++) {
			for (int j = 0; j < TAMANIO; j++) {
				Pieza pieza = cuadricula[i][j].getPieza();
				if (pieza != null && pieza.getColor() == colorTurno) {
					// Usamos el validador para ver si esta pieza tiene movimientos legales que nos
					// salven
					ArrayList<Casilla> legales = pieza.obtenerMovimientosLegales(this, cuadricula[i][j]);
					if (!legales.isEmpty()) {
						return false; // Hay al menos un movimiento que evita el jaque
					}
				}
			}
		}
		return true;
	}

	public boolean estaEnJaque(Color colorRey) {
		Casilla casillaRey = buscarRey(colorRey);
		if (casillaRey == null)
			return false;

		Color colorEnemigo = (colorRey == Color.BLANCAS) ? Color.NEGRAS : Color.BLANCAS;

		for (int i = 0; i < TAMANIO; i++) {
			for (int j = 0; j < TAMANIO; j++) {
				Pieza enemiga = cuadricula[i][j].getPieza();
				if (enemiga != null && enemiga.getColor() == colorEnemigo) {
					// Obtenemos a dónde puede atacar el enemigo
					ArrayList<Casilla> ataques = enemiga.obtenerMovimientosValidos(this, i, j);
					if (ataques.contains(casillaRey)) {
						return true; // El rey está en la mira
					}
				}
			}
		}
		return false;
	}
	
	public Casilla buscarRey(Color colorRey) {
		for (int i = 0; i < TAMANIO; i++) {
			for (int j = 0; j < TAMANIO; j++) {
				Pieza pieza = cuadricula[i][j].getPieza();
				if (pieza != null && pieza.getTipoDePieza() == TipoDePieza.REY && pieza.getColor() == colorRey) {
					return cuadricula[i][j];
				}
			}
		}
		return null;
	}

	public void ejecutarMovimientoLogico(Casilla origen, Casilla destino) {
		if (!origen.estaOcupada()) {
			throw new CasillaVaciaExcepcion("Movimiento ilegal: Se ha intentado mover una pieza desde la casilla "
					+ origen.getPosicion() + ", pero está vacía.");
		}

		Pieza piezaAMover = origen.getPieza();

		destino.setPieza(piezaAMover);
		origen.vaciarCasilla();

		if (piezaAMover.getTipoDePieza() == TipoDePieza.PEON) {
			((Peon) piezaAMover).promocion(destino);
		}
	}

	public boolean casillaDentroDelTablero(int fila, int columna) {
		return fila >= 0 && fila < TAMANIO && columna >= 0 && columna < TAMANIO;
	}

}