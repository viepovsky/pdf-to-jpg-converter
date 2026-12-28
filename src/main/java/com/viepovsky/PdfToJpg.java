package com.viepovsky;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

abstract class PdfToJpg {

    record Result(Path outputPath, int pageCount) {}

    static Result convert(Path pdfPath) throws IOException {
        Path directory = pdfPath.toAbsolutePath().getParent();
        String name = baseName(pdfPath);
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
            int pageCount = pageCount(pdfDocument);
            PDFRenderer renderer = new PDFRenderer(pdfDocument);
            for (int page = 0; page < pageCount; page++) {
                String jpgName = pageName(name, page, pageCount);
                zip.putNextEntry(new ZipEntry(jpgName));
                writePage(renderer, page, jpgName, zip);
                zip.closeEntry();
            }
            return pageCount;
        }
    }

    static String baseName(Path pdfPath) {
        return pdfPath.getFileName().toString().replaceFirst("(?i)\\.pdf$", "");
    }

    static int pageCount(PDDocument document) throws IOException {
        int count = document.getNumberOfPages();
        if (count == 0) {
            throw new IOException("The PDF contains no pages.");
        }
        return count;
    }

    static String pageName(String name, int page, int pageCount) {
        int digits = Math.max(3, Integer.toString(pageCount).length());
        return String.format(Locale.ROOT, "%s-%0" + digits + "d.jpg", name, page + 1);
    }

    static void writePage(PDFRenderer renderer, int page, String jpgName, OutputStream output) throws IOException {
        BufferedImage image = renderer.renderImageWithDPI(page, 300);
        if (!ImageIO.write(image, "jpg", output)) {
            throw new IOException("Could not encode " + jpgName);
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
