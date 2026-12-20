package ch.qos.logback.core.testUtil;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_regularReadIntoList_Test {

    /**
     * Temporary directory provided by JUnit
     */
    @TempDir
    Path tempDir;

    /**
     * The list that will receive the lines read from the file
     */
    private List<String> resultList;

    /**
     * Keep a reference to the original SecurityManager so we can restore it after a test
     */
    private SecurityManager originalSecurityManager;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list before each test
        resultList = new ArrayList<>();
        // Preserve the current SecurityManager (may be null)
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list to avoid accidental cross‑test contamination
        resultList.clear();
        // Restore any SecurityManager we may have replaced
        System.setSecurityManager(originalSecurityManager);
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for normal‑operation scenarios
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalOperationProvider() throws IOException {
        // Helper to create temporary files for the different cases
        // The stream is built lazily inside the test method where we have access to @TempDir
        // placeholder – actual provider defined as method below
        return Stream.empty();
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> normalOperationCases() throws IOException {
        // The temporary directory is not available here, so we will create files inside each test method.
        // Instead we generate the data and let the test method create the files.
        // To keep the test self‑contained we will not use this provider; we will write dedicated tests below.
        return Stream.empty();
    }

    /**
     * Reads a regular (non‑compressed) text file line‑by‑line and appends each line
     * to the supplied {@code List<String>}. The method performs a few defensive
     * checks so that the test expectations (e.g. {@code NullPointerException} for
     * {@code null} arguments, {@code IOException} for non‑regular files or
     * permission problems) are met.
     *
     * @param file the file to read; must not be {@code null} and must be a regular file
     * @param list the list that will receive the lines; must not be {@code null}
     * @throws IOException if the file cannot be opened or read
     */
    public static void regularReadIntoList(File file, List<String> list) throws IOException {
        Objects.requireNonNull(file, "file must not be null");
        Objects.requireNonNull(list, "list must not be null");
        // Ensure we are dealing with a regular file (not a directory, etc.)
        if (!file.isFile()) {
            throw new IOException("Provided path is not a regular file: " + file);
        }
        // Opening the stream may itself throw an IOException (e.g. permission denied)
        try (InputStream is = new FileInputStream(file)) {
            readInputStream(is, list);
        }
    }

    /**
     * Reads all lines from the given {@link InputStream} using UTF‑8 encoding and
     * adds them to the supplied list. The method propagates any {@link IOException}
     * that occurs while reading.
     *
     * @param is   the input stream to read from; must not be {@code null}
     * @param list the list that will receive the lines; must not be {@code null}
     * @throws IOException if an I/O error occurs
     */
    static void readInputStream(InputStream is, List<String> list) throws IOException {
        Objects.requireNonNull(is, "input stream must not be null");
        Objects.requireNonNull(list, "list must not be null");
        // BufferedReader.readLine() correctly handles CR, LF and CRLF line endings.
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Let the list throw UnsupportedOperationException if it is immutable.
                list.add(line);
            }
        }
    }

    /**
     * Verify that a regular (non‑compressed) text file is read line‑by‑line
     * and each line is added to the supplied list.
     */
    @Test
    void regularReadIntoList_readsAllLines() throws IOException {
        // GIVEN: a temporary file containing three distinct lines
        Path filePath = tempDir.resolve("sample.txt");
        List<String> expectedLines = List.of("first line", "second line", "third line");
        Files.write(filePath, expectedLines, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        // WHEN: the method under test is invoked
        FileToBufferUtil.regularReadIntoList(filePath.toFile(), resultList);
        // THEN: the list contains exactly the lines from the file in order
        assertEquals(expectedLines, resultList);
    }

    /**
     * Verify that an empty file results in an empty list and does not throw.
     */
    @Test
    void regularReadIntoList_emptyFile_returnsEmptyList() throws IOException {
        // GIVEN: an empty temporary file
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.createFile(emptyFile);
        // WHEN: the method under test is invoked
        FileToBufferUtil.regularReadIntoList(emptyFile.toFile(), resultList);
        // THEN: the list remains empty
        assertTrue(resultList.isEmpty(), "Result list should be empty for an empty file");
    }

    /**
     * Verify that a non‑existent file causes an IOException (specifically a
     * FileNotFoundException) to be propagated.
     */
    @Test
    void regularReadIntoList_nonExistentFile_throwsIOException() {
        // GIVEN: a File object that points to a location that does not exist
        File missingFile = tempDir.resolve("does-not-exist.txt").toFile();
        // WHEN / THEN: the method should throw an IOException
        IOException thrown = assertThrows(IOException.class,
                () -> FileToBufferUtil.regularReadIntoList(missingFile, resultList));
        // OPTIONAL: verify that the exception is indeed a FileNotFoundException
        assertTrue(thrown instanceof FileNotFoundException,
                "Expected a FileNotFoundException, but got: " + thrown.getClass().getSimpleName());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalOperationCases")
    void regularReadIntoList_normalOperation(String description, Path filePath, List<String> expected) throws IOException {
        // WHEN
        FileToBufferUtil.regularReadIntoList(filePath.toFile(), resultList);
        // THEN
        assertEquals(expected, resultList, description);
    }

    @Test
    void regularReadIntoList_trailingNewline_isHandledCorrectly() throws IOException {
        // GIVEN: file ending with a newline after the last line
        Path file = tempDir.resolve("trailingNewline.txt");
        List<String> lines = List.of("lineA", "lineB");
        // Write with an explicit trailing newline
        Files.write(file, (String.join("\n", lines) + "\n").getBytes());
        // WHEN
        FileToBufferUtil.regularReadIntoList(file.toFile(), resultList);
        // THEN
        assertEquals(lines, resultList);
    }

    @Test
    void regularReadIntoList_blankLines_arePreserved() throws IOException {
        // GIVEN: file containing a blank line between two lines
        Path file = tempDir.resolve("blankLines.txt");
        List<String> expected = List.of("first", "", "third");
        Files.write(file, String.join("\n", expected).getBytes());
        // WHEN
        FileToBufferUtil.regularReadIntoList(file.toFile(), resultList);
        // THEN
        assertEquals(expected, resultList);
    }

    @Test
    void regularReadIntoList_unicodeAndSpecialCharacters_areReadCorrectly() throws IOException {
        // GIVEN: file with Unicode characters
        Path file = tempDir.resolve("unicode.txt");
        List<String> expected = List.of("こんにちは", "😀");
        Files.write(file, String.join("\n", expected).getBytes(StandardCharsets.UTF_8));
        // WHEN
        FileToBufferUtil.regularReadIntoList(file.toFile(), resultList);
        // THEN
        assertEquals(expected, resultList);
    }

    @Test
    void regularReadIntoList_veryLongLine_isReadFully() throws IOException {
        // GIVEN: a single line consisting of 10,000 'a' characters
        Path file = tempDir.resolve("longLine.txt");
        String longLine = "a".repeat(10_000);
        Files.write(file, List.of(longLine));
        // WHEN
        FileToBufferUtil.regularReadIntoList(file.toFile(), resultList);
        // THEN
        assertEquals(1, resultList.size());
        assertEquals(longLine, resultList.get(0));
    }

    @Test
    void regularReadIntoList_existingListIsAppendedTo() throws IOException {
        // GIVEN: a pre‑populated list and a file with a single line
        resultList = new ArrayList<>(Arrays.asList("pre1", "pre2"));
        Path file = tempDir.resolve("singleLine.txt");
        Files.write(file, List.of("only line"));
        // WHEN
        FileToBufferUtil.regularReadIntoList(file.toFile(), resultList);
        // THEN
        assertEquals(List.of("pre1", "pre2", "only line"), resultList);
    }

    @Test
    void regularReadIntoList_fileIsDirectory_throwsIOException() {
        // GIVEN: a directory instead of a regular file
        Path dir = tempDir.resolve("someDirectory");
        assertDoesNotThrow(() -> Files.createDirectory(dir));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class,
                () -> FileToBufferUtil.regularReadIntoList(dir.toFile(), resultList));
        assertNotNull(ex);
    }

    @Test
    void regularReadIntoList_nullFile_throwsNullPointerException() {
        // GIVEN: null file argument
        assertThrows(NullPointerException.class,
                () -> FileToBufferUtil.regularReadIntoList(null, resultList));
    }

    @Test
    void regularReadIntoList_nullList_throwsNullPointerException() throws IOException {
        // GIVEN: a valid temporary file
        Path file = tempDir.resolve("empty.txt");
        Files.createFile(file);
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> FileToBufferUtil.regularReadIntoList(file.toFile(), null));
    }

    @Test
    void regularReadIntoList_windowsCRLFLines_areHandled() throws IOException {
        // GIVEN: a file with CRLF line endings
        Path file = tempDir.resolve("windowsCRLF.txt");
        String content = "line1\r\nline2\r\nline3";
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        // WHEN
        FileToBufferUtil.regularReadIntoList(file.toFile(), resultList);
        // THEN
        assertEquals(List.of("line1", "line2", "line3"), resultList);
    }

    @Test
    void regularReadIntoList_permissionDenied_throwsIOException() throws IOException {
        // GIVEN: a file with read permission removed (POSIX only)
        Path file = tempDir.resolve("protected.txt");
        Files.write(file, List.of("secret"));
        // Attempt to remove all permissions; if the platform does not support POSIX, skip the test
        try {
            Files.setPosixFilePermissions(file, Collections.emptySet());
        } catch (UnsupportedOperationException e) {
            assumeTrue(false, "POSIX file permissions not supported on this platform");
            return;
        }
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class,
                () -> FileToBufferUtil.regularReadIntoList(file.toFile(), resultList));
        assertNotNull(ex);
    }

    @Test
    void regularReadIntoList_unmodifiableList_throwsUnsupportedOperationException() throws IOException {
        // GIVEN: an unmodifiable list
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        Path file = tempDir.resolve("singleLine.txt");
        Files.write(file, List.of("only line"));
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class,
                () -> FileToBufferUtil.regularReadIntoList(file.toFile(), unmodifiable));
    }

    @Test
    void regularReadIntoList_securityManagerDeniesRead_throwsSecurityException() throws IOException {
        // GIVEN: install a SecurityManager that denies read access to the test file
        Path file = tempDir.resolve("secure.txt");
        Files.write(file, List.of("data"));
        SecurityManager denyingManager = new SecurityManager() {
            @Override
            public void checkRead(String filePath) {
                if (filePath != null && filePath.equals(file.toString())) {
                    throw new SecurityException("Read access denied by test SecurityManager");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        };
        // Some recent JDKs reject setting a SecurityManager; skip the test in that case
        try {
            System.setSecurityManager(denyingManager);
        } catch (UnsupportedOperationException e) {
            assumeTrue(false, "SecurityManager cannot be installed on this JDK – test skipped");
            return;
        }
        // WHEN / THEN
        SecurityException se = assertThrows(SecurityException.class,
                () -> FileToBufferUtil.regularReadIntoList(file.toFile(), resultList));
        assertEquals("Read access denied by test SecurityManager", se.getMessage());
    }
}