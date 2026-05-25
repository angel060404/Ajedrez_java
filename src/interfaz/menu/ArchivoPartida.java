package interfaz.menu;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Representa un archivo de partida guardada (.sav) con su fecha formateada para mostrar en pantalla.
 * Se usa en MenuSeleccionarPartidaGuardada para que cada elemento
 * muestre una fecha legible en lugar del nombre crudo del archivo.
 */
public class ArchivoPartida {
	private File archivo;
	private String textoMostrar;

	public ArchivoPartida(File archivo) {
		this.archivo = archivo;
		this.textoMostrar = extraerYFormatearFecha(archivo.getName());
	}
	
	/**
	 * Extrae los 14 dígitos de la marca de tiempo del nombre del archivo (yyyyMMddHHmmss)
	 * y los convierte al formato "dd/MM/yyyy a las HH:mm".
	 * Si no se puede parsear, devuelve el nombre del archivo sin extensión.
	 */
	private String extraerYFormatearFecha(String nombreArchivo) {
		try {
			// Buscamos exactamente 14 dígitos consecutivos en el nombre del archivo
			Pattern patron = Pattern.compile("(\\d{14})");
			Matcher comparador = patron.matcher(nombreArchivo);

			if (comparador.find()) {
				String fechaExtraida = comparador.group(1);

				// Leemos el formato original
				DateTimeFormatter formatoOriginal = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
				LocalDateTime fecha = LocalDateTime.parse(fechaExtraida, formatoOriginal);

				// Formateamos a: Día/Mes/Año a las Hora:Minuto
				DateTimeFormatter formatoBonito = DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");
				return fecha.format(formatoBonito);
			}
		} catch (Exception e) {
			System.err.println("No se pudo parsear la fecha: " + nombreArchivo);
		}

		return nombreArchivo.replace(".sav", "");
	}

	public File getArchivo() {
		return archivo;
	}

	@Override
	public String toString() {
		return textoMostrar;
	}
}