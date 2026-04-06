/*package com.modules.gui;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.modules.entities.Photo;
import com.modules.gui.Gallery.Thumbnail;
import com.modules.utils.I18n;
import com.modules.utils.Utility;

import javafx.scene.layout.HBox;

public class PhotoFrame {
	private Frame curr;
	private Frame prev;
	private Frame next;
	private int size;
	private int thumbnailSize;

	public PhotoFrame() {
		//fetch("all", "all");
		fetchFrameData(0);
	}

	public int getSize() {
		return size;
	}

	public int getThumbnailSize() {
		return thumbnailSize;
	}

	public void getNext() {

	}

	public void getPrevious() {

	}

	public void find(int frameIndex) {

	}

	public boolean hasNext() {
		return false;
	}

	public boolean hasPrevious() {
		return false;
	}

	public void fetch(String album, String category) {
		new Thread() {
			@Override
			public void run() {
				List<Photo> list = null;
				String all = I18n.tr("gallery.all");
				if (album.equalsIgnoreCase(all) && category.equalsIgnoreCase(all)) {
					list = App.queryService.getPhoto();
				} else if (album.equalsIgnoreCase(all) && !category.equalsIgnoreCase(all)) {
					list = App.queryService.getPhoto();
					for (int index = 0; index < list.size(); index++) {
						if (!list.get(index).getCategory().equals(category)) {
							list.remove(index);
						}
					}
				} else if (!album.equalsIgnoreCase(all) && category.equalsIgnoreCase(all)) {
					list = App.queryService.findPhotoDataByAlbum(album);
				} else {
					list = App.queryService.findPhotoDataByAlbum(album, category);
				}
				thumbnailSize = list.size();
				size = (int) Math.ceil(list.size() / 5.0);
				write(list);
			}
		}.start();
	}

	private void write(List<Photo> photos) {
		try {
			String filePath = "C:\\Users\\OLUOMO\\Desktop\\EDX\\Java\\Eclipse_Workstation\\churchinfo2\\src\\main\\resources\\temp";
			File file = new File(filePath, "photo_data_file");
			PrintWriter out = new PrintWriter(new FileWriter(file));
			int photoIndex = 0;
			int frameSize = (int) Math.ceil(photos.size() / 5.0);
			for (int frameIndex = 0; frameIndex < frameSize; frameIndex++) {
				out.println("frame: " + frameIndex);
				int index = 0;
				while (index < 5) {
					writePhotoData(photos.get(index), out, photoIndex);
					index++;
					photoIndex++;
				}
				out.println("_endFrame");
			}
			out.flush();
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void writePhotoData(Photo photoData, PrintWriter printWriter, int index) {
		printWriter.println("startData");
		printWriter.println("index: " + index);
		printWriter.println("pid: " + photoData.getId());
		printWriter.println("version: " + photoData.getVersion());
		printWriter.println("date: " + photoData.getDate());
		printWriter.println("created: " + photoData.getDateCreated());
		printWriter.println("updated: " + photoData.getDateUpdated());
		printWriter.println("deleted: " + photoData.getDateDeleted());
		printWriter.println("maker: " + photoData.getCreatedBy());
		printWriter.println("amender: " + photoData.getUpdatedBy());
		printWriter.println("remover: " + photoData.getDeletedBy());
		printWriter.println("name: " + photoData.getName());
		printWriter.println("category: " + photoData.getCategory());
		printWriter.println("album: " + photoData.getAlbumName());
		printWriter.println("desc: " + photoData.getDescription());
		printWriter.println("url: " + photoData.getImageUrl());
		printWriter.println("endData");
	}

	private void writeData(Data data) {
		Photo photo = data.photo;
		int index = data.index;
		System.out.println("startData");
		System.out.println("index: " + index);
		System.out.println("pid: " + photo.getId());
		System.out.println("version: " + photo.getVersion());
		System.out.println("date: " + photo.getDate());
		System.out.println("created: " + photo.getDateCreated());
		System.out.println("updated: " + photo.getDateUpdated());
		System.out.println("deleted: " + photo.getDateDeleted());
		System.out.println("maker: " + photo.getCreatedBy());
		System.out.println("amender: " + photo.getUpdatedBy());
		System.out.println("remover: " + photo.getDeletedBy());
		System.out.println("name: " + photo.getName());
		System.out.println("category: " + photo.getCategory());
		System.out.println("album: " + photo.getAlbumName());
		System.out.println("desc: " + photo.getDescription());
		System.out.println("url: " + photo.getImageUrl());
		System.out.println("endData");
	}

	private List<Data> fetchFrameData(int frameIndex) {
		String filePath = "C:\\Users\\OLUOMO\\Desktop\\EDX\\Java\\Eclipse_Workstation\\churchinfo2\\src\\main\\resources\\temp";
		File file = new File(filePath, "photo_data_file");
		try {
			BufferedReader in = new BufferedReader(new FileReader(file));
			String line = in.readLine();
			while (line != null) {
				if (line.startsWith("frame")) {
					try {
						int index = Integer.parseInt(Utility.valueOf(line));
						if (frameIndex == index) {
							List<Data> datas = new ArrayList<>();
							while (true) {
								line = in.readLine();
								if (line.startsWith("_endFrame")) {
									in.close();
									for(Data d: datas) {
										writeData(d);
									}
									return datas;
								}
								if (line.startsWith("startData")) {
									Photo p = new Photo();
									int thumbIndex = -1;
									while (true) {
										line = in.readLine();
										if (line.startsWith("endData")) {
											break;
										}
										if (line.startsWith("index")) {
											thumbIndex = Integer.parseInt(Utility.valueOf(line));
										} else if (line.startsWith("pid")) {
											p.setId(Long.parseLong(Utility.valueOf(line)));
										} else if (line.startsWith("version")) {
											p.setVersion(Long.parseLong(Utility.valueOf(line)));
										} else if (line.startsWith("date")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setDate(LocalDate.parse(value));
										} else if (line.startsWith("created")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setDateCreated(LocalDate.parse(value));
										} else if (line.startsWith("updated")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setDateUpdated(LocalDate.parse(value));
										} else if (line.startsWith("deleted")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setDateDeleted(LocalDate.parse(value));
										} else if (line.startsWith("maker")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setCreatedBy(value);
										} else if (line.startsWith("amender")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setUpdatedBy(value);
										} else if (line.startsWith("remover")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setDeletedBy(value);
										} else if (line.startsWith("name")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setName(value);
										} else if (line.startsWith("category")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setCategory(value);
										} else if (line.startsWith("album")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setAlbumName(value);
										} else if (line.startsWith("desc")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setDescription(value);
										} else if (line.startsWith("url")) {
											String value = Utility.valueOf(line);
											if (isNotNull(value))
												p.setImageUrl(value);
										}
									}
									Data data = new Data(p, thumbIndex);
									datas.add(data);
								}
							}
						}
					} catch (NumberFormatException e) {
						System.out.println(line);
					}

				}
				line = in.readLine();
			}
			in.close();
		} catch (Exception e) {
			// TODO: handle exception
		}
		return null;
	}

	private static boolean isNotNull(String value) {
		return !(value == null || value.equalsIgnoreCase("null"));
	}

	private static class Data {
		private Photo photo;
		private int index;

		public Data(Photo photo, int index) {
			this.photo = photo;
			this.index = index;
		}
	}

	private static class Frame {
		private int index;
		private HBox thumbnails;

		private Frame(int index) {
			this.index = index;
			thumbnails = new HBox(5);
		}

		private int size() {
			return thumbnails.getChildren().size();
		}

		private boolean isFull() {
			return size() == 5;
		}

		private void clone(Frame frame) {
			index = frame.index;
			thumbnails = new HBox(5);
			thumbnails.getChildren().addAll(frame.thumbnails.getChildren());
		}

	}
}
*/