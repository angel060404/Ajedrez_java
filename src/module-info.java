module AjedrezJava {
	requires javafx.controls;
	requires javafx.graphics;
	requires java.desktop;
	requires java.sql;
	requires javafx.media;
	
	opens application to javafx.graphics, javafx.fxml;
}
