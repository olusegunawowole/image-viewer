package application;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SlideshowPlayer extends Stage {
	// Custom classes
	private PhotoGallery gallery;
	private Displayer imageDisplayer;
	private ComboBox<String> transitionDelayComboBox;
	private ComboBox<String> transitionTypeComboBox;
	private StatusBar statusBar;

	// Panes
	private StackPane rootPane;
	private BorderPane controlPane;
	private VBox centerControlPane;
	private HBox topControlPane;
	private HBox tapePane;

	private AnimationTimer countdownTimer;
	private AnimationTimer timer;

	private boolean loop;
	private boolean pause = true;
	private boolean reverse;
	private boolean showControl;

	// int/Integer
	private IntegerProperty selectedIndexProperty;
	private int countdown;
	private int size;
	private final int SELECT_FIRST = 0;
	private final int SELECT_PREVIOUS = 1;
	private final int PLAY = 2;
	private final int SELECT_NEXT = 3;
	private final int SELECT_LAST = 4;

	private String[] transitionDelayInterval = new String[] { "3 seconds", "5 seconds", "10 seconds", "15 seconds",
			"20 seconds" };

	public SlideshowPlayer(PhotoGallery gallery) {
		this.gallery = gallery;
		size = gallery.getUrls().size();
		selectedIndexProperty = new SimpleIntegerProperty(-1);
		init();
		selectedIndexProperty.addListener(e -> {
			resetTapeButtons();
			select();
			statusBar.setStatusBar();
		});
		selectedIndexProperty.set(gallery.getSelectedIndex());
		resetTapeButtons();
		statusBar.setStatusBar();
		timer = new AnimationTimer() {
			private int frame;

			@Override
			public void handle(long arg0) {
				if (isTimeToChange(frame)) {
					if (size < 2 || pause) {
						timer.stop();
						((TapeButton) tapePane.getChildren().get(PLAY)).setSecondFunction(true);
					}
					int index = selectedIndexProperty.get();
					if (loop && index >= size - 1) {
						selectedIndexProperty.set(0);
					} else if (!loop && index >= size - 1) {
						timer.stop();
						showControlPane();
						countdown = 600;
						pause = true;
						((TapeButton) tapePane.getChildren().get(PLAY)).setSecondFunction(true);
					} else {
						selectedIndexProperty.set(index + 1);
					}
				}
				frame++;
			}
		};
	}

	public void exit() {
		timer.stop();
		Stage stage = (Stage) getScene().getWindow();
		stage.close();
		gallery.exitSlideshow(selectedIndexProperty.get());
	}

	// private Implementation
	private void init() {
		statusBar = new StatusBar();
		// Control layer-Top layer
		// Controls
		tapePane = new HBox(10);
		tapePane.setAlignment(Pos.CENTER);
		tapePane.setOnMouseEntered(e -> showControlPane());
		tapePane.setOnMouseMoved(e -> showControlPane());
		tapePane.setOnMouseClicked(e -> showControlPane());

		for (int i = 0; i < 5; i++) {
			String filePath = "file:///" + System.getProperty("user.dir") + "\\src\\resource\\icons\\control";
			String fileName = filePath + i + ".png";
			TapeButton tButton = new TapeButton(fileName);
			int action = i;
			tButton.setOnMouseClicked(e -> {
				doAction(action);
				((TapeButton) tapePane.getChildren().get(PLAY)).setSecondFunction(pause);
			});
			if (i == 2) {
				fileName = filePath + 5 + ".png";
				tButton.setSecondFuncionImage(fileName);
			}
			tapePane.getChildren().add(tButton);
		}
		resetTapeButtons();
		Label exitText = new Label("Click here to exit");
		exitText.setStyle("-fx-text-fill: #FFFFFF");
		exitText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
		exitText.setOnMouseEntered(e -> {
			exitText.setStyle("-fx-underline: true; -fx-text-fill: #FFFFFF");
		});
		exitText.setOnMouseExited(e -> {
			exitText.setStyle("-fx-underline: false; -fx-text-fill: #FFFFFF");
		});
		exitText.setCursor(Cursor.HAND);

		exitText.setOnMousePressed(e -> {
			exitText.setOpacity(0.5);
		});

		exitText.setOnMouseReleased(e -> {
			exitText.setOpacity(1.0);
		});

		exitText.setOnMouseClicked(e -> {
			exit();
		});
		StackPane textPane = new StackPane(exitText);
		centerControlPane = new VBox(10, tapePane, textPane);
		centerControlPane.setAlignment(Pos.CENTER);

		// Top control
		transitionTypeComboBox = new ComboBox<String>(
				FXCollections.observableArrayList(Displayer.getTransitionTypes()));
		transitionTypeComboBox.setValue(gallery.getSelectedTransitionType());
		transitionTypeComboBox.setPrefWidth(175);
		transitionTypeComboBox.setId("gallery");
		transitionTypeComboBox.setCursor(Cursor.HAND);
		transitionTypeComboBox.setOnHidden(e -> {
			String selectedItem = transitionTypeComboBox.getSelectionModel().getSelectedItem();
			if (selectedItem != null) {
				imageDisplayer.setTransitionType(selectedItem);
				gallery.selectTransitionType(selectedItem);
			}
		});

		transitionDelayComboBox = new ComboBox<String>(FXCollections.observableArrayList(transitionDelayInterval));
		transitionDelayComboBox.getSelectionModel().select(1);
		transitionDelayComboBox.setPrefWidth(175);
		transitionDelayComboBox.setId("gallery");
		transitionDelayComboBox.setCursor(Cursor.HAND);

		StackPane repeatBtn = createRepeatButton();
		StackPane fullScreenBtn = fullScreenButton();
		topControlPane = new HBox(5, fullScreenBtn, repeatBtn, setComboBox(transitionTypeComboBox, "Transition Type"),
				setComboBox(transitionDelayComboBox, "Transition Delay"));
		topControlPane.setAlignment(Pos.BOTTOM_CENTER);
		topControlPane.setPadding(new Insets(5));

		controlPane = new BorderPane();
		controlPane.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7)");
		controlPane.setTop(topControlPane);
		controlPane.setCenter(centerControlPane);
		controlPane.setBottom(statusBar);
		controlPane.setOnMouseEntered(e -> showControlPane());
		controlPane.setOnMouseMoved(e -> showControlPane());

		// Display layer - beneath layer
		imageDisplayer = new Displayer();

		Rectangle2D rect = Screen.getPrimary().getVisualBounds();
		double height = rect.getHeight();
		double width = rect.getWidth();
		rootPane = new StackPane();
		rootPane.setPrefHeight(height - 40);
		rootPane.setPrefWidth(width);

		imageDisplayer.setMaxHeight(height - 40);
		imageDisplayer.setTransitionType(gallery.getSelectedTransitionType());

		// All together
		rootPane.setStyle("-fx-background-color: rgb(51, 51, 51)");
		rootPane.getChildren().addAll(imageDisplayer, controlPane);
		rootPane.widthProperty().addListener(e -> {
			statusBar.setPrefWidth(rootPane.getWidth());
		});

		Scene scene = new Scene(rootPane);
		scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
		setScene(scene);
		sizeToScene();
		initModality(Modality.APPLICATION_MODAL);
		setResizable(true);
		setTitle("Photo Gallery - Slideshow");
		show();
		setFullScreen(true);
	}

	private VBox setComboBox(ComboBox<String> comboBox, String title) {
		Label label = new Label(title);
		label.setStyle("-fx-text-fill: #FFFFFF");
		label.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
		VBox root = new VBox(label, comboBox);
		VBox.setMargin(label, new Insets(0, 0, 2, 2));
		return root;
	}

	private void doAction(int action) {

		switch (action) {
		case SELECT_FIRST:
			timer.stop();
			pause = true;
			reverse = true;
			selectedIndexProperty.set(0);
			break;
		case SELECT_PREVIOUS:
			if (selectedIndexProperty.get() > 0) {
				timer.stop();
				pause = true;
				reverse = true;
				int index = selectedIndexProperty.get();
				selectedIndexProperty.set(index - 1);
			}
			break;
		case PLAY:
			play();
			break;
		case SELECT_NEXT:
			if (selectedIndexProperty.get() < size - 1) {
				timer.stop();
				pause = true;
				reverse = false;
				int index = selectedIndexProperty.get();
				selectedIndexProperty.set(index + 1);
			}
			break;
		case SELECT_LAST:
			if (size != 0) {
				timer.stop();
				pause = true;
				reverse = false;
				selectedIndexProperty.set(size - 1);
			}
			break;
		}
	}

	private void select() {
		int index = selectedIndexProperty.get();
		if (index < 0 || index > size - 1)
			return;
		String url = gallery.getUrls().get(index);
		int direction = reverse ? 1 : -1;
		imageDisplayer.changeTo(url, direction);
	}

	private void resetTapeButtons() {
		int index = selectedIndexProperty.get();
		boolean disable = size == 0 || index < 1;
		tapePane.getChildren().get(SELECT_FIRST).setDisable(disable);
		tapePane.getChildren().get(SELECT_PREVIOUS).setDisable(disable);
		disable = size == 0 || index >= size - 1;
		tapePane.getChildren().get(SELECT_NEXT).setDisable(disable);
		tapePane.getChildren().get(SELECT_LAST).setDisable(disable);
		tapePane.getChildren().get(PLAY).setDisable(size == 0);
	}

	private void play() {
		reverse = false;
		if (selectedIndexProperty.get() >= size - 1)
			selectedIndexProperty.set(0);
		if (pause)
			timer.start();
		else
			timer.stop();
		pause = !pause;
	}

	private void showControlPane() {
		countdown = 3;
		if (showControl)
			return;
		showControl = true;
		rootPane.setCursor(Cursor.DEFAULT);
		controlPane.setTop(topControlPane);
		controlPane.setCenter(centerControlPane);
		controlPane.setBottom(statusBar);
		FadeTransition fade = new FadeTransition(Duration.seconds(0.25), controlPane);
		fade.setFromValue(0);
		fade.setToValue(1);
		fade.setCycleCount(1);
		fade.play();
		fade.setOnFinished(e -> {
			countdownTimer = new AnimationTimer() {
				private int frame = 0;

				@Override
				public void handle(long time) {
					if (frame % 60 == 0) {
						countdown--;
					}
					if (countdown < 1) {
						countdownTimer.stop();
						hideControlPane();
					}
					frame++;
				}
			};
			countdownTimer.start();
		});
	}

	private void hideControlPane() {
		if (transitionDelayComboBox.isShowing())
			transitionDelayComboBox.hide();
		if (transitionTypeComboBox.isShowing())
			transitionTypeComboBox.hide();
		FadeTransition fade = new FadeTransition(Duration.seconds(0.5), controlPane);
		fade.setFromValue(1);
		fade.setToValue(0);
		fade.setCycleCount(1);
		fade.play();
		fade.setOnFinished(e -> {
			showControl = false;
			rootPane.setCursor(Cursor.NONE);
			controlPane.setTop(null);
			controlPane.setCenter(null);
			controlPane.setBottom(null);
		});
	}

	private StackPane createRepeatButton() {
		StackPane root = new StackPane();
		double width = 150;
		Label label = new Label("Repeat");
		label.setStyle(getLabelStyle(!loop));
		root.setStyle(getButtonStyle(loop));
		root.getChildren().add(label);
		root.setCursor(Cursor.HAND);
		root.setPrefWidth(width);
		root.setMaxWidth(width);
		root.setMaxHeight(33);
		root.setOnMouseClicked(e -> {
			loop = !loop;
			label.setStyle(getLabelStyle(!loop));
			root.setStyle(getButtonStyle(loop));
		});
		return root;
	}

	private StackPane fullScreenButton() {
		StackPane root = new StackPane();
		double width = 150;
		Label label = new Label("Full Screen");
		label.setStyle(getLabelStyle(false));
		root.setStyle(getButtonStyle(true));
		root.getChildren().add(label);
		root.setCursor(Cursor.HAND);
		root.setPrefWidth(width);
		root.setMaxWidth(width);
		root.setMaxHeight(33);
		root.setOnMouseClicked(e -> {
			setFullScreen(!isFullScreen());
			root.setStyle(getButtonStyle(isFullScreen()));
			label.setStyle(getLabelStyle(!isFullScreen()));
			select();
		});
		fullScreenProperty().addListener((obj, oVal, nVal) -> {
			if (!nVal) {
				root.setStyle(getButtonStyle(false));
				label.setStyle(getLabelStyle(true));
				select();
			}
		});
		return root;
	}

	private String getLabelStyle(boolean whiteFont) {
		if (whiteFont) {
			return "-fx-text-fill: #FFFFFF";
		}
		return "-fx-text-fill: #000000";
	}

	private String getButtonStyle(boolean selected) {
		if (selected)
			return "-fx-background-color: #FFFFFF; -fx-border-width: 1px; -fx-border-color: #FFFFFF";
		return "-fx-background-color: transparent; -fx-border-width: 1px; -fx-border-color: #FFFFFF";
	}

	private boolean isTimeToChange(int value) {
		int index = transitionDelayComboBox.getSelectionModel().getSelectedIndex();
		final int second = 60;
		switch (index) {
		case 0:
			return value % (3 * second) == 0; // 3 seconds
		case 1:
			return value % (5 * second) == 0; // 5 seconds
		case 2:
			return value % (10 * second) == 0; // 10 seconds
		case 3:
			return value % (15 * second) == 0; // 15 seconds
		case 4:
			return value % (20 * second) == 0; // 20 seconds
		default:
			return false;
		}
	}

	private class StatusBar extends StackPane {
		private StackPane bar;

		public StatusBar() {
			double width = 150;
			double height = width * 0.6667;
			double offset = width * 0.1;
			ImageView iv = new ImageView();
			iv.setFitWidth(width);
			iv.setFitHeight(height);
			StackPane imagePane = new StackPane();
			imagePane.getChildren().add(iv);
			imagePane.setManaged(false);
			imagePane.setTranslateY(-width * 0.3333);
			bar = new StackPane();
			bar.setStyle("-fx-background-color: red");
			bar.setMaxWidth(80);
			setPrefHeight(3);
			setStyle("-fx-background-color: lightgrey");
			setAlignment(Pos.TOP_LEFT);
			getChildren().addAll(bar);
			setOnMouseMoved(e -> {
				double x = e.getX();
				if (x < width * 0.4)
					imagePane.setTranslateX(width * 0.5);
				else if (getWidth() - x < width * 0.6)
					imagePane.setTranslateX(getWidth() - width * 0.5);
				else
					imagePane.setTranslateX(x + offset);
				int index = (int) Math.floor(x / getWidth() * Double.valueOf(size));
				String url = "file:///" + gallery.getUrls().get(index);
				iv.setImage(new Image(url));
			});
			setOnMouseExited(e -> {
				getChildren().remove(imagePane);
			});
			setOnMouseEntered(e -> {
				getChildren().add(imagePane);
			});
			setOnMouseClicked(e -> {
				double x = e.getX();
				int index = (int) Math.floor(x / getWidth() * Double.valueOf(size));
				timer.stop();
				pause = true;
				((TapeButton) tapePane.getChildren().get(PLAY)).setSecondFunction(true);
				reverse = selectedIndexProperty.get() < index;
				selectedIndexProperty.set(index);
			});
		}

		private void setStatusBar() {
			double size = Double.valueOf(SlideshowPlayer.this.size);
			double index = selectedIndexProperty.get() + 1;
			if (size == 0 || index < 0) {
				bar.setMaxWidth(0);
				return;
			}
			double w = index / size * getWidth();
			bar.setMaxWidth(w);
		}
	}

	private class TapeButton extends StackPane {
		private final String style = "-fx-background-color: transparent; -fx-border-width: 1; -fx-border-color: transparent";
		private final String hoverStyle = "-fx-background-color: transparent; -fx-border-width: 1; -fx-border-color: white";
		private ImageView iv;
		private Image image1; // Original image
		private Image image2; // second function image

		public TapeButton(String imageFileName) {
			image1 = new Image(imageFileName);
			iv = new ImageView(image1);
			setMaxSize(75.0, 55.0);
			setStyle(style);
			setCursor(Cursor.HAND);
			getChildren().add(iv);

			setOnMouseEntered(e -> {
				setStyle(hoverStyle);
			});
			setOnMouseExited(e -> {
				setStyle(style);
			});

			setOnMousePressed(e -> {
				setOpacity(0.5);
			});

			setOnMouseReleased(e -> {
				setOpacity(1.0);
			});
			disableProperty().addListener((obj, oldVal, newVal) -> {
				if (newVal) {
					setOpacity(0.2);
				} else {
					setOpacity(1);
				}
			});
		}

		private void setSecondFuncionImage(String imageFileName) {
			image2 = new Image(imageFileName);
		}

		private void setSecondFunction(boolean value) {
			if (image2 == null)
				return;
			if (value)
				iv.setImage(image1);
			else
				iv.setImage(image2);
		}
	}
}
