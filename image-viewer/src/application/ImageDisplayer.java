//package application;
//
//import java.util.LinkedList;
//
//import javafx.animation.AnimationTimer;
//import javafx.animation.FadeTransition;
//import javafx.scene.canvas.Canvas;
//import javafx.scene.canvas.GraphicsContext;
//import javafx.scene.image.Image;
//import javafx.scene.layout.Pane;
//import javafx.scene.paint.Color;
//import javafx.util.Duration;
//
//public class ImageDisplayer extends Pane {
//
//	private Canvas overlay, background;
//	private GraphicsContext g, gb;
//	private AnimationTimer timer;
//	private Effect effect;
//	private RandomEffect rE;
//	private boolean animationInProgress;
//	private final Color backgroundColor = Color.rgb(51, 51, 51);
//	private Image image;
//	private double width;
//	private double inWidth;
//	private double height;
//	private double inHeight;
//	private double outWidth;
//	private double outHeight;
//
//	public ImageDisplayer(double width, double height) {
//		this(null, width, height);
//	}
//
//	public ImageDisplayer(Image image, double width, double height) {
//		this.image = image;
//		overlay = new Canvas(width, height);
//		background = new Canvas(width, height);
//		g = overlay.getGraphicsContext2D();
//		gb = background.getGraphicsContext2D();
//		rE = new RandomEffect();
//		overlay.widthProperty().addListener(e -> {
//			double w = overlay.getWidth();
//			double h = overlay.getHeight();
//			background.setWidth(w);
//			background.setHeight(h);
//			draw();
//		});
//		overlay.heightProperty().addListener(e -> {
//			double w = overlay.getWidth();
//			double h = overlay.getHeight();
//			background.setWidth(w);
//			background.setHeight(h);
//			draw();
//		});
//		overlay.widthProperty().bind(widthProperty());
//		overlay.heightProperty().bind(heightProperty());
//		getChildren().addAll(background, overlay);
//		draw();
//	}
//
//	public void setTransitionEffect(int index) {
//		switch (index) {
//		case 0:
//			effect = Effect.CIRCLE_IN;
//			break;
//		case 1:
//			effect = Effect.CIRCLE_OUT;
//			break;
//		case 2:
//			effect = Effect.ERASE_1;
//			break;
//		case 3:
//			effect = Effect.ERASE_2;
//			break;
//		case 4:
//			effect = Effect.ERASE_3;
//			break;
//		case 5:
//			effect = Effect.FADE;
//			break;
//		case 6:
//			effect = Effect.FLIP;
//			break;
//		case 7:
//			effect = Effect.SLICE;
//			break;
//		case 8:
//			effect = Effect.SLIDE;
//			break;
//		case 9:
//			effect = Effect.SPIN_IN;
//			break;
//		case 10:
//			effect = Effect.SPIN_OUT;
//			break;
//		case 11:
//			effect = Effect.SQUARE_IN;
//			break;
//		case 12:
//			effect = Effect.SQUARE_OUT;
//			break;
//		default:
//			effect = Effect.STATIC;
//			break;
//		}
//	}
//
//	private void draw() {
//		clearAll();
//		if (image == null)
//			return;
//		double w = overlay.getWidth();
//		double h = overlay.getHeight();
//		height = overlay.getHeight();
//		width = w;
//		double aspectRatio = image.getWidth() / image.getHeight();
//		double w1 = height * aspectRatio;
//		double h1 = height;
//		g.save();
//		g.translate(w / 2, h / 2);
//		g.drawImage(image, -w1 / 2, -h1 / 2, w1, h1);
//		g.restore();
//	}
//
//	private void clearAll() {
//		double w = overlay.getWidth();
//		double h = overlay.getHeight();
//		g.save();
//		g.translate(0, 0);
//		g.setFill(backgroundColor);
//		g.fillRect(0, 0, w, h);
//		g.restore();
//		gb.save();
//		gb.translate(0, 0);
//		gb.setFill(backgroundColor);
//		gb.fillRect(0, 0, w, h);
//		gb.restore();
//	}
//
//	public void clear() {
//		clearAll();
//	}
//
//	public void change(Photo in, Photo out, boolean reverse) {
//		Image img = new Image("");
//		//img.ge
//		if (animationInProgress)
//			return;
//		setSize(in, out);
//		Image inImage = new Image("file:///" + "in.getImageUrl()", inWidth, inHeight, true, true);
//		Image outImage = new Image("file:///" + "out.getImageUrl()", outWidth, outHeight, true, true);
//		change(inImage, outImage, effect, reverse);
//	}
//
//	private void change(Image in, Image out, Effect effect, boolean reverse) {
//		this.image = in;
//		switch (effect) {
//		case CIRCLE_IN:
//			circleInEffect(in, out);
//			break;
//		case CIRCLE_OUT:
//			circleOutEffect(in, out);
//			break;
//		case ERASE_1:
//			erasureEffect(in, out);
//			break;
//		case ERASE_2:
//			randomEffect(in, out, 1);
//			break;
//		case ERASE_3:
//			randomEffect(in, out, 3);
//			break;
//		case FLIP:
//			flipEffect(in, out);
//			break;
//		case FADE:
//			fadeEffect(in, out);
//			break;
//		case SLICE:
//			sliceEffect(in, out);
//			break;
//		case SLIDE:
//			slideEffect(in, out, reverse);
//			break;
//		case SPIN_IN:
//			spinOutEffect(in, out);
//			break;
//		case SPIN_OUT:
//			spinInEffect(in, out);
//			break;
//		case SQUARE_IN:
//			squareInEffect(in, out);
//			break;
//		case SQUARE_OUT:
//			squareOutEffect(in, out);
//			break;
//		default:
//			staticEffect(in);
//			break;
//		}
//	}
//
//	public void slideOut(Image in, Image out) {
//		slideEffect(in, out, false);
//	}
//
//	public void slideIn(Image in, Image out) {
//		slideEffect(in, out, true);
//	}
//
//	private void circleOutEffect(Image in, Image out) {
//		circleEffect(in, out, true);
//	}
//
//	private void circleInEffect(Image in, Image out) {
//		circleEffect(in, out, false);
//	}
//
//	private void squareOutEffect(Image in, Image out) {
//		multipleEffect(in, out, false, true);
//	}
//
//	private void squareInEffect(Image in, Image out) {
//		multipleEffect(in, out, false, false);
//	}
//
//	private void spinOutEffect(Image in, Image out) {
//		multipleEffect(in, out, true, true);
//	}
//
//	private void spinInEffect(Image in, Image out) {
//		multipleEffect(in, out, true, false);
//
//	}
//
//	private void sliceEffect(Image in, Image out) {
//		randomEffect(in, out, 2);
//
//	}
//
//	private void randomEffect(Image in, Image out, int effect) {
//		rE.applyEffect(in, out, effect);
//	}
//
//	public void staticEffect(Photo photo) {
//		setSize(photo, photo);
//		Image inImage = new Image("file:///" + "photo.getImageUrl()", inWidth, inHeight, true, true);
//		staticEffect(inImage);
//	}
//
//	private void staticEffect(Image in) {
//		drawImage(g, in, inWidth, inHeight);
//		this.image = in;
//	}
//
//	private void slideEffect(Image in, Image out, boolean reverse) {
//		timer = new AnimationTimer() {
//			double dx = 0;
//
//			@Override
//			public void handle(long arg0) {
//				g.clearRect(0, 0, width, height);
//				double xOut = reverse ? (-outWidth + dx) / 2 : (-outWidth - dx) / 2;
//				double xIn = reverse ? (-inWidth + dx) / 2 - width : (-inWidth - dx) / 2 + width;
//				g.save();
//				g.translate(width / 2, height / 2);
//				g.drawImage(out, xOut, -outHeight / 2, outWidth, outHeight);
//				g.restore();
//
//				g.save();
//				g.translate(width / 2, height / 2);
//				g.drawImage(in, xIn, -inHeight / 2, inWidth, inHeight);
//				g.restore();
//				dx += (width * 0.125);
//				if (dx > width * 2) {
//					timer.stop();
//					animationInProgress = false;
//				}
//			}
//
//		};
//		timer.start();
//		animationInProgress = true;
//	}
//
//	private void erasureEffect(Image in, Image out) {
//		// draw outgoing image on the overlay
//		drawImage(g, out, outWidth, outHeight);
//		// draw incoming image on the background
//		drawImage(gb, in, inWidth, inHeight);
//		timer = new AnimationTimer() {
//			private int row = 0;
//			private double dx = 0;
//			private double dy = 0;
//			private final int cell = 6;
//			double eraserWidth = width / cell;
//			double eraserHeight = height / cell;
//			private double speed = 90;
//
//			@Override
//			public void handle(long time) {
//				for (int i = 0; i < row; i++) {
//					double h = eraserHeight * (i + 1);
//					g.clearRect(0, 0, width, h);
//				}
//
//				if (dx > width - eraserWidth || dx < 0) {
//					row++;
//					dy += eraserHeight;
//				}
//				if (row % 2 == 0) {
//					g.clearRect(0, 0, dx, eraserHeight + dy);
//					dx = dx + speed;
//				} else {
//					g.clearRect(dx + 1, dy, width, eraserHeight);
//					dx = dx - speed;
//				}
//				if (row > cell) {
//					timer.stop();
//					animationInProgress = false;
//				}
//			}
//		};
//		timer.start();
//		animationInProgress = true;
//	}
//
//	private void flipEffect(Image in, Image out) {
//		timer = new AnimationTimer() {
//			private int frame = 0;
//			private double scale = 1.0;
//
//			public void handle(long time) {
//				if (frame % 4 == 0)
//					scale -= 0.21;
//				g.clearRect(0, 0, width, height);
//				g.save();
//				g.translate(width / 2, height / 2);
//				g.scale(scale, 1);
//				if (scale >= 0) {
//					g.drawImage(out, -outWidth / 2, -outHeight / 2, outWidth, outHeight);
//				} else {
//					g.save();
//					g.scale(-1, 1);
//					g.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//					g.restore();
//				}
//				g.restore();
//				if (scale < -1) {
//					timer.stop();
//					g.clearRect(0, 0, width, height);
//					g.save();
//					g.translate(width / 2, height / 2);
//					g.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//					g.restore();
//					animationInProgress = false;
//				}
//				frame++;
//			}
//		};
//		timer.start();
//		animationInProgress = true;
//	}
//
//	private void fadeEffect(Image in, Image out) {
//		g.save();
//		g.translate(width / 2, height / 2);
//		g.drawImage(out, -outWidth / 2, -outHeight / 2, outWidth, outHeight);
//		g.restore();
//		gb.save();
//		gb.translate(width / 2, height / 2);
//		gb.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//		gb.restore();
//		FadeTransition fade = new FadeTransition(Duration.seconds(0.5), overlay);
//		fade.setFromValue(1);
//		fade.setToValue(0);
//		fade.setCycleCount(1);
//		fade.play();
//		fade.setOnFinished(e -> {
//			g.clearRect(0, 0, width, height);
//			overlay.setOpacity(1.0);
//		});
//	}
//
//	// Spin and square
//	private void multipleEffect(Image in, Image out, boolean spin, boolean reverse) {
//		if (reverse) {
//			gb.save();
//			gb.translate(width / 2, height / 2);
//			gb.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//			gb.restore();
//
//			g.save();
//			g.translate(width / 2, height / 2);
//			g.drawImage(out, -outWidth / 2, -outHeight / 2, outWidth, outHeight);
//			g.restore();
//			timer = new AnimationTimer() {
//				private double degree = 0;
//				private double dx = 0;
//				private double dy = 0;
//				private final double MAX = Math.max(outWidth, outHeight);
//
//				@Override
//				public void handle(long now) {
//					if (now % 20 == 0) {
//						g.clearRect(0, 0, width, height);
//						g.save();
//						g.translate(width / 2, height / 2);
//						if (spin) {
//							g.rotate(-degree);
//							degree += 15;
//						}
//						g.drawImage(out, (-outWidth + dx) / 2, (-outHeight + dy) / 2, outWidth - dx, outHeight - dy);
//						g.restore();
//						dx += outWidth * 0.03;
//						dy += outHeight * 0.03;
//						if (dx > MAX || dy > MAX) {
//							timer.stop();
//							animationInProgress = false;
//							g.clearRect(0, 0, width, height);
//						}
//					}
//				}
//			};
//			timer.start();
//			animationInProgress = true;
//		} else {
//			g.clearRect(0, 0, width, height);
//			gb.save();
//			gb.translate(width / 2, height / 2);
//			gb.drawImage(out, -outWidth / 2, -outHeight / 2, outWidth, outHeight);
//			gb.restore();
//
//			timer = new AnimationTimer() {
//				private double degree = 0;
//				private double dx = inWidth;
//				private double dy = inHeight;
//
//				@Override
//				public void handle(long now) {
//					if (now % 20 == 0) {
//						g.clearRect(0, 0, width, height);
//						g.save();
//						g.translate(width / 2, height / 2);
//						if (spin) {
//							g.rotate(degree);
//							degree += 15;
//						}
//						g.drawImage(in, (-inWidth + dx) / 2, (-inHeight + dy) / 2, inWidth - dx, inHeight - dy);
//						g.restore();
//						dx -= inWidth * 0.03;
//						dy -= inHeight * 0.03;
//						if (dx <= 0 || dy <= 0) {
//							timer.stop();
//							g.clearRect(0, 0, width, height);
//							gb.clearRect(0, 0, width, height);
//							g.save();
//							g.translate(width / 2, height / 2);
//							g.drawImage(in, (-inWidth) / 2, (-inHeight) / 2, inWidth, inHeight);
//							g.restore();
//							animationInProgress = false;
//						}
//					}
//				}
//			};
//			timer.start();
//			animationInProgress = true;
//		}
//	}
//
//	private void circleEffect(Image in, Image out, boolean reverse) {
//		timer = new AnimationTimer() {
//			private double size = reverse ? 15 : 1;
//
//			@Override
//			public void handle(long now) {
//				if (now % 5 == 0) {
//					g.clearRect(0, 0, width, height);
//					g.save();
//					g.translate(width / 2, height / 2);
//					if (reverse)
//						g.drawImage(out, -outWidth / 2, -outHeight / 2, outWidth, outHeight);
//					else
//						g.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//					g.restore();
//					g.save();
//					if (reverse)
//						size--;
//					else
//						size++;
//					double r = Math.min(width, height) * 2 / size;
//					double cx = width / 2;
//					double cy = height / 2;
//					g.setLineWidth(5);
//					g.beginPath();
//					g.moveTo(cx - r, cy);
//					g.arc(cx, cy, r, r, 180, 360);
//					g.clip();
//					g.translate(cx, cy);
//					if (reverse)
//						g.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//					else
//						g.drawImage(out, -outWidth / 2, -outHeight / 2, outWidth, outHeight);
//					g.restore();
//					boolean stopReverse = reverse && size == 0;
//					boolean stopNonReverse = !reverse && size == 15;
//					if (stopReverse || stopNonReverse) {
//						timer.stop();
//						animationInProgress = false;
//						g.clearRect(0, 0, width, height);
//						g.save();
//						g.translate(cx, cy);
//						if (reverse)
//							g.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//						else
//							g.drawImage(in, -inWidth / 2, -inHeight / 2, inWidth, inHeight);
//						g.restore();
//					}
//				}
//			}
//		};
//		timer.start();
//		animationInProgress = true;
//	}
//
//	// set the sizes of images to be drawn;
//	private void setSize(Photo in, Photo out) {
//		clearAll();
//		height = overlay.getHeight();
//		width = overlay.getWidth();
//		inWidth = height / 50;//in.getAspectRatio();
//		inHeight = height;
//		outWidth = height / 50;//out.getAspectRatio();
//		outHeight = height;
//	}
//
//	// iWidth means image width, iHeight means image height
//	private void drawImage(GraphicsContext g, Image image, double iWidth, double iHeight) {
//		g.save();
//		g.translate(width / 2, height / 2);
//		g.drawImage(image, -iWidth / 2, -iHeight / 2, iWidth, iHeight);
//		g.restore();
//	}
//
//	public enum Effect {
//		CIRCLE_IN, CIRCLE_OUT, ERASE_1, ERASE_2, ERASE_3, FADE, FLIP, SLICE, SLIDE, SPIN_IN, SPIN_OUT, SQUARE_IN, SQUARE_OUT, STATIC
//	}
//
//	public class RandomEffect {
//		private boolean[][] highlight;
//		private boolean[][] erased;
//		private LinkedList<Location> data;
//		private static final int DIAMOND_EFFECT = 1;
//		private static final int BAR_EFFECT = 2;
//		private static final int PARTICLE_EFFECT = 3;
//		private int selectedEffect = -1;
//		private int rows = 25;
//		private int cols = 25;
//
//		public RandomEffect() {
//			highlight = new boolean[rows][cols];
//			erased = new boolean[rows][cols];
//		}
//
//		private void doErase(int r, int c) {
//			doHighlight(r - 1, c);
//			doHighlight(r + 1, c);
//			doHighlight(r, c - 1);
//			doHighlight(r, c + 1);
//			erased[r][c] = true;
//			draw();
//		}
//
//		private Location remove() {
//			if (data.isEmpty())
//				return null;
//			switch (selectedEffect) {
//			case DIAMOND_EFFECT:
//				return data.remove();
//			case BAR_EFFECT:
//				return data.poll();
//			case PARTICLE_EFFECT:
//				int index = (int) (data.size() * Math.random());
//				return data.remove(index);
//			default:
//				return null;
//			}
//		}
//
//		private void doHighlight(int r, int c) {
//			if (r < 0 || r >= rows || c < 0 || c >= cols || highlight[r][c] == true)
//				return;
//			Location loc = new Location(r, c);
//			switch (selectedEffect) {
//			case PARTICLE_EFFECT:
//
//			case DIAMOND_EFFECT:
//				data.add(loc);
//				break;
//			case BAR_EFFECT:
//				data.push(loc);
//				break;
//			}
//			highlight[r][c] = true;
//		}
//
//		private void draw() {
//			double cellWidth = width / rows;
//			double cellHeight = height / cols;
//			g.save();
//			for (int r = 0; r < rows; r++) {
//				for (int c = 0; c < cols; c++) {
//					if (this.erased[r][c]) {
//						g.clearRect(cellWidth * r, cellHeight * c, cellWidth, cellHeight);
//					}
//				}
//			}
//			g.restore();
//		}
//
//		public void applyEffect(Image in, Image out, int effectType) {
//			drawImage(gb, in, inWidth, inHeight);
//			drawImage(g, out, outWidth, outHeight);
//			selectedEffect = effectType;
//			for (int r = 0; r < rows; r++) {
//				for (int c = 0; c < cols; c++) {
//					this.erased[r][c] = false;
//					this.highlight[r][c] = false;
//				}
//			}
//			data = new LinkedList<>();
//			switch (effectType) {
//			case DIAMOND_EFFECT:
//				doHighlight(12, 12);
//				break;
//			case BAR_EFFECT:
//				doHighlight(0, 0);
//				break;
//			case PARTICLE_EFFECT:
//				int r = (int) (Math.random() * rows);
//				int c = (int) (Math.random() * cols);
//				doHighlight(r, c);
//				break;
//			}
//			timer = new AnimationTimer() {
//				public void handle(long time) {
//					int spd = 0;
//					while (spd <= 12) {
//						effects();
//						spd++;
//					}
//				}
//			};
//			timer.start();
//			animationInProgress = true;
//		}
//
//		private void effects() {
//			Location loc = remove();
//			if (loc == null) {
//				g.clearRect(0, 0, width, height);
//				overlay.setOpacity(1);
//				timer.stop();
//				animationInProgress = false;
//			} else {
//				doErase(loc.row, loc.col);
//			}
//		}
//
//		private class Location {
//			int row;
//			int col;
//
//			public Location(int r, int c) {
//				row = r;
//				col = c;
//			}
//		}
//	}
//}