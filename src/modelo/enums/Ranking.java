package modelo.enums;

public enum Ranking {
	PRINCIPIANTE, INTERMEDIO, AVANZADO, EXPERTO, GRAN_MAESTRO;

	public static Ranking obtenerRankingPorPuntos(int puntos) {
		if (puntos < 50)
			return PRINCIPIANTE;
		if (puntos < 100)
			return INTERMEDIO;
		if (puntos < 150)
			return AVANZADO;
		if (puntos < 200)
			return EXPERTO;
		return GRAN_MAESTRO;
	}
}