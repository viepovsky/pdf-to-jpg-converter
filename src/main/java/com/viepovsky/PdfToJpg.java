package com.viepovsky;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

abstract class PdfToJpg {

    record Result(Path zipPath, int pageCount) {}

    static Result convert(Path pdfPath) throws IOException {
        Path directory = pdfPath.toAbsolutePath().getParent();
        String name = pdfPath.getFileName().toString().replaceFirst("(?i)\\.pdf$", "");
        Path tempZip = Files.createTempFile(directory, ".pdf-to-jpg-", ".tmp");
        try {
            int pageCount = createZip(pdfPath, tempZip, name);
            try (ZipFile zip = new ZipFile(tempZip.toFile())) {
                if (zip.size() != pageCount) {
                    throw new IOException("Incomplete archive. Expected " + pageCount + " images.");
                }
            }
            return new Result(saveZip(tempZip, name), pageCount);
        } finally {
            Files.deleteIfExists(tempZip);
        }
    }

    private static int createZip(Path pdfPath, Path tempZip, String name) throws IOException {
        try (PDDocument pdfDocument = PDDocument.load(pdfPath.toFile());
             ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(tempZip))) {
            int pageCount = pdfDocument.getNumberOfPages();
            if (pageCount == 0) {
                throw new IOException("The PDF contains no pages.");
            }

            PDFRenderer pdfRenderer = new PDFRenderer(pdfDocument);
            int digits = Math.max(3, Integer.toString(pageCount).length());
            for (int page = 0; page < pageCount; page++) {
                String jpgName = String.format(Locale.ROOT, "%s-%0" + digits + "d.jpg", name, page + 1);
                BufferedImage jpgImage = pdfRenderer.renderImageWithDPI(page, 300);
                zip.putNextEntry(new ZipEntry(jpgName));
                if (!ImageIO.write(jpgImage, "jpg", zip)) {
                    throw new IOException("Could not encode " + jpgName);
                }
                zip.closeEntry();
            }
            return pageCount;
        }
    }

    private static Path saveZip(Path tempZip, String name) throws IOException {
        Path zipPath = tempZip.resolveSibling(name + ".zip");
        int copy = 1;
        while (true) {
            try {
                return Files.move(tempZip, zipPath);
            } catch (FileAlreadyExistsException e) {
                zipPath = tempZip.resolveSibling(name + " (" + copy++ + ").zip");
            }
        }
    }
}
