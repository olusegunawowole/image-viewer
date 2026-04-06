package application;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class CustomButton extends StackPane {
	private BooleanProperty booleanProperty;
	final static String BACKGROUND_COLOR = "rgb(51, 51, 51)";


	public CustomButton(String name) {
		double width = 150;
		String borderWidth = "1px";
		String WHITE = "white";

		Label label = new Label(name);
		label.setStyle("-fx-text-fill: " + WHITE);
		label.setFont(Font.font("Arial", FontWeight.NORMAL, 15));

		getChildren().add(label);
		setStyle("-fx-background-color: " + BACKGROUND_COLOR + "; -fx-border-width:" + borderWidth
				+ "; -fx-border-color:" + WHITE);
		setCursor(Cursor.HAND);
		setPrefWidth(width);
		setMaxWidth(width);
		setMaxHeight(33);
		setOnMouseEntered(e -> {
			setStyle("-fx-background-color: " + WHITE + "; -fx-border-width: " + borderWidth + "; -fx-border-color:"
					+ WHITE);
			label.setStyle("-fx-text-fill: " + BACKGROUND_COLOR);

		});
		setOnMouseExited(e -> {
			setStyle("-fx-background-color: " + BACKGROUND_COLOR + "; -fx-border-width: " + borderWidth
					+ "; -fx-border-color: " + WHITE);
			label.setStyle("-fx-text-fill: " + WHITE);

		});
		setOnMousePressed(e -> {
			setStyle("-fx-opacity: 0.3; -fx-background-color: " + WHITE + "; -fx-border-width: " + borderWidth
					+ "; -fx-border-color: " + WHITE);
		});
		setOnMouseReleased(e -> {
			setStyle("-fx-opacity: 1.0; -fx-background-color: " + WHITE + "; -fx-border-width: " + borderWidth
					+ "; -fx-border-color: " + WHITE);
		});
		disableProperty().addListener((obj, oVal, nVal) -> {
			if (nVal)
				setStyle("-fx-opacity: 0.3; -fx-background-color: " + BACKGROUND_COLOR + "; -fx-border-width: "
						+ borderWidth + "; -fx-border-color: " + WHITE);
			else
				setStyle("-fx-opacity: 1.0; -fx-background-color: " + BACKGROUND_COLOR + "; -fx-border-width: "
						+ borderWidth + "; -fx-border-color: " + WHITE);
		});
	}

	public CustomButton(String name1, String name2, boolean bool) {
		booleanProperty = new SimpleBooleanProperty(bool);
		double width = 150;
		String borderWidth = "1px";
		String WHITE = "white";
		String TRANSPARENT = "rgba(0, 0, 0, 0)";
		Label label = new Label(name1);
		label.setFont(Font.font("Arial", FontWeight.NORMAL, 15));
		setStyle("-fx-background-color: " + TRANSPARENT + "; -fx-border-width: " + borderWidth + "; -fx-border-color:"
				+ WHITE);
		label.setStyle("-fx-text-fill: " + WHITE);
		if (bool) {
			label.setText(name2);
		} else {
			label.setText(name1);
		}
		getChildren().add(label);
		setCursor(Cursor.HAND);
		setPrefWidth(width);
		setMaxWidth(width);
		setMaxHeight(25);
		setOnMouseEntered(e -> {
			setStyle("-fx-background-color: " + WHITE + "; -fx-border-width: " + borderWidth + "; -fx-border-color:"
					+ WHITE);
			label.setStyle("-fx-text-fill: " + BACKGROUND_COLOR);

		});
		setOnMouseExited(e -> {
			setStyle("-fx-background-color: " + BACKGROUND_COLOR + "; -fx-border-width: " + borderWidth
					+ "; -fx-border-color:" + WHITE);
			label.setStyle("-fx-text-fill: " + WHITE);

		});
		setOnMousePressed(e -> {
			setStyle("-fx-opacity: 0.3; -fx-background-color: " + WHITE + "; -fx-border-width: " + borderWidth
					+ "; -fx-border-color:" + WHITE);
		});
		setOnMouseReleased(e -> {
			setStyle("-fx-opacity: 1.0; -fx-background-color: " + WHITE + "; -fx-border-width: " + borderWidth
					+ "; -fx-border-color:" + WHITE);
		});
		disableProperty().addListener((obj, oVal, nVal) -> {
			if (nVal)
				setStyle("-fx-opacity: 0.3; -fx-background-color: " + BACKGROUND_COLOR + "-fx-border-width: "
						+ borderWidth + "; -fx-border-color:" + WHITE);
			else
				setStyle("-fx-opacity: 1.0; -fx-background-color: " + BACKGROUND_COLOR + "-fx-border-width: "
						+ borderWidth + "; -fx-border-color:" + WHITE);
		});
		setOnMouseClicked(e -> {
			boolean value = !booleanProperty.get();
			booleanProperty.set(value);
			if (value) {
				label.setText(name2);
			} else {
				label.setText(name1);
			}
		});
	}
}