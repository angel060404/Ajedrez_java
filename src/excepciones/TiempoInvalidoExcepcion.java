package excepciones;

public class TiempoInvalidoExcepcion extends IllegalArgumentException {
	private static final long serialVersionUID = 9027808038055917915L;

	public TiempoInvalidoExcepcion(String mensaje) {
		super(mensaje);
	}
}