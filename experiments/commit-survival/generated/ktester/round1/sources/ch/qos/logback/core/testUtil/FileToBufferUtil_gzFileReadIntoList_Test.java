package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPOutputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.file.attribute.PosixFilePermission;
import java.util.stream.Stream;

class FileToBufferUtil_gzFileReadIntoList_Test {

    private Path tempGzFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary .gz file with known content (two lines) – used by the
        // legacy test method `testGzFileReadIntoList_readsAllLines`.
        tempGzFile = Files.createTempFile("test", ".gz");
        try (OutputStream fos = Files.newOutputStream(tempGzFile);
            GZIPOutputStream gzos = new GZIPOutputStream(fos);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gzos))) {
            writer.write("first line");
            writer.newLine();
            writer.write("second line");
            writer.newLine();
        }
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file(s) created during a test
        if (tempGzFile != null) {
            Files.deleteIfExists(tempGzFile);
        }
        // Delete any additional temporary files/directories that may have been created
        // by the parameterized tests (they are stored in the system temp directory and
        // are removed automatically on JVM exit, but we try to be tidy).
    }

    /**
     * Provides arguments for the normal‑operation tests.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>a {@link Path} to a temporary gzip file</li>
     *   <li>the expected list of strings after reading</li>
     *   <li>a description for readability (used only in the test name)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalOperationProvider() throws IOException {
        // 1. sample.gz – three lines
        Path sample = createGzFile(List.of("first line", "second line", "third line"));
        // 2. empty.gz – zero bytes after the gzip header
        Path empty = createGzFile(Collections.emptyList());
        // 3. large.gz – 1000 lines (line 0 … line 999)
        List<String> thousand = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            thousand.add("line " + i);
        }
        Path large = createGzFile(thousand);
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(sample, List.of("first line", "second line", "third line"), "sample.gz – three lines"), org.junit.jupiter.params.provider.Arguments.of(empty, Collections.emptyList(), "empty.gz – no content"), org.junit.jupiter.params.provider.Arguments.of(large, thousand, "large.gz – 1000 lines"));
    }

    /**
     * Creates a temporary gzip file containing the supplied lines (each line terminated by {@code \n}).
     *
     * @param lines the lines to write into the gzip file; may be empty
     * @return the {@link Path} to the created gzip file
     * @throws IOException if an I/O error occurs while creating the file
     */
    private static Path createGzFile(List<String> lines) throws IOException {
        Path gzPath = Files.createTempFile("gzFileReadIntoList_", ".gz");
        try (OutputStream fos = Files.newOutputStream(gzPath);
            GZIPOutputStream gzos = new GZIPOutputStream(fos);
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(gzos))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
        // Schedule deletion on JVM exit – ensures cleanup even if a test forgets to delete.
        gzPath.toFile().deleteOnExit();
        return gzPath;
    }

    @Test
    void testGzFileReadIntoList_readsAllLines() throws IOException {
        // given
        File gzFile = tempGzFile.toFile();
        List<String> result = new ArrayList<>();
        // when
        FileToBufferUtil.gzFileReadIntoList(gzFile, result);
        // then
        assertEquals(2, result.size(), "The list should contain exactly two lines");
        assertEquals("first line", result.get(0));
        assertEquals("second line", result.get(1));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalOperationProvider")
    void testGzFileReadIntoList_normalOperation(Path gzPath, List<String> expected, String _description) throws IOException {
        // given
        File gzFile = gzPath.toFile();
        List<String> result = new ArrayList<>();
        // when
        FileToBufferUtil.gzFileReadIntoList(gzFile, result);
        // then
        assertEquals(expected.size(), result.size(), "Result list size should match expected size");
        assertIterableEquals(expected, result, "Result list content should be exactly as expected");
    }

    @Test
    void testGzFileReadIntoList_nullFile_throwsNPE() {
        // given
        File nullFile = null;
        List<String> list = new ArrayList<>();
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.gzFileReadIntoList(nullFile, list), "Passing a null File should throw NullPointerException");
    }

    @Test
    void testGzFileReadIntoList_nullList_throwsNPE() throws IOException {
        // given
        // reuse the temporary gzip file created in @BeforeEach
        File gzFile = tempGzFile.toFile();
        List<String> nullList = null;
        // when / then
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.gzFileReadIntoList(gzFile, nullList), "Passing a null List should throw NullPointerException");
    }

    @Test
    void testGzFileReadIntoList_nonExistentFile_throwsFileNotFoundException() {
        // given
        File nonExistent = new File("src/test/resources/does_not_exist.gz");
        List<String> result = new ArrayList<>();
        // when / then
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.gzFileReadIntoList(nonExistent, result), "Non‑existent file should cause FileNotFoundException");
    }

    @Test
    void testGzFileReadIntoList_directoryInsteadOfFile_throwsFileNotFoundException() throws IOException {
        // given
        Path dir = Files.createTempDirectory("gzDir");
        File directory = dir.toFile();
        List<String> result = new ArrayList<>();
        try {
            // when / then
            assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.gzFileReadIntoList(directory, result), "Providing a directory should cause FileNotFoundException");
        } finally {
            Files.deleteIfExists(dir);
        }
    }

    @Test
    void testGzFileReadIntoList_notAGzipFile_throwsIOException() throws IOException {
        // given: create a plain text file (no compression)
        Path plain = Files.createTempFile("plain", ".txt");
        Files.writeString(plain, "just some text");
        File plainFile = plain.toFile();
        List<String> result = new ArrayList<>();
        try {
            // when / then
            assertThrows(IOException.class, () -> FileToBufferUtil.gzFileReadIntoList(plainFile, result), "A non‑gzip file should cause IOException (ZipException)");
        } finally {
            Files.deleteIfExists(plain);
        }
    }

    @Test
    void testGzFileReadIntoList_unreadableFile_throwsSecurityException() throws IOException {
        // This test attempts to simulate a SecurityManager denial by making the file
        // unreadable via file permissions. On platforms that do not support POSIX
        // permissions (e.g., Windows) the test is skipped.
        Path unreadable = Files.createTempFile("unreadable", ".gz");
        createGzFile(List.of("cannot read this"));
        // Restrict read permission (POSIX only)
        try {
            Set<PosixFilePermission> perms = Files.getPosixFilePermissions(unreadable);
            perms.remove(PosixFilePermission.OWNER_READ);
            Files.setPosixFilePermissions(unreadable, perms);
        } catch (UnsupportedOperationException e) {
            // Platform does not support POSIX permissions – skip the test.
            Assumptions.assumeTrue(false, "POSIX file permissions not supported on this platform; skipping unreadable‑file test.");
        }
        File file = unreadable.toFile();
        List<String> result = new ArrayList<>();
        try {
            assertThrows(SecurityException.class, () -> FileToBufferUtil.gzFileReadIntoList(file, result), "Unreadable file should cause SecurityException");
        } finally {
            // Restore permission so the temp file can be deleted
            try {
                Set<PosixFilePermission> perms = Files.getPosixFilePermissions(unreadable);
                perms.add(PosixFilePermission.OWNER_READ);
                Files.setPosixFilePermissions(unreadable, perms);
            } catch (Exception ignored) {
            }
            Files.deleteIfExists(unreadable);
        }
    }

    @Test
    void testGzFileReadIntoList_corruptedGzip_throwsIOException() throws IOException {
        // given: create a valid gzip file and then corrupt its bytes
        Path corrupted = Files.createTempFile("corrupted", ".gz");
        createGzFile(List.of("valid line"));
        // Overwrite with random bytes after the header to break CRC
        try (RandomAccessFile raf = new RandomAccessFile(corrupted.toFile(), "rw")) {
            // Move to the middle of the file and write garbage
            long length = raf.length();
            long pos = Math.max(10, length / 2);
            raf.seek(pos);
            raf.writeBytes("garbage-garbage-garbage");
        }
        File file = corrupted.toFile();
        List<String> result = new ArrayList<>();
        try {
            assertThrows(IOException.class, () -> FileToBufferUtil.gzFileReadIntoList(file, result), "Corrupted gzip content should cause IOException during read");
        } finally {
            Files.deleteIfExists(corrupted);
        }
    }
}
