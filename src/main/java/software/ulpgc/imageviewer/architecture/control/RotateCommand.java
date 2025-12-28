package software.ulpgc.imageviewer.architecture.control;

import software.ulpgc.imageviewer.architecture.presenter.ImagePresenter;

public class RotateCommand implements Command{
    private final ImagePresenter presenter;
    private final int degrees;

    public RotateCommand(ImagePresenter presenter, int degrees) {
        this.presenter = presenter;
        this.degrees = degrees;
    }

    @Override
    public void execute() {
        presenter.rotate(degrees);
    }
}
