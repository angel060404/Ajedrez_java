package modelo.pieza.interfaces;

/**
 * Interfaz implementada por las piezas que necesitan saber si han sido movidas
 * desde su posición inicial: Torre, Rey y Peón.
 *
 * - Torre y Rey: para determinar si el enroque es legal (ninguno de los dos debe haberse movido).
 * - Peón: para habilitar el avance de dos casillas solo en el primer movimiento.
 */
public interface CasillaInicial {
	
	public boolean piezaEnCasillaInicial(int filaActual, int colActual);
}
