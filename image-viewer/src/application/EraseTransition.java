package application;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

public class EraseTransition extends StackPane {

	private Canvas overlay, background;
	private GraphicsContext g, gb;
	private AnimationTimer timer;
	private boolean animationInProgress;
	private final Color backgroundColor = Color.rgb(51, 51, 51);
	private Image inImage;
	private Image outImage;
	private double inWidth;
	private double inHeight;
	private double outWidth;
	private double outHeight;
	private boolean erased;

	public EraseTransition() {
		overlay = new Canvas();
		background = new Canvas();
		g = overlay.getGraphicsContext2D();
		gb = background.getGraphicsContext2D();
		overlay.widthProperty().addListener(e -> {
			double w = overlay.getWidth();
			double h = overlay.getHeight();
			background.setWidth(w);
			background.setHeight(h);
			draw();
		});
		overlay.heightProperty().addListener(e -> {
			double w = overlay.getWidth();
			double h = overlay.getHeight();
			background.setWidth(w);
			background.setHeight(h);
			draw();
		});
		getChildren().addAll(background, overlay);
	}

	private void draw() {
		clear();
		drawImage(gb, inImage, inWidth, inHeight);
		if (!erased)
			drawImage(g, outImage, outWidth, outHeight);
	}

	private void clear() {
		g.save();
		g.translate(0, 0);
		g.setFill(backgroundColor);
		g.fillRect(0, 0, overlay.getWidth()+10, overlay.getHeight());
		g.restore();
		gb.save();
		gb.translate(0, 0);
		gb.setFill(backgroundColor);
		gb.fillRect(0, 0, background.getWidth()+10, background.getHeight());
		gb.restore();
	}

	public void setImages(Image inImage, double inWidth, double inHeight, Image outImage, double outWidth,
			double outHeight) {
		if (animationInProgress) {
			timer.stop();
			animationInProgress = false;
		}
		clear();
		erased = false;
		this.inImage = inImage;
		this.outImage = outImage;
		this.inWidth = inWidth;
		this.inHeight = inHeight;
		this.outWidth = outWidth;
		this.outHeight = outHeight;
		double width = Math.max(inWidth, outWidth);
		double height = Math.max(inHeight, outHeight);
		overlay.setWidth(width);
		overlay.setHeight(height);
		drawImage(gb, inImage, inWidth, inHeight);
		drawImage(g, outImage, outWidth, outHeight);
	}

	public void erase() {
		erased = true;
		timer = new AnimationTimer() {
			private int row = 0;
			private double dx = 0;
			private double dy = 0;
			private final int cell = 6;
			private double eraserWidth = overlay.getWidth() / cell;
			private double eraserHeight = overlay.getHeight() / cell;
			private double width = overlay.getWidth();

			@Override
			public void handle(long time) {
				for (int i = 0; i < row; i++) {
					double h = eraserHeight * (i + 1);
					g.clearRect(0, 0, width, h);
				}

				if (dx > width - eraserWidth || dx < 0) {
					row++;
					dy += eraserHeight;
				}
				if (row % 2 == 0) {
					g.clearRect(0, 0, dx, eraserHeight + dy);
					dx = dx + eraserWidth;
				} else {
					g.clearRect(dx + 1, dy, width, eraserHeight);
					dx = dx - eraserWidth;
				}
				if (row > cell) {
					timer.stop();
					animationInProgress = false;
				}
			}
		};
		timer.start();
		animationInProgress = true;
	}

	// iWidth means image width, iHeight means image height
	private void drawImage(GraphicsContext g, Image image, double iWidth, double iHeight) {
		if (image == null)
			return;
		g.save();
		g.translate(overlay.getWidth() / 2, overlay.getHeight() / 2);
		g.drawImage(image, -iWidth / 2, -iHeight / 2, iWidth, iHeight);
		g.restore();
	}

}