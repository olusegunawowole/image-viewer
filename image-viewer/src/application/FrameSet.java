package application;

import java.util.ArrayList;
import java.util.List;

import javafx.application.Platform;

public class FrameSet {
	private List<Thumbnail> previousFrame;
	private List<Thumbnail> currentFrame;
	private List<Thumbnail> nextFrame;
	private int selectedIndex = -1;

	public FrameSet() {
		previousFrame = new ArrayList<>();
		currentFrame = new ArrayList<>();
		nextFrame = new ArrayList<>();
	}

	public List<Thumbnail> getFrame(List<String> urls, int frameIndex) {
		if (frameIndex > selectedIndex) {
			if (!nextFrame.isEmpty() && frameIndex - selectedIndex == 1) {
				previousFrame.clear();
				previousFrame.addAll(currentFrame);
				currentFrame.clear();
				currentFrame.addAll(nextFrame);
				nextFrame.clear();
				setNext(urls, frameIndex);
			} else {
				reset(urls, frameIndex);
			}
		} else if (frameIndex < selectedIndex) {
			if (!previousFrame.isEmpty() && selectedIndex - frameIndex == 1) {
				nextFrame.clear();
				nextFrame.addAll(currentFrame);
				currentFrame.clear();
				currentFrame.addAll(previousFrame);
				previousFrame.clear();
				setPrevious(urls, frameIndex);
			} else {
				reset(urls, frameIndex);
			}
		} else {
			reset(urls, frameIndex);
		}
		selectedIndex = frameIndex;
		return new ArrayList<>(currentFrame);

	}

	private void reset(List<String> urls, int frameIndex) {
		previousFrame.clear();
		currentFrame.clear();
		nextFrame.clear();
		setCurrent(urls, frameIndex);
		setNext(urls, frameIndex);
		setPrevious(urls, frameIndex);
	}

	private void setPrevious(List<String> urls, int frameIndex) {
		int previousFrameIndex = frameIndex - 1;
		if (previousFrameIndex < 0 || previousFrameIndex > urls.size() - 1) {
			return;
		}
		new Thread() { // run on another thread to prevent lagging of gui.
			public void run() {
				try {
					Thread.sleep(300);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				Platform.runLater(() -> {
					int startIndex = (previousFrameIndex) * 9;
					int endIndex = startIndex + 8;
					previousFrame.clear();
					for (int index = startIndex; index <= endIndex && index < urls.size(); index++) {
						String url = urls.get(index);
						previousFrame.add(createThumbnail(url, index));
					}
				});
			};
		}.start();

	}

	private void setCurrent(List<String> urls, int frameIndex) {
		if (frameIndex < 0 || frameIndex > urls.size() - 1)
			return;
		int startIndex = (frameIndex) * 9;
		int endIndex = startIndex + 8;
		currentFrame.clear();
		for (int index = startIndex; index <= endIndex && index < urls.size(); index++) {
			String url = urls.get(index);
			currentFrame.add(createThumbnail(url, index));
		}
	}

	private void setNext(List<String> urls, int frameIndex) {
		int nextFrameIndex = frameIndex + 1;
		if (nextFrameIndex < 0 || nextFrameIndex > urls.size() - 1) {
			return;
		}
		new Thread() { // run on another thread to prevent lagging of gui.
			public void run() {
				try {
					Thread.sleep(300);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
				Platform.runLater(() -> {
					int startIndex = (nextFrameIndex) * 9;
					int endIndex = startIndex + 8;
					nextFrame.clear();
					for (int index = startIndex; index <= endIndex && index < urls.size(); index++) {
						String url = urls.get(index);
						nextFrame.add(createThumbnail(url, index));
					}
				});
			};
		}.start();
	}

	private Thumbnail createThumbnail(String url, int index) {
		Thumbnail thumbnail = new Thumbnail(url, index);
		return thumbnail;
	}

}
