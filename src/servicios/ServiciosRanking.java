package servicios;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import modelo.jugador.Humano;
import modelo.jugador.Jugador;

/**
 * Servicio encargado de consultar el ranking global de jugadores en la base de datos.
 * Separado de ServiciosJugador para mantener la responsabilidad única:
 * este servicio solo consulta, nunca modifica datos de jugadores.
 */
public class ServiciosRanking {

	/**
	 * Consulta los 10 jugadores con más puntos en la base de datos, ordenados de mayor a menor.
	 * Construye objetos Jugador con sus estadísticas para mostrarlos en el MenuRanking.
	 */
	public List<Jugador> obtenerTopDiezJugadores() {
		List<Jugador> listaMejores = new ArrayList<>();
		String consultaObtenerMejores = "SELECT * FROM Jugadores ORDER BY puntos DESC LIMIT 10";

		try (Connection conexion = ConexionBaseDeDatos.conectar();
				Statement declaracion = conexion.createStatement();
				ResultSet resultadosConsulta = declaracion.executeQuery(consultaObtenerMejores)) {

			while (resultadosConsulta.next()) {
				Jugador jugador = new Humano(resultadosConsulta.getString("nombre"), null, null);
				jugador.setId(resultadosConsulta.getInt("id"));
				jugador.modificarPuntos(resultadosConsulta.getInt("puntos"));
				jugador.setPartidasJugadas(resultadosConsulta.getInt("partidas_jugadas"));
				jugador.setPartidasGanadas(resultadosConsulta.getInt("partidas_ganadas"));

				listaMejores.add(jugador);
			}
		} catch (SQLException excepcion) {
			System.err.println("Error al obtener el ranking: " + excepcion.getMessage());
		}
		return listaMejores;
	}
}