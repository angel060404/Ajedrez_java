package servicios;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.jugador.Humano;
import modelo.jugador.Jugador;

/**
 * Servicio que encapsula todas las operaciones de base de datos relacionadas
 * con jugadores: buscar, crear, actualizar estadísticas y eliminar.
 *
 * Cada método abre y cierra su propia conexión (try-with-resources) para no
 * mantener conexiones abiertas entre llamadas.
 */
public class ServiciosJugador {

	public ServiciosJugador() {
		ConexionBaseDeDatos.inicializarBaseDeDatos();
	}

	/**
	 * Busca el jugador por nombre en la base de datos. Si no existe, lo crea con 0
	 * puntos. Devuelve siempre un Jugador con los datos actualizados desde la BD.
	 */
	public Jugador obtenerOCrearJugador(String nombre) {
		try (Connection conexion = ConexionBaseDeDatos.conectar()) {
			Jugador jugador = buscarJugadorEnBD(nombre, conexion);
			if (jugador != null)
				return jugador;

			// No existe: lo creamos e inmediatamente lo cargamos para obtener su id
			// autogenerado
			insertarJugadorEnBD(nombre, conexion);
			return buscarJugadorEnBD(nombre, conexion);

		} catch (SQLException excepcion) {
			System.err.println("Error en la gestión de jugador: " + excepcion.getMessage());
		}
		return null;
	}

	/*
	 * Ejecuta el SELECT por nombre y construye el objeto Jugador con los datos de
	 * la BD.
	 */
	private Jugador buscarJugadorEnBD(String nombre, Connection conexion) throws SQLException {
		String consulta = "SELECT * FROM Jugadores WHERE nombre = ?";
		try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
			sentencia.setString(1, nombre);
			ResultSet resultado = sentencia.executeQuery();
			if (resultado.next()) {
				Jugador jugador = new Humano(nombre, null, null);
				jugador.setId(resultado.getInt("id"));
				jugador.modificarPuntos(resultado.getInt("puntos"));
				jugador.setPartidasJugadas(resultado.getInt("partidas_jugadas"));
				jugador.setPartidasGanadas(resultado.getInt("partidas_ganadas"));
				return jugador;
			}
		}
		return null;
	}

	/* Inserta un nuevo jugador con valores iniciales (0 puntos, 0 partidas). */
	private void insertarJugadorEnBD(String nombre, Connection conexion) throws SQLException {
		String consulta = "INSERT INTO Jugadores(nombre, puntos, partidas_jugadas, partidas_ganadas) VALUES(?, 0, 0, 0)";
		try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
			sentencia.setString(1, nombre);
			sentencia.executeUpdate();
		}
	}

	/**
	 * Procesa el resultado de la partida para ambos jugadores: - Ganador: +25
	 * puntos, +1 partida jugada, +1 partida ganada. - Perdedor: -25 puntos, +1
	 * partida jugada. Actualiza las estadísticas y el tiempo de ambos en la BD.
	 */
	public void procesarFinDePartida(Jugador ganador, Jugador perdedor) {
		if (ganador != null && ganador.getId() > 0) {
			ganador.modificarPuntos(25);
			ganador.incrementarPartidasJugadas();
			ganador.incrementarPartidasGanadas();
			actualizarEstadisticasJugador(ganador);

			int tiempoUtilizado = 600 - ganador.getTiempoRestanteSegundos();

			// AÑADIDO: Delegamos el guardado del tiempo en el servicio especializado
			ServiciosPartidaRapida serviciosPartida = new ServiciosPartidaRapida();
			serviciosPartida.guardarTiempoPartida(ganador.getId(), tiempoUtilizado);
		}

		if (perdedor != null && perdedor.getId() > 0) {
			perdedor.modificarPuntos(-25);
			perdedor.incrementarPartidasJugadas();
			actualizarEstadisticasJugador(perdedor);
		}
	}

	/**
	 * Actualiza en la BD los puntos, partidas jugadas y ganadas del jugador.
	 * Llamado tras procesarFinDePartida tanto para el ganador como para el
	 * perdedor.
	 */
	private void actualizarEstadisticasJugador(Jugador jugador) {
		String consultaActualizacion = "UPDATE Jugadores SET puntos = ?, partidas_jugadas = ?, partidas_ganadas = ? WHERE id = ?";
		try (Connection conexion = ConexionBaseDeDatos.conectar();
				PreparedStatement sentenciaPreparada = conexion.prepareStatement(consultaActualizacion)) {

			sentenciaPreparada.setInt(1, jugador.getPuntos());
			sentenciaPreparada.setInt(2, jugador.getPartidasJugadas());
			sentenciaPreparada.setInt(3, jugador.getPartidasGanadas());
			sentenciaPreparada.setInt(4, jugador.getId());
			sentenciaPreparada.executeUpdate();

		} catch (SQLException excepcion) {
			System.err.println("Error al actualizar estadísticas: " + excepcion.getMessage());
		}
	}

	/**
	 * Elimina el jugador y todos sus datos de la base de datos. Llamado desde
	 * MenuInicio cuando el usuario elige "Borrar mi Perfil".
	 */
	public void eliminarJugador(int idJugador) {
		String consultaBorrarPartidas = "DELETE FROM PartidasRapidas WHERE id_jugador = ?";
		String consultaBorrarJugador = "DELETE FROM Jugadores WHERE id = ?";

		try (Connection conexion = ConexionBaseDeDatos.conectar()) {
			// Borramos sus partidas asociadas
			try (PreparedStatement sentenciaPartidas = conexion.prepareStatement(consultaBorrarPartidas)) {
				sentenciaPartidas.setInt(1, idJugador);
				sentenciaPartidas.executeUpdate();
			}

			// Borramos el perfil del jugador
			try (PreparedStatement sentenciaJugador = conexion.prepareStatement(consultaBorrarJugador)) {
				sentenciaJugador.setInt(1, idJugador);
				sentenciaJugador.executeUpdate();
			}
			System.out.println("Jugador y datos eliminados correctamente.");

		} catch (SQLException excepcion) {
			System.err.println("Error al eliminar el jugador: " + excepcion.getMessage());
		}
	}
}