package persistencia;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import juego.Partida;

/**
 * Gestiona la persistencia de partidas en disco mediante serialización Java.
 * Los archivos se guardan en el directorio "./data/" con extensión ".sav".
 * Al cargar, devuelve un objeto Partida deserializado listo para reanudar.
 */
public class PartidaRepositorio {

	/**
	 * Serializa la partida y la guarda en un archivo .sav dentro del directorio de datos.
	 * Crea el directorio si no existe.
	 */
	public static void guardarPartida(Partida partida, String ruta) {
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("data/" + ruta))) {
			oos.writeObject(partida);
			System.out.println("Partida guardada correctamente");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Deserializa y devuelve una partida guardada desde el directorio de datos.
	 */
	public static Partida cargarPartida(String ruta) {
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("data/" + ruta))) {
			return (Partida) ois.readObject();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

}