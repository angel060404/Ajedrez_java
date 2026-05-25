package excepciones;

public class CasillaVaciaExcepcion extends IllegalStateException {
	private static final long serialVersionUID = 78219568712316448L;

	public CasillaVaciaExcepcion(String mensaje) {
		super(mensaje);
	}
}