package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.architecture.view.Canvas;
import software.ulpgc.imageviewer.architecture.view.ImageDisplay;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class SwingImageDisplay extends JPanel implements ImageDisplay {
    private Shift shift;
    private Released released;
    private Paint[] paints;

    public SwingImageDisplay() {
        MouseAdapter mouseAdapter = new MouseAdapter();
        this.addMouseListener(mouseAdapter);
        this.addMouseMotionListener(mouseAdapter);
    }

    @Override
    public void paint(Paint... paints) {
        this.paints = paints;
        this.repaint();
    }

    @Override
    public int width() {
        return this.getWidth();
    }

    private final Map<Integer, BufferedImage> images = new HashMap<>();
    private BufferedImage toBufferedImage(byte[] bitmap) {
        return images.computeIfAbsent(Arrays.hashCode(bitmap), _ -> read(bitmap));
    }

    private BufferedImage read(byte[] bitmap) {
        try (InputStream is = new ByteArrayInputStream(bitmap)) {
            return ImageIO.read(is);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void paint(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        clearBackground(g2d);
        for(Paint paint : paints){
            drawImage(g2d, paint);
            drawOverlay(g2d, paint);
        }
    }

    private void clearBackground(Graphics2D g) {
        g.setColor(Color.GRAY);
        g.fillRect(0, 0, this.getWidth(), this.getHeight());
    }

    private void drawImage(Graphics2D g, Paint paint) {
        BufferedImage bitmap = toBufferedImage(paint.bitmap());

        boolean isVertical = paint.rotation() == 90 || paint.rotation() == 270;
        int imgWidth = isVertical ? bitmap.getHeight() : bitmap.getWidth();
        int imgHeight = isVertical ? bitmap.getWidth() : bitmap.getHeight();

        Canvas canvas = Canvas.ofSize(this.getWidth(), this.getHeight())
                .fit(imgWidth, imgHeight);

        AffineTransform backup = g.getTransform();
        g.translate(this.getWidth() / 2 + paint.offset(), this.getHeight() / 2);
        g.rotate(Math.toRadians(paint.rotation()));

        int drawWidth = isVertical ? canvas.height() : canvas.width();
        int drawHeight = isVertical ? canvas.width() : canvas.height();

        g.drawImage(bitmap, -drawWidth / 2, -drawHeight / 2, drawWidth, drawHeight, null);

        g.setTransform(backup);
    }

    private void drawOverlay(Graphics2D g, Paint paint) {
        if(paint.offset() != 0) return;
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String text = paint.id();
        FontMetrics metrics = g.getFontMetrics();

        int textX = 20;
        int textY = 30;

        g.setColor(new Color(0,0,0,100));
        g.fillRoundRect(textX - 10, textY - 15, metrics.stringWidth(text) + 20, 25, 10, 10);

        g.setColor(new Color(255, 255, 255, 220));
        g.drawString(text, textX, textY);
    }

    private class MouseAdapter implements MouseListener, MouseMotionListener {
        private int x;

        @Override
        public void mouseClicked(MouseEvent e) {

        }

        @Override
        public void mousePressed(MouseEvent e) {
            x =  e.getX();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            SwingImageDisplay.this.released.offset(e.getX() - x);
        }

        @Override
        public void mouseEntered(MouseEvent e) {

        }

        @Override
        public void mouseExited(MouseEvent e) {

        }

        @Override
        public void mouseDragged(MouseEvent e) {
            SwingImageDisplay.this.shift.offset(e.getX() - x);
        }

        @Override
        public void mouseMoved(MouseEvent e) {

        }
    }

    @Override
    public void on(Shift shift) {
        this.shift = shift;
    }

    @Override
    public void on(Released released) {
        this.released = released;
    }



}






















