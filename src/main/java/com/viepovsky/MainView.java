package com.viepovsky;

import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class MainView {
    public static void main(String[] args) {
        FileDialog dialog = new FileDialog((Frame) null, "Select PDF to convert to JPG");
        dialog.setMode(FileDialog.LOAD);
        dialog.setVisible(true);
        File[] files = dialog.getFiles();
        dialog.dispose();
        if (files.length == 0) {
            return;
        }

        try {
            PdfToJpg.Result result = PdfToJpg.convert(files[0].toPath());
            showMessage("Pages converted: " + result.pageCount()
                    + "\nSaved to: " + result.zipPath(), "Conversion complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | RuntimeException e) {
            showMessage("Could not convert PDF to JPG.\n" + e.getMessage(),
                    "Conversion failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void showMessage(String message, String title, int messageType) {
        JTextArea text = new JTextArea(message);
        text.setEditable(false);
        text.setOpaque(false);
        text.setFont(UIManager.getFont("Label.font"));
        text.setForeground(UIManager.getColor("Label.foreground"));

        int maxWidth = Math.min(560, Toolkit.getDefaultToolkit().getScreenSize().width / 3);
        if (text.getPreferredSize().width > maxWidth) {
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setSize(maxWidth, Integer.MAX_VALUE);
            text.setPreferredSize(new Dimension(maxWidth, text.getPreferredSize().height));
        }
        JOptionPane.showMessageDialog(null, text, title, messageType);
    }
}
