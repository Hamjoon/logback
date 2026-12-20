package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_gzFileReadIntoList_Test {

    /**
     * Temporary file that will hold gz‑compressed test data
     */
    private Path tempGzFile;

    /**
     * Sample lines that will be written into the gz file
     */
    private static final List<String> SAMPLE_LINES = List.of("first line", "second line", "third line");

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that will be automatically deleted on JVM exit
        tempGzFile = Files.createTempFile("FileToBufferUtilTest", ".gz");
        // Write the sample lines into the file using GZIP compression
        try (OutputStream fos = Files.newOutputStream(tempGzFile);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            GZIPOutputStream gzos = new GZIPOutputStream(bos);
            OutputStreamWriter osw = new OutputStreamWriter(gzos);
            BufferedWriter writer = new BufferedWriter(osw)) {
            for (String line : SAMPLE_LINES) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file after each test
        if (tempGzFile != null && Files.exists(tempGzFile)) {
            Files.delete(tempGzFile);
        }
    }

    /**
     * Provides arguments for the {@code gzFileReadIntoList_ValidGzipFile} and
     * {@code gzFileReadIntoList_ListPrepopulated} groups.
     */
    private static Stream<Arguments> validGzipFileProvider(@TempDir Path tmpDir) throws IOException {
        // Create a small gzip file containing exactly two lines.
        Path gzipPath = tmpDir.resolve("valid_two_lines.gz");
        List<String> lines = List.of("first line", "second line");
        writeGzipFile(gzipPath, lines);
        // Pre‑populated list scenario
        List<String> prepopulated = new ArrayList<>(List.of("already present"));
        List<String> expected = new ArrayList<>(prepopulated);
        expected.addAll(lines);
        return Stream.of(// (file, initialList, expectedResult, description)
        Arguments.of(gzipPath.toFile(), new ArrayList<>(), lines, "Reads a well‑formed gzip file that contains two text lines."), Arguments.of(gzipPath.toFile(), new ArrayList<>(List.of("already present")), expected, "Appends lines to a list that already contains data."));
    }

    /**
     * Provides an empty gzip file for the {@code gzFileReadIntoList_EmptyGzipFile} group.
     */
    private static Stream<Arguments> emptyGzipFileProvider(@TempDir Path tmpDir) throws IOException {
        Path emptyGz = tmpDir.resolve("empty.gz");
        // Write a valid gzip header but no payload.
        try (OutputStream os = Files.newOutputStream(emptyGz);
            GZIPOutputStream gzos = new GZIPOutputStream(os)) {
            // no data written
        }
        return Stream.of(Arguments.of(emptyGz.toFile(), new ArrayList<>(), "Processes a valid gzip file that contains no data (only the gzip header)."));
    }

    /**
     * Provides a regular (non‑gzip) text file for the {@code gzFileReadIntoList_NonGzipFile} group.
     */
    private static Stream<Arguments> nonGzipFileProvider(@TempDir Path tmpDir) throws IOException {
        Path txt = tmpDir.resolve("not_gzip.txt");
        Files.writeString(txt, "plain text");
        return Stream.of(Arguments.of(txt.toFile(), "Attempts to read a regular (non‑gzip) text file. GZIPInputStream should detect the invalid format and throw a ZipException."));
    }

    /**
     * Writes the supplied lines into a gzip file located at {@code path}.
     *
     * @param path  destination file
     * @param lines lines to write (each line terminated with a newline)
     * @throws IOException if an I/O error occurs
     */
    private static void writeGzipFile(Path path, List<String> lines) throws IOException {
        try (OutputStream fos = Files.newOutputStream(path);
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            GZIPOutputStream gzos = new GZIPOutputStream(bos);
            OutputStreamWriter osw = new OutputStreamWriter(gzos);
            BufferedWriter writer = new BufferedWriter(osw)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    @Test
    void gzFileReadIntoList_readsAllLines() throws IOException {
        // GIVEN
        File gzFile = tempGzFile.toFile();
        List<String> result = new ArrayList<>();
        // WHEN
        FileToBufferUtil.gzFileReadIntoList(gzFile, result);
        // THEN
        assertEquals(SAMPLE_LINES, result, "The lines read from the gz file should match the original lines");
    }

    @Test
    void gzFileReadIntoList_throwsIOException_whenFileDoesNotExist() {
        // GIVEN
        File nonExistentFile = new File("nonexistent-" + UUID.randomUUID() + ".gz");
        List<String> result = new ArrayList<>();
        // WHEN / THEN
        assertThrows(IOException.class, () -> FileToBufferUtil.gzFileReadIntoList(nonExistentFile, result), "Calling gzFileReadIntoList with a non‑existent file should throw IOException");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validGzipFileProvider")
    void gzFileReadIntoList_validGzipFile(File file, List<String> initialList, List<String> expectedResult, String description) throws IOException {
        // WHEN
        FileToBufferUtil.gzFileReadIntoList(file, initialList);
        // THEN
        assertEquals(expectedResult, initialList, "The resulting list does not match the expected content.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("emptyGzipFileProvider")
    void gzFileReadIntoList_emptyGzipFile(File file, List<String> list, String description) throws IOException {
        // WHEN
        FileToBufferUtil.gzFileReadIntoList(file, list);
        // THEN
        assertTrue(list.isEmpty(), "List should remain empty when reading an empty gzip file.");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("nonGzipFileProvider")
    void gzFileReadIntoList_nonGzipFile(File file, String description) {
        List<String> list = new ArrayList<>();
        assertThrows(ZipException.class, () -> FileToBufferUtil.gzFileReadIntoList(file, list), description);
    }

    @Test
    void gzFileReadIntoList_nullFile_throwsNullPointerException() {
        List<String> list = new ArrayList<>();
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.gzFileReadIntoList(null, list), "Passing null as the file argument should result in NPE.");
    }

    @Test
    void gzFileReadIntoList_nullList_throwsNullPointerException() {
        File file = tempGzFile.toFile();
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.gzFileReadIntoList(file, null), "Passing null as the list argument should result in NPE.");
    }

    @Test
    void gzFileReadIntoList_fileNotFound_throwsFileNotFoundException() {
        File missing = new File("/tmp/non_existent.gz");
        List<String> list = new ArrayList<>();
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.gzFileReadIntoList(missing, list), "FileInputStream should throw FileNotFoundException for a missing file.");
    }

    @Test
    void gzFileReadIntoList_unreadableFile_throwsIOException(@TempDir Path tmpDir) throws IOException {
        Path unreadable = tmpDir.resolve("unreadable.gz");
        writeGzipFile(unreadable, List.of("data"));
        // Remove read permission – best‑effort, skip test on platforms that do not support it.
        File file = unreadable.toFile();
        boolean permissionChanged = file.setReadable(false, false);
        Assumptions.assumeTrue(permissionChanged, "Cannot make file unreadable on this platform; test skipped.");
        List<String> list = new ArrayList<>();
        assertThrows(IOException.class, () -> FileToBufferUtil.gzFileReadIntoList(file, list), "Reading an unreadable file should throw IOException.");
    }

    @Test
    void gzFileReadIntoList_directoryPath_throwsFileNotFoundException(@TempDir Path tmpDir) {
        Path dir = tmpDir.resolve("someDirectory");
        assertDoesNotThrow(() -> Files.createDirectory(dir));
        File directory = dir.toFile();
        List<String> list = new ArrayList<>();
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.gzFileReadIntoList(directory, list), "Passing a directory instead of a file should result in FileNotFoundException.");
    }

    @Test
    void gzFileReadIntoList_corruptedHeader_throwsZipException(@TempDir Path tmpDir) throws IOException {
        Path corrupted = tmpDir.resolve("corrupted_header.gz");
        // Write random bytes that do not conform to GZIP format.
        try (OutputStream os = Files.newOutputStream(corrupted)) {
            os.write(new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04 });
        }
        List<String> list = new ArrayList<>();
        assertThrows(ZipException.class, () -> FileToBufferUtil.gzFileReadIntoList(corrupted.toFile(), list), "Invalid GZIP header should cause ZipException.");
    }

    @Test
    void gzFileReadIntoList_truncatedGzip_throwsEOFException(@TempDir Path tmpDir) throws IOException {
        Path full = tmpDir.resolve("full.gz");
        writeGzipFile(full, List.of("some data"));
        // Truncate the file to simulate abrupt end.
        // remove last 5 bytes
        long truncatedSize = Files.size(full) - 5;
        try (RandomAccessFile raf = new RandomAccessFile(full.toFile(), "rw")) {
            raf.setLength(truncatedSize);
        }
        List<String> list = new ArrayList<>();
        assertThrows(EOFException.class, () -> FileToBufferUtil.gzFileReadIntoList(full.toFile(), list), "Reading a truncated gzip should raise EOFException.");
    }

    @Test
    void gzFileReadIntoList_unmodifiableList_throwsUnsupportedOperationException(@TempDir Path tmpDir) throws IOException {
        Path gz = tmpDir.resolve("valid_two_lines.gz");
        writeGzipFile(gz, List.of("first line", "second line"));
        List<String> immutable = Collections.unmodifiableList(new ArrayList<>());
        assertThrows(UnsupportedOperationException.class, () -> FileToBufferUtil.gzFileReadIntoList(gz.toFile(), immutable), "Adding to an unmodifiable list should raise UnsupportedOperationException.");
    }
}