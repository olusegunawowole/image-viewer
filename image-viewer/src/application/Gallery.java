//package application;
//
//import java.io.BufferedReader;
//import java.io.FileReader;
//import java.io.FileWriter;
//import java.io.PrintWriter;
//import java.time.LocalDate;
//import java.util.ArrayList;
//import java.util.List;
//
//import javafx.application.Platform;
//import javafx.geometry.Insets;
//import javafx.scene.Cursor;
//import javafx.scene.Scene;
//import javafx.scene.control.Button;
//import javafx.scene.control.TextArea;
//import javafx.scene.image.Image;
//import javafx.scene.image.ImageView;
//import javafx.scene.layout.Priority;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import javafx.stage.FileChooser;
//import javafx.stage.Stage;
//
//public class Gallery extends StackPane {
//	private PhotoGallery photoGallery;
//	int size; // size of the selected album/category
//	int frameNumber;
//	int frameSize; // total number of frames
//	final static String BACKGROUND_COLOR = "rgb(51, 51, 51)";
//	private boolean fullScreen;
//
//	public Gallery() {
//		// this.user = user;
//		photoGallery = new PhotoGallery(this);
//		getChildren().add(photoGallery);
//		// Rectangle2D rect = Screen.getPrimary().getVisualBounds();
//		// double height = rect.getHeight();
//		// double width = rect.getWidth();
////		Stage stage = (Stage) getScene().getWindow();
////		stage.setHeight(height-40);
////		stage.setWidth(width);//		setPrefWidth(width);
//	}
//
//	public PhotoGallery getPhotoGallery() {
//		return photoGallery;
//	}
//
//	public int getSize() {
//		return size;
//	}
//
//	public void startSlideshow() {
//		getChildren().clear();
//		getChildren().add(new SlideshowPlayer(this));
//		Stage stage = (Stage) getScene().getWindow();
//		stage.setFullScreen(fullScreen);
//
//	}
//
//	public void exitSlideshow(int index) {
//		getChildren().clear();
//		photoGallery.gotoImage(index);
//		getChildren().add(photoGallery);
//	}
//
//	private void fetch(String album, String category) {
////		new Thread() {
////			@Override
////			public void run() {
////				List<Photo> list = null;
////				String all = I18n.tr("gallery.all");
////				if (album.equalsIgnoreCase(all) && category.equalsIgnoreCase(all)) {
////					list = App.queryService.getPhoto();
////				} else if (album.equalsIgnoreCase(all) && !category.equalsIgnoreCase(all)) {
////					list = App.queryService.findPhotoDataByCategory(category);
////				} else if (!album.equalsIgnoreCase(all) && category.equalsIgnoreCase(all)) {
////					list = App.queryService.findPhotoDataByAlbum(album);
////				} else {
////					list = App.queryService.findPhotoDataByAlbumAndCategory(album, category);
////				}
////				size = list.size();
////				frameSize = (int) Math.ceil(list.size() / 5.0);
////				write(list);
////				boolean value = size > 0;
////				Platform.runLater(() -> {
////					photoGallery.updateFrameList(frameSize);
////					photoGallery.resetAll(value);
////				});
////			}
////		}.start();
//	}
//
//	private void write(List<Photo> photos) {
////		try {
////			String filePath = "C:\\Users\\OLUOMO\\Desktop\\EDX\\Java\\Eclipse_Workstation\\churchinfo2\\src\\main\\resources\\temp";
////			File file = new File(filePath, "photo_data_file");
////			PrintWriter out = new PrintWriter(new FileWriter(file));
////			for (int index = 0; index < photos.size(); index++) {
////				writePhotoData(photos.get(index), out, index);
////
////			}
////			out.flush();
////			out.close();
////		} catch (Exception e) {
////			e.printStackTrace();
////		}
//	}
//
//	List<Data> readFrameData(int frameIndex) {
//		return null;
//	}
//
//	int getFrameNumber(int index) {
//		return (int) Math.floor(index / 5);
//	}
//
//	private int getPhotoIndex(long id) {
////		String filePath = "C:\\Users\\OLUOMO\\Desktop\\EDX\\Java\\Eclipse_Workstation\\churchinfo2\\src\\main\\resources\\temp";
////		File file = new File(filePath, "photo_data_file");
////		try (BufferedReader in = new BufferedReader(new FileReader(file))) {
////			int index = -1;
////			String line = in.readLine();
////			while (line != null) {
////				if (line.startsWith("pid")) {
////					long tempId = Long.parseLong(Utility.valueOf(line));
////					if (tempId == id)
////						return index;
////				}
////				if (line.startsWith("startData")) {
////					index = Integer.parseInt(Utility.valueOf(line));
////				}
////				line = in.readLine();
////			}
////			return index;
////		} catch (Exception e) {
//		return -1;
////		}
//	}
//
//	private void writePhotoData(Photo photoData, PrintWriter printWriter, int index) {
////		printWriter.println("startData: " + index);
////		printWriter.println("pid: " + photoData.getId());
////		printWriter.println("version: " + photoData.getVersion());
////		printWriter.println("date: " + photoData.getDate());
////		printWriter.println("created: " + photoData.getDateCreated());
////		printWriter.println("updated: " + photoData.getDateUpdated());
////		printWriter.println("deleted: " + photoData.getDateDeleted());
////		printWriter.println("maker: " + photoData.getCreatedBy());
////		printWriter.println("amender: " + photoData.getUpdatedBy());
////		printWriter.println("remover: " + photoData.getDeletedBy());
////		printWriter.println("name: " + photoData.getName());
////		printWriter.println("category: " + photoData.getCategory());
////		printWriter.println("album: " + photoData.getAlbumName());
////		printWriter.println("desc: " + photoData.getDescription());
////		printWriter.println("url: " + photoData.getImageUrl());
////		printWriter.println("width: " + photoData.getWidth());
////		printWriter.println("height: " + photoData.getHeight());
////		printWriter.println("aRatio: " + photoData.getAspectRatio());
////		printWriter.println("endData");
//	}
//
//	private boolean isNotNull(String value) {
//		return !(value == null || value.equalsIgnoreCase("null"));
//	}
//
//	public Photo readPhotoData(int photoIndex) {
////		String filePath = "C:\\Users\\OLUOMO\\Desktop\\EDX\\Java\\Eclipse_Workstation\\churchinfo2\\src\\main\\resources\\temp";
////		File file = new File(filePath, "photo_data_file");
////		try (BufferedReader in = new BufferedReader(new FileReader(file))) {
////			String line = in.readLine();
////			while (line != null) {
////				if (line.startsWith("startData")) {
////					int index = Integer.parseInt(Utility.valueOf(line));
////					if (index > photoIndex)
////						break;
////					if (index == photoIndex) {
////						Photo p = new Photo();
////						while (true) {
////							line = in.readLine();
////							if (line.startsWith("endData")) {
////								break;
////							}
////							if (line.startsWith("pid")) {
////								p.setId(Long.parseLong(Utility.valueOf(line)));
////							} else if (line.startsWith("version")) {
////								p.setVersion(Long.parseLong(Utility.valueOf(line)));
////							} else if (line.startsWith("date")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setDate(LocalDate.parse(value));
////							} else if (line.startsWith("created")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setDateCreated(LocalDate.parse(value));
////							} else if (line.startsWith("updated")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setDateUpdated(LocalDate.parse(value));
////							} else if (line.startsWith("deleted")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setDateDeleted(LocalDate.parse(value));
////							} else if (line.startsWith("maker")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setCreatedBy(value);
////							} else if (line.startsWith("amender")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setUpdatedBy(value);
////							} else if (line.startsWith("remover")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setDeletedBy(value);
////							} else if (line.startsWith("name")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setName(value);
////							} else if (line.startsWith("category")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setCategory(value);
////							} else if (line.startsWith("album")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setAlbumName(value);
////							} else if (line.startsWith("desc")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setDescription(value);
////							} else if (line.startsWith("url")) {
////								String value = Utility.valueOf(line);
////								if (isNotNull(value))
////									p.setImageUrl(value);
////							} else if (line.startsWith("width")) {
////								p.setWidth(Double.parseDouble(Utility.valueOf(line)));
////							} else if (line.startsWith("height")) {
////								p.setHeight(Double.parseDouble(Utility.valueOf(line)));
////							} else if (line.startsWith("aRatio")) {
////								p.setAspectRatio(Double.parseDouble(Utility.valueOf(line)));
////							}
////						}
////						return p;
////					}
////				}
////				line = in.readLine();
////			}
////
////		} catch (Exception e) {
////		}
//
//		return null;
//	}
//
//	public static String[] createChoiceList(boolean interval) {
//		List<String> options = new ArrayList<>();
////		if (interval) {
////			for (int i = 0; i < 5; i++) {
////				String str = I18n.tr("gallery.slide.interval." + i);
////				options.add(str);
////			}
////		} else {
////			for (int i = 0; i < 14; i++) {
////				String str = I18n.tr("gallery.transition.option." + i);
////				options.add(str);
////				options.sort((a, b) -> a.compareToIgnoreCase(b));
////			}
////		}
////		String[] arr = new String[options.size()];
////		for (int i = 0; i < options.size(); i++) {
////			arr[i] = options.get(i);
////		}
//		return null;
//	}
//
//	// PhotoGallery ends here
//
//	// CustomButton ends here
//	// Thumbnail starts here

//
//	// Thumbnail ends here
//	// Dimension starts here
//	public static class Dimension {
//		double TWidth;
//		double THeight;
//
//		public Dimension(double w, double h) {
//			TWidth = Math.abs((w - 52) / 5);
//			THeight = TWidth * 0.5;
//
//		}
//	}
//
//	// Dimension ends here
//	// Data starts here
//	class Data {
//		Photo photo;
//		int index;
//
//		public Data(Photo photo, int index) {
//			this.photo = photo;
//			this.index = index;
//		}
//	}
//	// Data ends here
//
//	// Frame starts here
//	class Frame extends ArrayList<Thumbnail> {
//		private static final long serialVersionUID = 1L;
//	}
//	// Frame ends here
//
//	// FieldPane starts here
////	private static class FieldPane extends StackPane {
////		private CustomField choiceList;
////
////		public FieldPane(String title, String value, boolean dropDown, String... options) {
////			final double WIDTH = 232;
////			// Fields
////			choiceList = new CustomField(title, "", true, options);
////			choiceList.setEdit(true);
////			choiceList.setCustomWidth(WIDTH);
////			CustomField field = new CustomField(title, "");
////			field.setEdit(true);
////			field.setCustomWidth(WIDTH);
////
////			// Icons
////			StackPane addIcon = Utility.createIcon(new Image(Home.iconFilePath + "add.png"),
////					new Image(Home.iconFilePath + "add_hover.png"), I18n.tr("album.add"));
////			StackPane editIcon = Utility.createIcon(new Image(Home.iconFilePath + "edit2.png"),
////					new Image(Home.iconFilePath + "edit2_hover.png"), I18n.tr("album.edit"));
////			editIcon.disableProperty()
////					.bind(choiceList.getComboBox().getSelectionModel().selectedIndexProperty().lessThan(0));
////			StackPane markIcon = Utility.createIcon(new Image(Home.iconFilePath + "mark2.png"),
////					new Image(Home.iconFilePath + "mark2_hover.png"), I18n.tr("album.save"));
////			markIcon.disableProperty().bind(field.getTextField().textProperty().isEmpty());
////			StackPane closeIcon = Utility.createIcon(new Image(Home.iconFilePath + "close.png"),
////					new Image(Home.iconFilePath + "close_hover.png"), I18n.tr("album.close"));
////
////			// Panes
////			HBox choiceFieldPane = new HBox(3, choiceList, addIcon, editIcon);
////			choiceFieldPane.setAlignment(Pos.BOTTOM_LEFT);
////			HBox editableFieldPane = new HBox(3, field, markIcon, closeIcon);
////			editableFieldPane.setAlignment(Pos.BOTTOM_LEFT);
////			HBox.setMargin(addIcon, new Insets(0, 0, 12, 0));
////			HBox.setMargin(editIcon, new Insets(0, 0, 12, 0));
////			HBox.setMargin(markIcon, new Insets(0, 0, 12, 0));
////			HBox.setMargin(closeIcon, new Insets(0, 0, 12, 0));
////			getChildren().add(choiceFieldPane);
////
////			// Actions
////			addIcon.setOnMouseClicked(e -> {
////				field.clear();
////				field.requestFocus();
////				getChildren().clear();
////				getChildren().add(editableFieldPane);
////			});
////
////			editIcon.setOnMouseClicked(e -> {
////				getChildren().clear();
////				getChildren().add(editableFieldPane);
////				String str = choiceList.getValue();
////				field.setValueAndSelect(str);
////			});
////
////			markIcon.setOnMouseClicked(e -> {
////				String str = field.getValue();
////				if (str != null && !str.isEmpty()) {
////					boolean found = false;
////					for (String s : choiceList.getComboBox().getItems()) {
////						if (str.equalsIgnoreCase(s)) {
////							found = true;
////							break;
////						}
////					}
////					choiceList.setValue(str);
////					if (!found) {
////						choiceList.getComboBox().getItems().add(str);
////						choiceList.getComboBox().getItems().sort((a, b) -> a.compareToIgnoreCase(b));
////					}
////				}
////				getChildren().clear();
////				getChildren().add(choiceFieldPane);
////			});
////
////			closeIcon.setOnMouseClicked(e -> {
////				field.clear();
////				getChildren().clear();
////				getChildren().add(choiceFieldPane);
////			});
////
////		}
////
////		private void setValue(String value) {
////			choiceList.setValue(value);
////		}
////
////		private String getValue() {
////			return choiceList.getValue();
////		}
////	}
//}
//// FieldPane ends here