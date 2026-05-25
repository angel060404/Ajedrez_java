package application;

import interfaz.menu.MenuRegistro;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {

	@Override
	public void start(Stage escenarioPrimario) {
		try {
			MenuRegistro menuRegistro = new MenuRegistro(escenarioPrimario);
			escenarioPrimario.setScene(menuRegistro.getEscena());
			escenarioPrimario.show();

			Image icon = new Image(getClass().getResourceAsStream("/assets/descarga.png"));
			escenarioPrimario.getIcons().add(icon);

			escenarioPrimario.setTitle("Ajedrez");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}