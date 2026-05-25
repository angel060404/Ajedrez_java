package excepciones;

public class CoordenadaFueraDeRangoExcepcion extends IndexOutOfBoundsException {
	private static final long serialVersionUID = -1017853875090935185L;

	public CoordenadaFueraDeRangoExcepcion(String mensaje) {
		super(mensaje);
	}
}