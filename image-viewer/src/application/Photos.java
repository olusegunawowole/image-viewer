package application;

import java.io.File;

import javafx.scene.image.Image;

public class Photos extends Image {
	private String name;

	public Photos(String imageUrl) {
		super("file:///" + imageUrl);
		name = new File(imageUrl).getName();
	}

	public String getName() {
		return name;
	}

	public double getAspectRatio() {
		return getWidth() / getHeight();
	}

	@Override
	public String toString() {
		return name;
	}

}
