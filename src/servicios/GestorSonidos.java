package servicios;

import javafx.scene.media.AudioClip;

/**
 * Gestiona la reproducción de efectos de sonido del juego.
 * Todos los métodos son estáticos para poder llamarse desde cualquier parte sin instanciar la clase.
 * Los archivos de audio se cargan desde la carpeta de recursos "/assets/".
 *
 * Efectos disponibles:
 * - Mover pieza (movimiento normal sin captura)
 * - Comer pieza (movimiento con captura)
 * - Ganar partida
 * - Perder partida
 */
public class GestorSonidos {

	/**
	 * Carga un AudioClip desde la carpeta de recursos y lo reproduce una vez.
	 * Si el archivo no se encuentra, muestra un error por consola sin interrumpir la partida.
	 */
	private static void reproducir(String rutaRelativa) {
		try {
			String rutaAbsoluta = GestorSonidos.class.getResource(rutaRelativa).toExternalForm();
			AudioClip clipDeAudio = new AudioClip(rutaAbsoluta);
			clipDeAudio.play();
		} catch (Exception excepcion) {
			System.out.println("No se pudo reproducir el sonido: " + rutaRelativa);
		}
	}

	public static void reproducirSonidoMover() {
		reproducir("/assets/movimiento.mp3");
	}

	public static void reproducirSonidoComer() {
		reproducir("/assets/captura.mp3");
	}
}