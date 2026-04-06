package application;

import java.util.Arrays;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class Displayer extends StackPane {
	private static final String[] TRANSITION_TYPES = new String[] { "Erase", "Fade", "Flip", "Scale", "Slide",
			"Static" };

	private EraseTransition eraseTransition = new EraseTransition();
	private ImageView currentImagevView;
	private String transitionType = "static";

	public Displayer() {
	}

	public String getTransitionType() {
		return transitionType;
	}

	public void setTransitionType(String transitionType) {
		if (transitionType != null)
			this.transitionType = transitionType;
	}

	// direction < 0 for left and > 0 for right. 0 has no effect.
	public void changeTo(String filePath, int direction) {
		if (filePath == null) {
			return;
		}

		Image image = new Image("file:///" + filePath);
		double aspectRatio = image.getWidth() / image.getHeight();
		double height = Math.min(getMaxHeight(), image.getHeight());
		double width = aspectRatio * height;
		ImageView iv = new ImageView(image);
		iv.setFitWidth(width);
		iv.setFitHeight(height);
		if (currentImagevView == null || direction == 0) {
			getChildren().setAll(iv);
			currentImagevView = iv;
			return;
		}

		switch (transitionType.toLowerCase()) {
		case "slide":
			slide(iv, direction);
			break;
		case "flip":
			flip(iv);
			break;
		case "fade":
			fade(iv);
			break;
		case "scale":
			scale(iv);
			break;
		case "erase":
			erase(image, width, height);
			break;
		default:
			getChildren().setAll(iv);
			break;
		}
		currentImagevView = iv;
	}

	private void erase(Image image, double width, double height) {
		getChildren().setAll(eraseTransition);
		eraseTransition.setImages(image, width, height, currentImagevView.getImage(), currentImagevView.getFitWidth(),
				currentImagevView.getFitHeight());
		eraseTransition.erase();
	}

	private void scale(ImageView imageView) {
		StackPane outPane = new StackPane(currentImagevView);
		StackPane inPane = new StackPane(imageView);
		getChildren().setAll(inPane, outPane);

		ScaleTransition st = new ScaleTransition(Duration.millis(2000), outPane);
		st.setFromX(1);
		st.setToX(0);
		st.setFromY(1);
		st.setToY(0);

		ScaleTransition st2 = new ScaleTransition(Duration.millis(2000), inPane);
		st2.setFromX(0);
		st2.setToX(1);
		st2.setFromY(0);
		st2.setToY(1);
		ParallelTransition parallelTransition = new ParallelTransition(st, st2);
		parallelTransition.play();
	}

	private void fade(ImageView imageView) {
		StackPane outPane = new StackPane(currentImagevView);
		StackPane inPane = new StackPane(imageView);
		getChildren().setAll(inPane, outPane);

		FadeTransition fadeOut = new FadeTransition(Duration.millis(1000), outPane);
		fadeOut.setFromValue(1.0);
		fadeOut.setToValue(0.0);

		FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), inPane);
		fadeIn.setFromValue(0.0);
		fadeIn.setToValue(1.0);

		ParallelTransition parallelTransition = new ParallelTransition(fadeOut, fadeIn);
		parallelTransition.play();
	}

	private void flip(ImageView imageView) {
		StackPane pane = new StackPane(currentImagevView);
		getChildren().setAll(pane);
		RotateTransition rotator = new RotateTransition(Duration.millis(250), pane);
		rotator.setAxis(Rotate.Y_AXIS);
		rotator.setFromAngle(0);
		rotator.setToAngle(90);
		rotator.setInterpolator(Interpolator.EASE_IN);

		rotator.setOnFinished(e -> {
			RotateTransition rotator2 = new RotateTransition(Duration.millis(250), pane);
			rotator2.setAxis(Rotate.Y_AXIS);
			rotator2.setFromAngle(270);
			rotator2.setToAngle(360);
			rotator2.setInterpolator(Interpolator.EASE_IN);
			rotator2.play();
			pane.getChildren().setAll(imageView);
		});
		rotator.play();
	}

	private void slide(ImageView imageView, int direction) {
		StackPane inPane = new StackPane(currentImagevView);
		StackPane outPane = new StackPane(imageView);
		getChildren().setAll(inPane, outPane);
		if (direction > 0) {
			slideRight(inPane, outPane);
		} else {
			slideLeft(inPane, outPane);
		}
	}

	public void slideRight(Pane page1, Pane page2) {
		double w = getWidth();
		double h = getHeight();

		Rectangle clipRect = new Rectangle();
		clipRect.setWidth(w);
		clipRect.setHeight(h);
		clipRect.translateXProperty().set(0);
		page1.setClip(clipRect);
		page1.translateXProperty().set(0);

		Rectangle clipRect2 = new Rectangle();
		clipRect2.setWidth(0);
		clipRect2.setHeight(h);
		clipRect2.translateXProperty().set(w);
		page2.setClip(clipRect2);
		page2.translateXProperty().set(-w);

		KeyValue kv1 = new KeyValue(clipRect.widthProperty(), 0);
		KeyValue kv2 = new KeyValue(page1.translateXProperty(), w);
		KeyValue kv3 = new KeyValue(clipRect2.translateXProperty(), 0);
		KeyValue kv4 = new KeyValue(clipRect2.widthProperty(), w);
		KeyValue kv5 = new KeyValue(page2.translateXProperty(), 0);
		KeyFrame kf = new KeyFrame(Duration.seconds(0.25), kv1, kv2, kv3, kv4, kv5);
		Timeline timeline = new Timeline(kf);
		timeline.play();

	}

	public void slideLeft(Pane page1, Pane page2) {
		double w = getWidth();
		double h = getHeight();
		Rectangle clipRect = new Rectangle();
		clipRect.setWidth(w);
		clipRect.setHeight(h);
		clipRect.translateXProperty().set(0);
		page1.setClip(clipRect);
		page1.translateXProperty().set(0);

		Rectangle clipRect2 = new Rectangle();
		clipRect2.setWidth(0);
		clipRect2.setHeight(h);
		clipRect2.translateXProperty().set(0);
		page2.setClip(clipRect2);
		page2.translateXProperty().set(w);

		KeyValue kv1 = new KeyValue(clipRect.translateXProperty(), w);
		KeyValue kv2 = new KeyValue(page1.translateXProperty(), -w);
		KeyValue kv3 = new KeyValue(clipRect2.widthProperty(), w);
		KeyValue kv4 = new KeyValue(page2.translateXProperty(), 0);
		KeyFrame kf = new KeyFrame(Duration.seconds(0.25), kv1, kv2, kv3, kv4);
		Timeline timeline = new Timeline(kf);
		timeline.play();
	}

	public static String[] getTransitionTypes() {
		return Arrays.copyOf(TRANSITION_TYPES, TRANSITION_TYPES.length);
	}
}
