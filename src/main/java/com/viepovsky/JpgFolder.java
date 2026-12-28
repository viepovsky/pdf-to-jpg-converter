package com.viepovsky;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;

final class JpgFolder {
    static Optional<PdfToJpg.Result> convert(Path pdf, BiPredicate<Path, Integer> confirmOverwrite)
            throws IOException {
        Path source = pdf.toAbsolutePath().getParent();
        if (source == null || source.getParent() == null) {
            throw new IOException("No parent folder available for " + pdf);
        }
        Path directory = source.getParent().resolve("Podkłady JPG");
        if (!Files.isDirectory(directory)) {
            throw new IOException("Folder not found or inaccessible: " + directory);
        }

        try (PDDocument document = PDDocument.load(pdf.toFile())) {
            int count = PdfToJpg.pageCount(document);
            String name = PdfToJpg.baseName(pdf);
            List<Path> targets = new ArrayList<>();
            Set<Path> existing = new HashSet<>();
            for (int page = 0; page < count; page++) {
                Path target = directory.resolve(PdfToJpg.pageName(name, page, count));
                targets.add(target);
                if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                    if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)) {
                        throw new IOException("Not a regular file: " + target);
                    }
                    existing.add(target);
                }
            }
            if (!existing.isEmpty() && !confirmOverwrite.test(directory, existing.size())) {
                return Optional.empty();
            }
            savePages(new PDFRenderer(document), directory, targets, existing);
            return Optional.of(new PdfToJpg.Result(directory, count));
        }
    }

    private static void savePages(PDFRenderer renderer, Path directory, List<Path> targets,
                                  Set<Path> existing) throws IOException {
        List<Path> staged = new ArrayList<>();
        try {
            // Finish rendering all pages before replacing any existing images.
            for (int page = 0; page < targets.size(); page++) {
                Path temp = Files.createTempFile(directory, ".pdf-to-jpg-", ".tmp");
                staged.add(temp);
                try (OutputStream output = Files.newOutputStream(temp)) {
                    PdfToJpg.writePage(renderer, page, targets.get(page).getFileName().toString(), output);
                }
            }
            for (int page = 0; page < targets.size(); page++) {
                Path target = targets.get(page);
                if (existing.contains(target)) {
                    Files.move(staged.get(page), target, StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.move(staged.get(page), target);
                }
            }
        } finally {
            for (Path temp : staged) {
                Files.deleteIfExists(temp);
            }
        }
    }
}
