package modelo.jugador;

import modelo.enums.Color;
import modelo.enums.Ranking;

/**
 * Representa un jugador controlado por la máquina.
 * El nivel de dificultad se almacena mediante el enum Ranking.
 *
 * NOTA: la lógica de decisión de movimientos de la IA está pendiente de implementar.
 * Esta clase solo define la estructura del jugador artificial.
 */
public class IA extends Jugador {
	private static final long serialVersionUID = 1257246864576336908L;

	public IA(Color color, Ranking nivelDificultad) {
		super("Máquina (" + nivelDificultad + ")", color, nivelDificultad);
	}
}