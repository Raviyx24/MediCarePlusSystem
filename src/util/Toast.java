package medicareplus.util;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Toast {

    public enum Type {INFO, URGENT}

    // Keep track of currently displayed toasts
    private static final List<JWindow> activeToasts = new ArrayList<>();

    public static void showToast(String message, Type type, int durationMillis) {
        JWindow window = new JWindow();
        JLabel label = new JLabel(message);
        label.setOpaque(true);

        // Style based on type
        if(type == Type.URGENT){
            label.setBackground(new Color(220, 53, 69)); // Red
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Arial", Font.BOLD, 16));
        } else {
            label.setBackground(new Color(0, 123, 255)); // Blue
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Arial", Font.BOLD, 14));
        }

        label.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));
        window.add(label);
        window.pack();

        // Positioning: top-right, stacked
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int x = screenSize.width - window.getWidth() - 50;

        // Calculate y position based on currently active toasts
        int y = 50;
        synchronized(activeToasts) {
            for (JWindow w : activeToasts) {
                y += w.getHeight() + 10; // stack with 10px gap
            }
            activeToasts.add(window);
        }

        window.setLocation(x, y);
        window.setAlwaysOnTop(true);
        window.setVisible(true);

        new Thread(() -> {
            try {
                // Fade-in
                for(int i=0;i<=100;i+=10){
                    final float opacity = i/100f;
                    SwingUtilities.invokeLater(() -> window.setOpacity(opacity));
                    Thread.sleep(20);
                }

                // Display duration (increased slightly)
                Thread.sleep(durationMillis);

                // Fade-out
                for(int i=100;i>=0;i-=10){
                    final float opacity = i/100f;
                    SwingUtilities.invokeLater(() -> window.setOpacity(opacity));
                    Thread.sleep(20);
                }

                SwingUtilities.invokeLater(() -> {
                    window.dispose();
                    synchronized(activeToasts){
                        activeToasts.remove(window);
                        repositionToasts();
                    }
                });

            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }

    // Reposition toasts after one is removed
    private static void repositionToasts(){
        int y = 50;
        for(JWindow w : activeToasts){
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int x = screenSize.width - w.getWidth() - 50;
            w.setLocation(x, y);
            y += w.getHeight() + 10;
        }
    }
}