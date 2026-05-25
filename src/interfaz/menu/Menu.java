package interfaz.menu;

import javafx.scene.Scene;
import javafx.stage.Stage;

public abstract class Menu {
	protected Stage escenario; // accesible por las subclases

	public Menu(Stage escenario) {
		this.escenario = escenario;
	}

	/* Cierra la ventana principal de la aplicación. */	
	public void cerrar() {
		this.escenario.close();
	}

	/* Muestra este menú estableciendo su escena en el escenario principal. */	
	public void mostrar() {
		this.escenario.setScene(getEscena());
	}

	/* Cada subclase construye y devuelve su propia escena. */
	public abstract Scene getEscena();
}