package application;

import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class Thumbnail extends StackPane {
	private ImageView iv;
	private boolean selected;
	private int index;
	private double imageAspectRatio;
	private Image image;

	public Thumbnail(String url, int index) {
		this(url, index, 197.5, 131.4);
	}

	public Thumbnail(String url, int index, double width, double height) {
		this.index = index;
		String filePath = "file:///" + url;
		image = new Image(filePath);
		imageAspectRatio = image.getWidth() / image.getHeight();
		double computedHeight;
		double computedWidth;

		if (imageAspectRatio < 1) {
			computedHeight = Math.min(height - 4, image.getHeight());
			computedWidth = (imageAspectRatio * computedHeight) - 4;
		} else if (imageAspectRatio >= 1 && imageAspectRatio <= 1.5) {
			computedWidth = height - 4;
			computedHeight = height - 4;
		} else {
			if (image.getWidth() < width - 4 && image.getHeight() < height - 4) {
				computedWidth = image.getWidth() - 4;
				computedHeight = image.getHeight() - 4;
			} else {
				computedWidth = Math.min(width - 4, image.getWidth());
				computedHeight = (1 / imageAspectRatio * computedWidth) - 4;
			}
		}
		iv = new ImageView(image);
		iv.setFitWidth(computedWidth);
		iv.setFitHeight(computedHeight);
		getChildren().add(iv);
		setStyle("-fx-border-width: 2px; -fx-border-color: darkgray");
		setPadding(new Insets(2));
		setMaxSize(width + 4, height + 4);
		setMinSize(width + 4, height + 4);
		setCursor(Cursor.HAND);
		setOnMouseEntered(e -> {
			if (selected)
				return;
			setStyle("-fx-border-width: 2px; -fx-border-color: orange");
		});
		setOnMouseExited(e -> {
			if (selected)
				return;
			setStyle("-fx-border-width: 2px; -fx-border-color: darkgray");
		});
	}

	public void setSize(double w, double h) {
		iv.setFitWidth(w - 4);
		iv.setFitHeight(h - 4);
		setMaxSize(w + 4, h + 4);
		setMinSize(w + 4, h + 4);
	}

	public void setSelect(boolean value) {
		selected = value;
		if (selected) {
			setStyle("-fx-border-width: 2px; -fx-border-color: lightgreen");
		} else {
			setStyle("-fx-border-width: 2px; -fx-border-color: darkgray");
		}
	}

	public void setSelect(int selectedIndex) {
		boolean value = index == selectedIndex;
		setSelect(value);
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		this.index = index;
	}

	public Image getImage() {
		return image;
	}

	public double getImageAspectRatio() {
		return imageAspectRatio;
	}
}