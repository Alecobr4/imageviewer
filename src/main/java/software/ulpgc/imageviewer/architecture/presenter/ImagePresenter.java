package software.ulpgc.imageviewer.architecture.presenter;

import software.ulpgc.imageviewer.architecture.view.ImageDisplay;
import software.ulpgc.imageviewer.architecture.view.ImageDisplay.Paint;
import software.ulpgc.imageviewer.architecture.model.Image;

public class ImagePresenter {
    private final ImageDisplay display;
    private Image image;
    private int rotation = 0;

    public ImagePresenter(ImageDisplay display) {
        this.display = display;
        this.display.on((ImageDisplay.Shift) offset -> {
            display.paint(
                    new Paint(image.id(), image.bitmap(), offset, rotation),
                    new Paint(
                            offset < 0 ? image.next().id() : image.previous().id(),
                            offset < 0 ? image.next().bitmap() : image.previous().bitmap(),
                            offset < 0 ? display.width() + offset : offset - display.width(),
                            0
                    )
            );
        });
        this.display.on((ImageDisplay.Released) offset -> {
            if (Math.abs(offset) * 2 > display.width()){
                image = offset < 0 ? image.next() : image.previous();
                rotation = 0;
            }
            System.out.println(image.id());
            repaint();
        });
    }

    public void show(Image image) {
        this.image = image;
        this.rotation = 0;
        repaint();
    }

    public Image image() {
        return image;
    }

    public void rotate(int degrees) {
        this.rotation = (this.rotation + degrees + 360) % 360;
        repaint();
    }

    private void repaint() {
        this.display.paint(new Paint(image.id(), image.bitmap(), 0, rotation));
    }
}
