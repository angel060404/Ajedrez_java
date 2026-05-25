package juego;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Historial de movimientos de un jugador durante la partida.
 * Mantiene una lista ordenada de Movimiento y permite consultar el último registrado,
 * que se muestra en el panel lateral tras cada jugada.
 * Es serializable para persistir junto con la partida guardada.
 */
public class RegistroMovimientos implements Serializable {
	private static final long serialVersionUID = -4740103088522476690L;
	private List<Movimiento> listaDeMovimientos;

	public RegistroMovimientos() {
		this.listaDeMovimientos = new ArrayList<>();
	}

	public void agregarMovimiento(Movimiento nuevoMovimiento) {
		this.listaDeMovimientos.add(nuevoMovimiento);
	}

	public List<Movimiento> obtenerTodosLosMovimientos() {
		return this.listaDeMovimientos;
	}

	public Movimiento obtenerUltimoMovimiento() {
		if (this.listaDeMovimientos.isEmpty()) {
			return null;
		}
		return this.listaDeMovimientos.get(this.listaDeMovimientos.size() - 1);
	}
}