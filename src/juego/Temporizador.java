package juego;

import java.io.Serializable;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import modelo.enums.Color;
import modelo.jugador.Jugador;

/**
 * Gestiona la cuenta atrás del tiempo de un jugador durante la partida.
 * Usa un Timeline de JavaFX que dispara un tick cada segundo.
 * En cada tick: decrementa el tiempo del jugador, comprueba si ha llegado a cero
 * y notifica a la interfaz mediante un Runnable callback.
 *
 * Es serializable para guardarse con la partida, pero Timeline y el callback son
 * marcados como transient porque no son serializables (se recrean al reanudar).
 */
public class Temporizador implements Serializable {
	private static final long serialVersionUID = -3189015525727807451L;
	private transient Timeline timeline;
	private transient Runnable actualizarInterfazCallback;
	private Color colorGanador = null;
	private Jugador jugador;

	public Temporizador(Jugador jugador, Runnable callback) {
		this.jugador = jugador;
		this.actualizarInterfazCallback = callback;

		if (this.jugador.getTiempoRestanteSegundos() <= 0) {
			this.jugador.setTiempoRestanteSegundos(600);
		}
	}

	/**
	 * Crea y arranca el Timeline. En cada tick:
	 * 1. Decrementa el tiempo del jugador en 1 segundo.
	 * 2. Comprueba si el tiempo ha llegado a cero y guarda el color ganador.
	 * 3. Notifica a la interfaz mediante el callback para que actualice el reloj.
	 */
	public void activarTemporizador() {
		this.timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {

			int tiempoActual = this.jugador.getTiempoRestanteSegundos();
			tiempoActual--;
			this.jugador.setTiempoRestanteSegundos(tiempoActual);

			Color posibleGanador = this.comprobarSiElTiempoHaAcabado(tiempoActual);
			if (posibleGanador != null) {
				this.colorGanador = posibleGanador;
			}

			if (this.actualizarInterfazCallback != null) {
				this.actualizarInterfazCallback.run();
			}

		}));

		this.timeline.setCycleCount(Timeline.INDEFINITE);
		this.timeline.play();
	}

	public void setCallback(Runnable callback) {
		this.actualizarInterfazCallback = callback;
	}

	public Color getColorGanador() {
		return this.colorGanador;
	}

	/**
	 * Comprueba si el tiempo ha llegado a cero. Si es así, para el temporizador
	 * y devuelve el color del jugador ganador (el contrario al que se quedó sin tiempo).
	 */
	public Color comprobarSiElTiempoHaAcabado(int tiempoActual) {
		if (tiempoActual <= 0) {
			this.pararTemportizador();
			return this.colorGanador();
		}
		return null;
	}
	
	public Color colorGanador() {
		if (this.jugador.getColor() == Color.NEGRAS) {
			return Color.BLANCAS;
		} else {
			return Color.NEGRAS;
		}
	}

	public String getTiempoFormateado() {
		int tiempoRestante = this.jugador.getTiempoRestanteSegundos();
		int minutos = tiempoRestante / 60;
		int segundos = tiempoRestante % 60;
		return String.format("%02d:%02d", minutos, segundos);
	}

	public void pararTemportizador() {
		if (this.timeline != null) {
			this.timeline.stop();
		}
	}
}