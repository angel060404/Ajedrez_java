package modelo.jugador;

import modelo.enums.Color;
import modelo.enums.Ranking;

/**
 * Representa un jugador humano.
 *
 * A diferencia de la IA, el jugador humano interactúa con el tablero mediante clics,
 * gestionados por el ControladorMovimientos.
 */
public class Humano extends Jugador {
	private static final long serialVersionUID = 1510773327231840893L;

	public Humano(String nombre, Color color, Ranking ranking) {
		super(nombre, color, ranking);
	}
}