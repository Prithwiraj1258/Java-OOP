package com.srms;

import com.srms.repository.DataRepository;
import com.srms.service.RestaurantService;
import com.srms.ui.LoginFrame;

import javax.swing.*;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        // Set System Look and Feel for modern native UI elements
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        String dataDirPath = System.getProperty("user.dir") + File.separator + "data";
        DataRepository repository = new DataRepository(dataDirPath);
        RestaurantService service = new RestaurantService(repository);

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(service);
            loginFrame.setVisible(true);
        });
    }
}
