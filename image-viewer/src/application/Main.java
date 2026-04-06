 package application;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;

public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		try {
			BorderPane root = new BorderPane();
			PhotoGallery gallery = new PhotoGallery();
			root.setCenter(gallery);
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			KeyCombination kc = new KeyCodeCombination(KeyCode.O, KeyCombination.SHORTCUT_DOWN);
			scene.getAccelerators().put(kc, () -> gallery.open());
			scene.setOnKeyPressed(event -> gallery.onKeyPressed(event));
			primaryStage.setScene(scene);
			primaryStage.setTitle("Photo Gallery");
			primaryStage.setOnHiding(e -> {
				gallery.save();
			});
			primaryStage.show();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}
