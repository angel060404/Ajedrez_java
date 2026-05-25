package servicios;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import juego.PartidaRapida;

/**
 * Servicio encargado de las operaciones de base de datos relacionadas con la tabla PartidasRapidas.
 * Separado de ServiciosJugador para mantener la responsabilidad única:
 * este servicio solo gestiona los registros de tiempos de partidas ganadas.
 *
 * Se usa en dos momentos:
 * - Al terminar una partida: guarda el tiempo del ganador.
 * - Al abrir el MenuRankingPartidas: carga las 10 partidas más rápidas.
 */
public class ServiciosPartidaRapida {

	/**
	 * Inserta un nuevo registro en la tabla PartidasRapidas con el id del ganador
	 * y el tiempo que tardó en ganar, en segundos.
	 * Llamado desde ServiciosJugador al procesar el fin de partida.
	 */
	public void guardarTiempoPartida(int idGanador, int tiempoUtilizadoSegundos) {
		String consultaInsercionTiempo = "INSERT INTO PartidasRapidas(id_jugador, tiempo_segundos) VALUES(?, ?)";
		try (Connection conexion = ConexionBaseDeDatos.conectar();
				PreparedStatement sentenciaPreparada = conexion.prepareStatement(consultaInsercionTiempo)) {

			sentenciaPreparada.setInt(1, idGanador);
			sentenciaPreparada.setInt(2, tiempoUtilizadoSegundos);
			sentenciaPreparada.executeUpdate();

		} catch (SQLException excepcion) {
			System.err.println("Error al guardar registro de tiempo: " + excepcion.getMessage());
		}
	}

	/**
	 * Consulta las 10 partidas ganadas en menos tiempo, ordenadas de menor a mayor (más rápida primero).
	 * Hace un JOIN con la tabla Jugadores para obtener el nombre del ganador.
	 */
	public List<PartidaRapida> obtenerTopDiezPartidasRapidas() {
		List<PartidaRapida> listaPartidas = new ArrayList<>();

		String consultaObtenerPartidas = "SELECT P.id, J.nombre, P.tiempo_segundos " + "FROM PartidasRapidas P "
				+ "JOIN Jugadores J ON P.id_jugador = J.id " + "ORDER BY P.tiempo_segundos ASC LIMIT 10";

		try (Connection conexion = ConexionBaseDeDatos.conectar();
				Statement declaracion = conexion.createStatement();
				ResultSet resultadosConsulta = declaracion.executeQuery(consultaObtenerPartidas)) {

			while (resultadosConsulta.next()) {
				PartidaRapida partida = new PartidaRapida(resultadosConsulta.getInt("id"),
						resultadosConsulta.getString("nombre"), resultadosConsulta.getInt("tiempo_segundos"));
				listaPartidas.add(partida);
			}
		} catch (SQLException excepcion) {
			System.err.println("Error al obtener ranking de partidas rápidas: " + excepcion.getMessage());
		}
		return listaPartidas;
	}
}