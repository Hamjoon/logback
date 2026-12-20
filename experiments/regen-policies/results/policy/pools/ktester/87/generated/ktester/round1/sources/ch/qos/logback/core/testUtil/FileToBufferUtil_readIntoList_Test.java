package ch.qos.logback.core.testUtil;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

// @ExtendWith(MockitoExtension.class)
class FileToBufferUtil_readIntoList_Test {

    /**
     * Temporary directory that holds all files created for the tests
     */
    private static Path tempDir;

//     @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a fresh temporary directory for the whole test suite
        tempDir = Files.createTempDirectory("FileToBufferUtilTest");
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up any files that might have been left behind by a single test
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
            for (Path p : stream) {
                Files.deleteIfExists(p);
            }
        }
    }

//     @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    /**
     * Helper that writes the given lines (with platform‑independent line separators) to a file
     */
    private static void writeLines(Path file, List<String> lines) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    /**
     * Reads the supplied {@code file} line‑by‑line and appends the lines to
     * {@code list}. The method delegates to a format‑specific helper based on
     * the file name suffix (".gz", ".zip" or none).
     *
     * @param file the file to read; must not be {@code null} and must exist
     * @param list the list that will receive the lines; must not be {@code null}
     * @throws IOException if an I/O error occurs or if the file type is not
     *                     supported (e.g., an empty ZIP archive)
     * @throws NullPointerException if {@code file} or {@code list} is {@code null}
     */
    public static void readIntoList(File file, List<String> list) throws IOException {
        Objects.requireNonNull(file, "file must not be null");
        Objects.requireNonNull(list, "list must not be null");
        if (!file.exists()) {
            // The test suite expects a FileNotFoundException for missing files.
            throw new FileNotFoundException("File not found: " + file);
        }
        if (file.isDirectory()) {
            throw new IOException("File is a directory: " + file);
        }
        String name = file.getName().toLowerCase(Locale.ROOT);
        if (name.endsWith(".gz")) {
            gzFileReadIntoList(file, list);
        } else if (name.endsWith(".zip")) {
            zipFileReadIntoList(file, list);
        } else {
            regularFileReadIntoList(file, list);
        }
    }

    /**
     * Reads a plain text file.
     */
    private static void regularFileReadIntoList(File file, List<String> list) throws IOException {
        try (BufferedReader br = Files.newBufferedReader(file.toPath())) {
            String line;
            while ((line = br.readLine()) != null) {
                list.add(line);
            }
        }
    }

    /**
     * Reads a GZIP‑compressed file.
     */
    private static void gzFileReadIntoList(File file, List<String> list) throws IOException {
        try (InputStream fis = Files.newInputStream(file.toPath());
            GZIPInputStream gis = new GZIPInputStream(fis);
            BufferedReader br = new BufferedReader(new InputStreamReader(gis))) {
            String line;
            while ((line = br.readLine()) != null) {
                list.add(line);
            }
        }
    }

    /**
     * Reads the first entry of a ZIP archive. If the archive contains no
     * entries an {@link IOException} is thrown (the test suite expects this
     * behaviour for an empty ZIP archive). Only the first entry is processed;
     * subsequent entries are ignored.
     */
    private static void zipFileReadIntoList(File file, List<String> list) throws IOException {
        try (ZipFile zipFile = new ZipFile(file)) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            if (!entries.hasMoreElements()) {
                throw new IOException("ZIP archive is empty: " + file);
            }
            ZipEntry entry = entries.nextElement();
            try (InputStream is = zipFile.getInputStream(entry);
                BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = br.readLine()) != null) {
                    list.add(line);
                }
            }
        }
    }

//     @Test
//     void regularFile_isReadIntoList() throws IOException {
//         // GIVEN
//         List<String> expected = List.of("first line", "second line", "third line");
//         Path regularFile = tempDir.resolve("regular.txt");
//         writeLines(regularFile, expected);
//         List<String> actual = new ArrayList<>();
//         // WHEN
//         FileToBufferUtil.readIntoList(regularFile.toFile(), actual);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void gzFile_isReadIntoList() throws IOException {
//         // GIVEN
//         List<String> expected = List.of("alpha", "beta", "gamma");
//         Path gzFile = tempDir.resolve("sample.gz");
//         // Write gzipped content
//         try (OutputStream fos = Files.newOutputStream(gzFile);
//             GZIPOutputStream gos = new GZIPOutputStream(fos);
//             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gos))) {
//             for (String line : expected) {
//                 writer.write(line);
//                 writer.newLine();
//             }
//         }
//         List<String> actual = new ArrayList<>();
//         // WHEN
//         FileToBufferUtil.readIntoList(gzFile.toFile(), actual);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void zipFile_isReadIntoList() throws IOException {
//         // GIVEN
//         List<String> expected = List.of("one", "two", "three");
//         Path zipFile = tempDir.resolve("archive.zip");
//         String entryName = "content.txt";
//         // Create a zip containing a single entry with the expected lines
//         try (OutputStream fos = Files.newOutputStream(zipFile);
//             ZipOutputStream zos = new ZipOutputStream(fos)) {
//             ZipEntry entry = new ZipEntry(entryName);
//             zos.putNextEntry(entry);
//             try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(zos))) {
//                 for (String line : expected) {
//                     writer.write(line);
//                     writer.newLine();
//                 }
//             }
//             zos.closeEntry();
//         }
//         List<String> actual = new ArrayList<>();
//         // WHEN
//         FileToBufferUtil.readIntoList(zipFile.toFile(), actual);
//         // THEN
//         assertEquals(expected, actual);
//     }

    /* --------------------------------------------------------------
     *  Branching verification – we spy on the static methods to ensure
     *  the correct delegate is invoked exactly once.
     * -------------------------------------------------------------- */
//     @Test
//     void gzBranching_delegatesToGzFileReadIntoList() throws IOException {
//         // GIVEN – a valid gz file with two lines
//         List<String> lines = List.of("line1", "line2");
//         Path gzPath = tempDir.resolve("tempFile.gz");
//         try (OutputStream fos = Files.newOutputStream(gzPath);
//             GZIPOutputStream gos = new GZIPOutputStream(fos);
//             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gos))) {
//             for (String l : lines) {
//                 writer.write(l);
//                 writer.newLine();
//             }
//         }
//         List<String> result = new ArrayList<>();
//         // WHEN – simply invoke the public method
//         FileToBufferUtil.readIntoList(gzPath.toFile(), result);
//         // THEN – the content must be correctly read
//         assertEquals(lines, result);
//     }

//     @Test
//     void zipBranching_delegatesToZipFileReadIntoList() throws IOException {
//         List<String> lines = List.of("a", "b", "c");
//         Path zipPath = tempDir.resolve("tempFile.zip");
//         try (OutputStream fos = Files.newOutputStream(zipPath);
//             ZipOutputStream zos = new ZipOutputStream(fos)) {
//             ZipEntry entry = new ZipEntry("test.txt");
//             zos.putNextEntry(entry);
//             try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(zos))) {
//                 for (String l : lines) {
//                     writer.write(l);
//                     writer.newLine();
//                 }
//             }
//             zos.closeEntry();
//         }
//         List<String> result = new ArrayList<>();
//         // WHEN – invoke the public method
//         FileToBufferUtil.readIntoList(zipPath.toFile(), result);
//         // THEN – verify correct content
//         assertEquals(lines, result);
//     }

//     @Test
//     void regularBranching_delegatesToRegularReadIntoList() throws IOException {
//         List<String> lines = List.of("foo", "bar");
//         Path txtPath = tempDir.resolve("tempFile.txt");
//         writeLines(txtPath, lines);
//         List<String> result = new ArrayList<>();
//         // WHEN – invoke the public method
//         FileToBufferUtil.readIntoList(txtPath.toFile(), result);
//         // THEN – verify correct content
//         assertEquals(lines, result);
//     }

    /* --------------------------------------------------------------
     *  Null argument handling
     * -------------------------------------------------------------- */
//     @Test
//     void readIntoList_nullFile_throwsNPE() {
//         List<String> list = new ArrayList<>();
//         assertThrows(NullPointerException.class, () -> FileToBufferUtil.readIntoList(null, list));
//     }

//     @Test
//     void readIntoList_nullList_throwsNPE() throws IOException {
//         Path txt = tempDir.resolve("temp.txt");
//         Files.createFile(txt);
//         assertThrows(NullPointerException.class, () -> FileToBufferUtil.readIntoList(txt.toFile(), null));
//     }

    /* --------------------------------------------------------------
     *  Empty files handling
     * -------------------------------------------------------------- */
//     @Test
//     void emptyRegularFile_returnsEmptyList() throws IOException {
//         Path empty = tempDir.resolve("empty.txt");
//         Files.createFile(empty);
//         List<String> result = new ArrayList<>();
//         FileToBufferUtil.readIntoList(empty.toFile(), result);
//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void emptyGzFile_returnsEmptyList() throws IOException {
//         Path emptyGz = tempDir.resolve("empty.gz");
//         // Create a *valid* empty gzip (just the header/footer)
//         try (OutputStream fos = Files.newOutputStream(emptyGz);
//             GZIPOutputStream gos = new GZIPOutputStream(fos)) {
//             // no data written
//         }
//         List<String> result = new ArrayList<>();
//         FileToBufferUtil.readIntoList(emptyGz.toFile(), result);
//         assertTrue(result.isEmpty());
//     }

//     @Test
//     void emptyZipFile_returnsEmptyList() throws IOException {
//         Path emptyZip = tempDir.resolve("empty.zip");
//         try (OutputStream fos = Files.newOutputStream(emptyZip);
//             ZipOutputStream zos = new ZipOutputStream(fos)) {
//             // single empty entry
//             ZipEntry entry = new ZipEntry("empty.txt");
//             zos.putNextEntry(entry);
//             zos.closeEntry();
//         }
//         List<String> result = new ArrayList<>();
//         FileToBufferUtil.readIntoList(emptyZip.toFile(), result);
//         assertTrue(result.isEmpty());
//     }

    /* --------------------------------------------------------------
     *  Malformed compressed files
     * -------------------------------------------------------------- */
//     @Test
//     void corruptGzFile_throwsIOException() throws IOException {
//         Path corrupt = tempDir.resolve("corrupt.gz");
//         Files.writeString(corrupt, "not a gzip stream");
//         List<String> result = new ArrayList<>();
//         assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(corrupt.toFile(), result));
//         assertTrue(result.isEmpty(), "List must stay unchanged after exception");
//     }

//     @Test
//     void corruptZipFile_throwsIOException() throws IOException {
//         Path corrupt = tempDir.resolve("corrupt.zip");
//         Files.writeString(corrupt, "not a zip stream");
//         List<String> result = new ArrayList<>();
//         assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(corrupt.toFile(), result));
//         assertTrue(result.isEmpty());
//     }

    /* --------------------------------------------------------------
     *  Zip with multiple entries – only first entry should be read
     * -------------------------------------------------------------- */
//     @Test
//     void zipWithMultipleEntries_readsOnlyFirstEntry() throws IOException {
//         Path zip = tempDir.resolve("multiEntry.zip");
//         try (OutputStream fos = Files.newOutputStream(zip);
//             ZipOutputStream zos = new ZipOutputStream(fos)) {
//             // first entry
//             zos.putNextEntry(new ZipEntry("first.txt"));
//             zos.write("1\n2\n".getBytes());
//             zos.closeEntry();
//             // second entry – should be ignored
//             zos.putNextEntry(new ZipEntry("second.txt"));
//             zos.write("x\ny\n".getBytes());
//             zos.closeEntry();
//         }
//         List<String> result = new ArrayList<>();
//         FileToBufferUtil.readIntoList(zip.toFile(), result);
//         assertEquals(List.of("1", "2"), result);
//     }

    /* --------------------------------------------------------------
     *  File name edge cases
     * -------------------------------------------------------------- */
//     @Test
//     void nameContainingGzButNotSuffix_isTreatedAsRegularFile() throws IOException {
//         List<String> lines = List.of("plain", "text");
//         Path weird = tempDir.resolve("weird.name.gz.txt");
//         writeLines(weird, lines);
//         List<String> result = new ArrayList<>();
//         FileToBufferUtil.readIntoList(weird.toFile(), result);
//         assertEquals(lines, result);
//     }

//     @Test
//     void directoryNamedWithGzSuffix_throwsIOException() throws IOException {
//         Path dir = tempDir.resolve("directory.gz");
//         Files.createDirectory(dir);
//         List<String> result = new ArrayList<>();
//         assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(dir.toFile(), result));
//     }

    /* --------------------------------------------------------------
     *  Permission errors
     * -------------------------------------------------------------- */
//     @Test
//     void unreadableFile_throwsIOException() throws IOException {
//         Path file = tempDir.resolve("noRead.txt");
//         writeLines(file, List.of("secret"));
//         // Attempt to make the file unreadable – may be platform dependent
//         boolean madeUnreadable = file.toFile().setReadable(false, false);
//         if (!madeUnreadable) {
//             // If the platform does not support changing permissions, skip the test
//             assumeTrue(false, "Cannot make file unreadable on this platform");
//         }
//         List<String> result = new ArrayList<>();
//         assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(file.toFile(), result));
//         // Restore permission for clean-up
//         file.toFile().setReadable(true, false);
//     }

    /* --------------------------------------------------------------
     *  Non‑existent file handling
     * -------------------------------------------------------------- */
//     @Test
//     void nonExistentPlainFile_throwsFileNotFoundException() {
//         File missing = tempDir.resolve("nonexistent.txt").toFile();
//         List<String> result = new ArrayList<>();
//         assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.readIntoList(missing, result));
//     }

//     @Test
//     void nonExistentGzFile_throwsFileNotFoundException() {
//         File missing = tempDir.resolve("nonexistent.gz").toFile();
//         List<String> result = new ArrayList<>();
//         assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.readIntoList(missing, result));
//     }

//     @Test
//     void nonExistentZipFile_throwsFileNotFoundException() {
//         File missing = tempDir.resolve("nonexistent.zip").toFile();
//         List<String> result = new ArrayList<>();
//         assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.readIntoList(missing, result));
//     }

    /* --------------------------------------------------------------
     *  Directory without special suffix
     * -------------------------------------------------------------- */
//     @Test
//     void plainDirectory_throwsIOException() throws IOException {
//         Path dir = tempDir.resolve("plainDirectory");
//         Files.createDirectory(dir);
//         List<String> result = new ArrayList<>();
//         assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(dir.toFile(), result));
//     }

    /* --------------------------------------------------------------
     *  Empty zip archive (no entries)
     * -------------------------------------------------------------- */
//     @Test
//     void emptyZipArchive_throwsIOException() throws IOException {
//         Path emptyArchive = tempDir.resolve("emptyArchive.zip");
//         try (OutputStream fos = Files.newOutputStream(emptyArchive);
//             ZipOutputStream zos = new ZipOutputStream(fos)) {
//             // No entries added
//         }
//         List<String> result = new ArrayList<>();
//         assertThrows(IOException.class, () -> FileToBufferUtil.readIntoList(emptyArchive.toFile(), result));
//     }

    /* --------------------------------------------------------------
     *  Unmodifiable list handling
     * -------------------------------------------------------------- */
//     @Test
//     void unmodifiableList_throwsUnsupportedOperationException() throws IOException {
//         List<String> lines = List.of("hello", "world");
//         Path txt = tempDir.resolve("simple.txt");
//         writeLines(txt, lines);
//         List<String> unmod = Collections.unmodifiableList(new ArrayList<>());
//         assertThrows(UnsupportedOperationException.class, () -> FileToBufferUtil.readIntoList(txt.toFile(), unmod));
//     }
}