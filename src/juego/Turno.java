package juego;

import java.io.Serializable;

import modelo.enums.Color;

/**
 * Gestiona el turno de la partida alternando entre BLANCAS y NEGRAS.
 * Lleva la cuenta del número de turno: los pares corresponden a BLANCAS y los impares a NEGRAS.
 * Es serializable para persistir junto con la partida guardada.
 */
public class Turno implements Serializable {
	private static final long serialVersionUID = 8894600358591073607L;
	private int turno;

	public Turno() {
		turno = 0;
	}

	public void cambiarDeTurno() {
		turno++;
	}

	public Color aQuienLeToca() {
		if (turno % 2 == 0) {
			return Color.BLANCAS;
		} else {
			return Color.NEGRAS;
		}
	}

}