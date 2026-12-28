# File Converter -> PDF to JPG
This is a simple app made in need of converting one and multi page PDF files to images in `.jpg` extension.

### Usage
Build with JDK 17 and Maven using `mvn package` or IntelliJ IDEA's Maven → Lifecycle → package.
Copy `target/FileConverter-1.0-SNAPSHOT-jar-with-dependencies.jar` anywhere and run it with Java 17:

```sh
java -jar FileConverter-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Choose a preset, then select a PDF. Both presets produce one JPG per page at 300 DPI.

1. **Podkłady JPG** saves images directly in an existing folder next to the PDF's containing folder.
   For example, `Project/PDF/Report.pdf` produces `Project/Podkłady JPG/Report-001.jpg`, etc.
   If the folder is missing, conversion stops with an error. If any target files exist,
   the app asks once before overwriting them. Declining cancels the entire conversion.
2. **ZIP** saves a ZIP next to the PDF.
   For example, `Report.zip` contains `Report-001.jpg`, `Report-002.jpg`, etc.
   Converting again creates `Report (1).zip` without overwriting the original.

#### Note that the app is still in development, but the main functionality is working well.