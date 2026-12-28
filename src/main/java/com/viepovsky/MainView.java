package com.viepovsky;

import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class MainView {
    private enum ConversionPreset {
        JPG_FOLDER("1. Podkłady JPG"), ZIP("2. ZIP");

        private final String label;

        ConversionPreset(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static void main(String[] args) {
        ConversionPreset[] options = ConversionPreset.values();
        int choice = JOptionPane.showOptionDialog(null, messageText("Choose a conversion preset"),
                "PDF to JPG", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice == JOptionPane.CLOSED_OPTION) {
            return;
        }
        ConversionPreset preset = options[choice];

        FileDialog dialog = new FileDialog((Frame) null, "Select PDF to convert to JPG");
        dialog.setMode(FileDialog.LOAD);
        dialog.setVisible(true);
        File[] files = dialog.getFiles();
        dialog.dispose();
        if (files.length == 0) {
            return;
        }

        try {
            Path pdf = files[0].toPath();
            PdfToJpg.Result result = switch (preset) {
                case JPG_FOLDER -> JpgFolder.convert(pdf, MainView::confirmOverwrite).orElse(null);
                case ZIP -> PdfToJpg.convert(pdf);
            };
            if (result == null) {
                return;
            }
            showMessage("Pages converted: " + result.pageCount()
                    + "\nSaved to: " + result.outputPath(), "Conversion complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | RuntimeException e) {
            showMessage("Could not convert PDF to JPG.\n" + e.getMessage(),
                    "Conversion failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static boolean confirmOverwrite(Path directory, int count) {
        return JOptionPane.showConfirmDialog(null,
                messageText("Existing JPG files: " + count + "\nFolder: " + directory + "\nOverwrite these files?"),
                "Confirm overwrite", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    private static void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(null, messageText(message), title, messageType);
    }

    private static JTextArea messageText(String message) {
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
        return text;
    }
}
