package application;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Cursor;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polyline;
import javafx.util.Duration;

public class Navigator extends StackPane {
	private int dir;
	private Polyline line;
	private StackPane background;

	/**
	 * 
	 * @param dir        indicate where the direction arrow point to. Less than 0
	 *                   for left and greater or equal to 0 for right.
	 * @param background
	 */
	Navigator(int dir, boolean transparent) {
		this.dir = dir;
		double width = 40;
		double[] pointsRight = { 0.0, 0.0, width / 2, width / 2, 0.0, width };
		double[] pointsLeft = { width / 2, 0.0, 0.0, width / 2, width / 2, width };
		line = dir < 0 ? new Polyline(pointsLeft) : new Polyline(pointsRight);
		line.setStroke(Color.WHITE);
		line.setOpacity(0);
		background = new StackPane();
		background.setOpacity(0.0);
		String backgroundColor = transparent ? "transparent" : "black";
		background.setStyle("-fx-background-color: " + backgroundColor);

		Timeline display = new Timeline();
		display.setCycleCount(1);
		display.setAutoReverse(false);
		final KeyValue kvd1 = new KeyValue(line.opacityProperty(), 1);
		final KeyValue kvd2 = new KeyValue(background.opacityProperty(), 0.75);
		final KeyFrame kfDwn = new KeyFrame(Duration.millis(200), kvd1, kvd2);
		display.getKeyFrames().add(kfDwn);

		Timeline hide = new Timeline();
		hide.setCycleCount(1);
		hide.setAutoReverse(false);
		final KeyValue kvh1 = new KeyValue(line.opacityProperty(), 0);
		final KeyValue kvh2 = new KeyValue(background.opacityProperty(), 0);
		final KeyFrame kfh = new KeyFrame(Duration.millis(200), kvh1, kvh2);
		hide.getKeyFrames().add(kfh);

		getChildren().addAll(background, line);
		setPrefWidth(40);
		setOnMouseEntered(e -> {
			hide.stop();
			display.play();
		});
		setOnMouseExited(e -> {
			display.stop();
			hide.play();
		});
		heightProperty().addListener(e -> {
			background.setPrefHeight(getHeight());
		});
		setCursor(Cursor.HAND);
		//setDisable(true);
	}

	public void setSize(double w) {// 1366, 40, 125, 250
		double width = w * 0.16;
		double height = w * 0.5;
		line.getPoints().clear();
		if (dir < 0)
			line.getPoints().addAll(width / 2, 0.0, 0.0, width / 2, width / 2, width);
		else
			line.getPoints().addAll(0.0, 0.0, width / 2, width / 2, 0.0, width);
		setMaxWidth(width);
		setPrefHeight(height);
	}

	public void moveTo(double x) {
		setTranslateX(x);
	}
}