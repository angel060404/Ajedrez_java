package servicios;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestiona la conexión y la inicialización de la base de datos SQLite.
 * La base de datos se crea automáticamente en el directorio del proyecto si no existe.
 * La tabla Jugadores contiene: id, nombre, puntos, partidas_jugadas, partidas_ganadas y tiempo_total.
 */
public class ConexionBaseDeDatos {

	/** Ruta absoluta del directorio donde se ejecuta la aplicación. */
	private static final String DIRECTORIO_PROYECTO = System.getProperty("user.dir");

	/** Nombre del archivo de base de datos SQLite. */
	private static final String NOMBRE_BASE_DE_DATOS = "ajedrez.db";

	/** URL de conexión JDBC construida a partir del directorio y el nombre del archivo. */
	private static final String URL_CONEXION = "jdbc:sqlite:" + DIRECTORIO_PROYECTO + File.separator
			+ NOMBRE_BASE_DE_DATOS;

	/**
	 * Abre y devuelve una conexión activa a la base de datos SQLite.
	 * Intenta registrar el driver JDBC de SQLite antes de conectar.
	 * Si el driver no se encuentra, muestra un error pero intenta conectar igualmente.
	 */
	public static Connection conectar() throws SQLException {
		try {
			Class.forName("org.sqlite.JDBC");
		} catch (ClassNotFoundException excepcion) {
			System.err.println("Error: Driver de SQLite no encontrado.");
		}
		return DriverManager.getConnection(URL_CONEXION);
	}

	/**
	 * Crea las tablas de la base de datos si todavía no existen.
	 * Se llama una vez al arrancar la aplicación desde ServiciosJugador.
	 *
	 * Tablas creadas:
	 * - Jugadores: almacena el perfil y las estadísticas de cada jugador.
	 * - PartidasRapidas: almacena el tiempo consumido por partida, vinculado al jugador ganador.
	 */
	public static void inicializarBaseDeDatos() {
		String consultaCrearJugadores = "CREATE TABLE IF NOT EXISTS Jugadores ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT," + "nombre TEXT UNIQUE NOT NULL," + "puntos INTEGER DEFAULT 0,"
				+ "partidas_jugadas INTEGER DEFAULT 0," + "partidas_ganadas INTEGER DEFAULT 0" + ");";

		String consultaCrearPartidas = "CREATE TABLE IF NOT EXISTS PartidasRapidas ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT," + "id_jugador INTEGER NOT NULL,"
				+ "tiempo_segundos INTEGER NOT NULL," + "FOREIGN KEY(id_jugador) REFERENCES Jugadores(id)" + ");";

		try (Connection conexion = conectar(); Statement declaracion = conexion.createStatement()) {
			declaracion.execute(consultaCrearJugadores);
			declaracion.execute(consultaCrearPartidas);
		} catch (SQLException excepcion) {
			System.err.println("Error al inicializar la base de datos: " + excepcion.getMessage());
		}
	}
}