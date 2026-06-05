import view.WeatherAppFrame;

import javax.swing.*;
import java.awt.Color;

public class Main {
    public static void main(String[] args) {
        // Set Nimbus or System Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        // Apply dark mode overrides for standard dialogs/popups
        UIManager.put("control", new Color(30, 41, 59));
        UIManager.put("info", new Color(30, 41, 59));
        UIManager.put("nimbusBase", new Color(15, 23, 42));
        UIManager.put("nimbusBlueGrey", new Color(30, 41, 59));
        UIManager.put("nimbusFocus", new Color(99, 102, 241));
        UIManager.put("nimbusLightBackground", new Color(15, 23, 42));
        UIManager.put("nimbusSelectionBackground", new Color(99, 102, 241));
        UIManager.put("text", Color.WHITE);

        // Launch Application on EDT
        SwingUtilities.invokeLater(() -> {
            WeatherAppFrame frame = new WeatherAppFrame();
            frame.setVisible(true);
        });
    }
}
