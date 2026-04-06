package application;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import com.sun.javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;

@SuppressWarnings("restriction")
public class PhotoGallery extends BorderPane {

	// Navigators
	private Navigator leftNavTop;
	private Navigator rightNavTop;
	private Navigator leftNavButtom;
	private Navigator rightNavButtom;

	// Panes
	private StackPane topPane, framePane;
	private HBox bottomPane;
	private Displayer displayer;

	private IntegerProperty selectedIndexProperty;
	private IntegerProperty frameIndexProperty;
	private static final int THUMBNAILS_PER_FRAME = 9;
	private static final File STATE_FILE = new File(System.getProperty("user.dir") + "\\src\\resource\\state_file.txt");

	private List<String> urls;
	private List<Thumbnail> thumbnails;

	private File selectedFile;

	private ComboBox<String> photoComboBox;
	private ComboBox<String> transitionComboBox;

	private CustomButton openButton;
	private CustomButton newWindowButton;
	private CustomButton slideshowButton;

	private FrameSet frameSet;

	public PhotoGallery() {
		selectedIndexProperty = new SimpleIntegerProperty(-1);
		selectedIndexProperty.addListener((e) -> {
			int index = selectedIndexProperty.get();
			leftNavTop.setDisable(index <= 0 || urls.isEmpty());
			rightNavTop.setDisable(index >= urls.size() - 1 || urls.isEmpty());
			if (index > 0 && index < photoComboBox.getItems().size()) {
				photoComboBox.getSelectionModel().select(index);
			}
			newWindowButton.setDisable(index < 0 || urls.isEmpty());
			slideshowButton.setDisable(urls.isEmpty());
		});
		frameIndexProperty = new SimpleIntegerProperty(-1);
		frameIndexProperty.addListener((e) -> {
			int index = frameIndexProperty.get();
			leftNavButtom.setDisable(index <= 0 || urls.isEmpty());
			rightNavButtom.setDisable(index >= Math.floor(urls.size() / THUMBNAILS_PER_FRAME) || urls.isEmpty());
		});

		if (selectedFile != null) {
			urls = getImageUrls(selectedFile.getAbsolutePath());
		} else {
			urls = new ArrayList<>();
		}
		thumbnails = new ArrayList<>();

		frameSet = new FrameSet();
		configureTopLayer();
		configureMiddleLayer();
		configureBottomLayer();
		setStyle("-fx-background-color: rgb(51, 51, 51)");
		setPadding(new Insets(5, 5, 0, 5));
		setMargin(displayer, new Insets(5, 0, 5, 0));
		setMinWidth(800);
		setMinHeight(400);
		widthProperty().addListener(e -> {
			displayer.setMaxHeight(getHeight() * 0.78);
		});
		heightProperty().addListener(e -> {
			displayer.setMaxHeight(getHeight() * 0.78);
		});
		Rectangle2D rect = Screen.getPrimary().getVisualBounds();
		double height = rect.getHeight();
		double width = rect.getWidth();
		setPrefHeight(height - 40);
		setPrefWidth(width);

		displayer.setMaxHeight((height - 40) * 0.78);
		displayer.setPrefHeight((height - 40) * 0.78);
		load();
	}

	private void configureTopLayer() {
		// Buttons
		openButton = new CustomButton("Open");
		newWindowButton = new CustomButton("View in new window");
		slideshowButton = new CustomButton("Slide Show");

		transitionComboBox = new ComboBox<String>(FXCollections.observableArrayList(Displayer.getTransitionTypes()));
		transitionComboBox.getSelectionModel().select("Static");
		transitionComboBox.setPrefWidth(150);
		transitionComboBox.setMinWidth(150);
		transitionComboBox.setMaxHeight(25);

		photoComboBox = new ComboBox<String>();
		photoComboBox.setPrefHeight(25);
		photoComboBox.setMaxHeight(25);
		photoComboBox.setMinWidth(150);
		photoComboBox.setOnShowing(e -> {
			// This cast uses internal API (com.sun.javafx.*), which is implementation
			// specific
			ComboBoxListViewSkin<?> skin = (ComboBoxListViewSkin<?>) photoComboBox.getSkin();

			// The popup content is the ListView instance
			ListView<?> list = (ListView<?>) skin.getPopupContent();

			// Scroll the list view to the currently selected index
			int selectedIndex = photoComboBox.getSelectionModel().getSelectedIndex();
			if (selectedIndex >= 0) {
				list.scrollTo(selectedIndex);
			}
		});

		HBox buttonPane = new HBox(5, openButton, newWindowButton, slideshowButton, setComboBox(photoComboBox, "Photo"),
				setComboBox(transitionComboBox, "Transition Type"));
		buttonPane.setAlignment(Pos.BOTTOM_CENTER);
		topPane = new StackPane();

		topPane.getChildren().add(buttonPane);
		setTop(topPane);

		///////////// Actions//////////////////
		openButton.setOnMouseClicked(e -> open());
		newWindowButton.setOnMouseClicked(e -> viewPhotoInNewWindow());
		slideshowButton.setOnMouseClicked(e -> new SlideshowPlayer(this));

		transitionComboBox.setOnHidden(e -> {
			String selectedItem = transitionComboBox.getSelectionModel().getSelectedItem();
			if (selectedItem != null) {
				displayer.setTransitionType(selectedItem);
			}
		});

		photoComboBox.setOnHidden(e -> {
			int selectedIndex = photoComboBox.getSelectionModel().getSelectedIndex();
			if (selectedIndex > -1 && selectedIndex != selectedIndexProperty.get()) {
				selectImage(selectedIndex);
			}
		});
	}

	private void configureMiddleLayer() {
		// Center Pane
		displayer = new Displayer();
		setCenter(displayer);
		// Left and Right Navigators
		rightNavTop = new Navigator(0, true);
		rightNavTop.setPrefHeight(125);
		rightNavTop.moveTo(5);
		setRight(rightNavTop);
		leftNavTop = new Navigator(-1, true);
		leftNavTop.setPrefHeight(125);
		leftNavTop.moveTo(-5);
		setLeft(leftNavTop);

		rightNavTop.setOnMouseClicked(e -> selectNextImage());

		leftNavTop.setOnMouseClicked(e -> selectPreviousImage());
	}

	private void configureBottomLayer() {
		bottomPane = new HBox();
		framePane = new StackPane();
		rightNavButtom = new Navigator(0, false);
		rightNavButtom.setPrefHeight(125);
		leftNavButtom = new Navigator(-1, false);
		leftNavButtom.setPrefHeight(125);
		bottomPane.setAlignment(Pos.CENTER);
		bottomPane.getChildren().addAll(leftNavButtom, framePane, rightNavButtom);
		HBox.setHgrow(framePane, Priority.ALWAYS);
		rightNavButtom.setOnMouseClicked(e -> {
			int f = frameIndexProperty.get() + 1;
			selectFrame(f);
		});
		leftNavButtom.setOnMouseClicked(e -> {
			int f = frameIndexProperty.get() - 1;
			selectFrame(f);
		});
		setBottom(bottomPane);
	}

	private void selectNextImage() {
		int selectedIndex = selectedIndexProperty.get() + 1;
		selectImage(selectedIndex);
	}

	private void selectPreviousImage() {
		int selectedIndex = selectedIndexProperty.get() - 1;
		selectImage(selectedIndex);
	}

	private void selectImage(int index) {
		if (inbound(index)) {
			int direction = 0;
			if (index < selectedIndexProperty.get()) {
				direction = 1;
			} else if (index > selectedIndexProperty.get()) {
				direction = -1;
			}
			selectedIndexProperty.set(index);
			displayer.changeTo(urls.get(index), direction);
			selectThumbnail(thumbnails, index);
		}
	}

	private void selectFrame(int frameIndex) {
		selectFrame(urls, frameIndex);
	}

	private void selectFrame(List<String> urls, int frameIndex) {
		if (frameIndexProperty.get() == frameIndex)
			return;
		HBox frame = new HBox(5);
		thumbnails = frameSet.getFrame(urls, frameIndex);
		if (thumbnails.isEmpty()) {
			return;
		}
		for (int index = 0; index < thumbnails.size(); index++) {
			Thumbnail t = thumbnails.get(index);
			t.setOnMouseClicked(e -> {
				selectThumbnail(thumbnails, t);
			});
			t.setSelect(selectedIndexProperty.get());
			frame.getChildren().add(t);
		}

		if (frameIndexProperty.get() < 0 || framePane.getChildren().isEmpty()) {
			frameIndexProperty.set(frameIndex);
			framePane.getChildren().setAll(frame);
			return;
		}
		StackPane outPane = new StackPane(frame);
		StackPane inPane = new StackPane(framePane.getChildren().get(0));
		framePane.getChildren().setAll(inPane, outPane);
		if (frameIndexProperty.get() > frameIndex) {
			slideRight(inPane, outPane);
		} else {
			slideLeft(inPane, outPane);
		}
		frameIndexProperty.set(frameIndex);
	}

	private void selectThumbnail(List<Thumbnail> thumbnails, Thumbnail t) {
		for (int index = 0; index < thumbnails.size(); index++) {
			Thumbnail t2 = thumbnails.get(index);
			t2.setSelect(t2.getIndex() == t.getIndex());
		}
		selectImage(t.getIndex());
	}

	private void selectThumbnail(List<Thumbnail> thumbnails, int index) {
		int frameIndex = (int) Math.floor(index / THUMBNAILS_PER_FRAME);
		if (frameIndexProperty.get() == frameIndex) {
			for (Thumbnail t : thumbnails) {
				t.setSelect(index);
			}
		} else {
			selectFrame(frameIndex);
		}
	}

	private void viewPhotoInNewWindow() {
		int index = selectedIndexProperty.get();
		if (index < 0 || index > urls.size() - 1)
			return;
		String filePath = "file:///" + urls.get(index);
		Image image = new Image(filePath);
		double aspectRatio = image.getWidth() / image.getHeight();
		Rectangle2D rect = Screen.getPrimary().getVisualBounds();
		double height = Math.min(rect.getHeight(), image.getHeight());
		double width = aspectRatio * height;
		ImageView iv = new ImageView(image);
		iv.setFitWidth(width);
		iv.setFitHeight(height);
		StackPane stackPane = new StackPane(iv);
		stackPane.setPadding(new Insets(5));
		stackPane.setStyle("-fx-background-color: rgb(51, 51, 51)");
		Stage stage = new Stage();
		stage.setHeight(height);
		stage.setWidth(width);
		Scene scene = new Scene(stackPane);
		stage.sizeToScene();
		stage.setTitle(new File(filePath).getName());
		stage.setResizable(true);
		stage.setScene(scene);
		stage.getIcons().add(image);
		stage.show();
	}

	public void open() {
		String[] extensions = new String[] { "*.JPEG", "*.JPG", "*.PNG", "*.BMP", "*.TIFF", "*.TIF" };
		FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter("Image Files", extensions);
		FileChooser fileDialog = new FileChooser();
		fileDialog.getExtensionFilters().add(imageFilter);
		fileDialog.setTitle("Select Image File");
		fileDialog.setInitialFileName(null); // No file is initially selected.
		if (this.selectedFile == null)
			fileDialog.setInitialDirectory(new File(System.getProperty("user.home")));
		else
			fileDialog.setInitialDirectory(selectedFile.getParentFile());
		Stage stage = (Stage) (getScene().getWindow());
		File selectedFile = fileDialog.showOpenDialog(stage);
		if (selectedFile == null)
			return; // User canceled.
		List<String> urls = getImageUrls(selectedFile.getAbsolutePath());
		if (urls.size() > 0) {
			this.urls = urls;
			int selectedIndex = urls.indexOf(selectedFile.getAbsolutePath());
			if (selectedIndex < 0) {
				selectedIndex = 0;
			}
			updatePhotoComboBox();
			frameIndexProperty.set(-1);
			selectFrame(urls, 0);
			selectImage(selectedIndex);
			this.selectedFile = selectedFile;
			save();
		}
	}

	private void updatePhotoComboBox() {
		photoComboBox.getItems().clear();
		for (int index = 0; index < urls.size(); index++) {
			String str = "Photo " + (index + 1) + " of " + urls.size();
			photoComboBox.getItems().add(str);
		}
	}

	private VBox setComboBox(ComboBox<String> comboBox, String title) {
		Label label = new Label(title);
		label.setStyle("-fx-text-fill: #FFFFFF");
		label.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
		VBox root = new VBox(label, comboBox);
		VBox.setMargin(label, new Insets(0, 0, 2, 2));
		return root;
	}

	private List<String> getImageUrls(String filePath) {
		List<String> urls = new ArrayList<>();
		if (filePath != null) {
			File directory = null;
			File file = new File(filePath);
			if (file.isDirectory()) {
				directory = file;
			} else if (file.getParentFile().isDirectory()) {
				directory = file.getParentFile();
			}

			if (directory != null && directory.isDirectory()) {
				File[] files = directory.listFiles();
				List<String> supportedFormat = new ArrayList<>(
						Arrays.asList(new String[] { "JPEG", "JPG", "PNG", "BMP", "TIFF", "TIF" }));

				for (File f : files) {
					String format = f.getAbsolutePath().substring(f.getAbsolutePath().lastIndexOf(".") + 1,
							f.getAbsolutePath().length());
					if (supportedFormat.contains(format.toUpperCase())) {
						urls.add(f.getAbsolutePath());
					}
				}
			}
		}
		return urls;
	}

	private String getKey(String text) {
		if (text == null || text.indexOf(":") < 0)
			return text;
		return text.substring(0, text.indexOf(":")).trim();
	}

	private String getValue(String text) {
		if (text == null)
			return text;
		return text.substring(text.indexOf(":") + 1).trim();
	}

	private boolean inbound(int index) {
		return index > -1 && index < urls.size();
	}

	private void load() {
		try {
			BufferedReader in = new BufferedReader(new FileReader(STATE_FILE));
			String line = in.readLine();
			while (line != null) {
				String key = getKey(line);
				String value = getValue(line);
				switch (key) {
				case "file":
					if (!value.equals("null")) {
						selectedFile = new File(value);
						urls = getImageUrls(selectedFile.getAbsolutePath());
					}
					break;
				case "selectedImageIndex":
					selectedIndexProperty.set(Integer.valueOf(value));
					break;
				case "transitionType":
					transitionComboBox.getSelectionModel().select(value);
					displayer.setTransitionType(value);
					break;
				default:
					break;
				}

				line = in.readLine();
			}
			in.close();
			updatePhotoComboBox();
			if (selectedIndexProperty.get() > -1 && selectedIndexProperty.get() < urls.size()) {
				selectFrame((int) Math.floor(selectedIndexProperty.get() / THUMBNAILS_PER_FRAME));
				selectImage(selectedIndexProperty.get());
				photoComboBox.getSelectionModel().select(selectedIndexProperty.get());
			} else if (urls.size() > 0) {
				selectedIndexProperty.set(0);
				selectFrame(0);
				selectImage(0);
				photoComboBox.getSelectionModel().select(0);
			} else {
				selectedIndexProperty.set(-1);
				frameIndexProperty.set(-2);
				leftNavTop.setDisable(true);
				rightNavTop.setDisable(true);
			}
		} catch (IOException e) {
			if (urls.size() > 0) {
				updatePhotoComboBox();
				photoComboBox.getSelectionModel().select(0);
				selectFrame(0);
				selectImage(0);
			} else {
				selectedIndexProperty.set(-1);
				frameIndexProperty.set(-2);
				leftNavTop.setDisable(true);
				rightNavTop.setDisable(true);
			}
			e.printStackTrace();
		}

	}

	public void save() {
		try {
			StringBuilder sb = new StringBuilder();
			sb.append("file: ").append(selectedFile).append("\n");
			sb.append("selectedImageIndex: ").append(selectedIndexProperty.get()).append("\n");
			sb.append("transitionType: ").append(transitionComboBox.getSelectionModel().getSelectedItem()).append("\n");
			PrintWriter out = new PrintWriter(new FileWriter(STATE_FILE));
			out.println(sb.toString());
			out.flush();
			if (out.checkError()) {
				System.err.println("error occured");
			}
			out.close();
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	public void slideRight(Pane page1, Pane page2) {
		double w = framePane.getWidth();
		double h = framePane.getHeight();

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
		timeline.setOnFinished(e -> {
			framePane.getChildren().clear();
			page2.setTranslateX(0);
			framePane.getChildren().add(page2);
		});
		timeline.play();

	}

	public void slideLeft(Pane page1, Pane page2) {
		double w = framePane.getWidth();
		double h = framePane.getHeight();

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
		timeline.setOnFinished(e -> {
			framePane.getChildren().clear();
			page2.setTranslateX(0);
			framePane.getChildren().add(page2);
		});
		timeline.play();
	}

	public void onKeyPressed(KeyEvent e) {
		switch (e.getCode()) {
		case RIGHT:
			selectNextImage();
			break;
		case LEFT:
			selectPreviousImage();
			break;
		default:
			break;
		}
	}

	public void exitSlideshow(int index) {
		if (inbound(index)) {
			selectedIndexProperty.set(index);
			displayer.changeTo(urls.get(index), 0);
			selectThumbnail(thumbnails, index);
		}
	}

	// Getters and setters;
	public List<String> getUrls() {
		return urls;
	}

	public int getSelectedIndex() {
		return selectedIndexProperty.get();
	}

	public void setSelectedIndex(int index) {
		selectedIndexProperty.set(index);
	}

	public String getSelectedTransitionType() {
		if (transitionComboBox == null)
			return null;
		return transitionComboBox.getSelectionModel().getSelectedItem();
	}

	public void selectTransitionType(String type) {
		if (transitionComboBox == null)
			return;

		if (transitionComboBox.getItems().contains(type)) {
			transitionComboBox.getSelectionModel().select(type);
		}
	}
}