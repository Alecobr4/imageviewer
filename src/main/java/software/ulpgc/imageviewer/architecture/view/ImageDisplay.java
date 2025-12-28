package software.ulpgc.imageviewer.architecture.view;

public interface ImageDisplay {

    void on(Shift shift);
    void on(Released released);

    void paint(Paint... paints);

    int width();

    interface Shift {
        void offset(int value);
    }

    interface Released {
        void offset(int value);
    }

    public record Paint(String id, byte[] bitmap, int offset, int rotation) {}

}
