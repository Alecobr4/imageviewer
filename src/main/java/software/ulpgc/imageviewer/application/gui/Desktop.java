package software.ulpgc.imageviewer.application.gui;

import software.ulpgc.imageviewer.architecture.control.Command;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static java.awt.BorderLayout.SOUTH;
import static java.awt.FlowLayout.CENTER;

public class Desktop extends JFrame {
    private final Map<String, Command> commands;
    private final Timer timer;

    public static Desktop create(SwingImageDisplay imageDisplay) throws IOException {
        return new Desktop(imageDisplay);
    }

    private Desktop(SwingImageDisplay imageDisplay) throws HeadlessException {
        this.commands = new HashMap<>();
        this.setTitle("Image Viewer");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 600);
        this.setLayout(new BorderLayout());
        this.timer = new Timer(2000, _ -> commands.get("next").execute());
        this.createToolbar();
        this.setLocationRelativeTo(null);
        this.getContentPane().add(imageDisplay);

        this.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                switch (e.getKeyCode()){
                    case KeyEvent.VK_LEFT -> commands.get("prev").execute();
                    case KeyEvent.VK_RIGHT -> commands.get("next").execute();
                }
            }
        });
        this.setFocusable(true);

    }

    private void createToolbar() {
        this.getContentPane().add(toolbar(), SOUTH);
    }

    private JPanel toolbar() {
        JPanel panel = new JPanel(new FlowLayout(CENTER));
        panel.setBackground(Color.DARK_GRAY);
        panel.add(button("rotate_l"));
        panel.add(button("prev"));
        panel.add(createPlayButton());
        panel.add(button("next"));
        panel.add(button("rotate_r"));
        return panel;
    }

    private JButton createPlayButton() {
        JButton button = new JButton("▶");
        styleButton(button);
        button.addActionListener(e -> {
            if(timer.isRunning()) {
                timer.stop();
                button.setText("▶");
            }else{
                timer.start();
                button.setText("⏸");
            }
        });
        return button;
    }

    private JButton button(String name) {
        String label = switch (name) {
            case "prev" -> "<";
            case "next" -> ">";
            case "rotate_l" -> "⟲";
            case "rotate_r" -> "⟳";
            default -> name;
        };
        JButton button = new JButton(label);
        styleButton(button);
        button.addActionListener(e -> commands.get(name).execute());
        return button;
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(60, 60, 60));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    }

    public Desktop put(String name, Command command) {
        commands.put(name, command);
        return this;
    }
}


