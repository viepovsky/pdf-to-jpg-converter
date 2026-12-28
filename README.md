# File Converter -> PDF to JPG
This is a simple app made in need of converting one and multi page PDF files to images in `.jpg` extension.

### Usage
Build with JDK 17 and Maven using `mvn package` or IntelliJ IDEA's Maven → Lifecycle → package.
Copy `target/FileConverter-1.0-SNAPSHOT-jar-with-dependencies.jar` anywhere and run it with Java 17:

```sh
java -jar FileConverter-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Select a PDF. The app saves one JPG per page at 300 DPI in a ZIP next to the PDF.
For example, `Report.zip` contains `Report-001.jpg`, `Report-002.jpg`, etc.
Converting again creates `Report (1).zip` without overwriting the original.

#### Note that the app is still in development, but the main functionality is working well.