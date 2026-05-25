package juego;

/**
 * Representa el registro de una partida ganada, almacenando el nombre del ganador
 * y el tiempo que tardó en ganar. Se usa para construir el ranking de partidas más rápidas
 * que se muestra en el MenuRankingPartidas.
 *
 * Tiene dos constructores: uno para cuando se carga desde la base de datos (con id)
 * y otro para cuando se va a insertar por primera vez (sin id, lo genera la BD).
 */
public class PartidaRapida {
	private int id;
	private String nombreGanador;
	private int tiempoUtilizadoSegundos;

	// Constructor usado al recuperar un registro existente desde la base de datos.
	public PartidaRapida(int id, String nombreGanador, int tiempoUtilizadoSegundos) {
		this.id = id;
		this.nombreGanador = nombreGanador;
		this.tiempoUtilizadoSegundos = tiempoUtilizadoSegundos;
	}

	/**
	 * Constructor usado al crear un nuevo registro antes de insertarlo en la BD.
	 * El id lo asigna automáticamente SQLite con AUTOINCREMENT.
	 */
	public PartidaRapida(String nombreGanador, int tiempoUtilizadoSegundos) {
		this.nombreGanador = nombreGanador;
		this.tiempoUtilizadoSegundos = tiempoUtilizadoSegundos;
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNombreGanador() {
		return this.nombreGanador;
	}

	public void setNombreGanador(String nombreGanador) {
		this.nombreGanador = nombreGanador;
	}

	public int getTiempoUtilizadoSegundos() {
		return this.tiempoUtilizadoSegundos;
	}

	public void setTiempoUtilizadoSegundos(int tiempoUtilizadoSegundos) {
		this.tiempoUtilizadoSegundos = tiempoUtilizadoSegundos;
	}

	public String getTiempoFormateado() {
		int minutos = this.tiempoUtilizadoSegundos / 60;
		int segundos = this.tiempoUtilizadoSegundos % 60;
		return String.format("%02d:%02d", minutos, segundos);
	}
}