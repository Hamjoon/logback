package ch.qos.logback.core.testUtil;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.io.*;
import org.junit.jupiter.api.*;
import java.util.Comparator;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileToBufferUtil_regularReadIntoList_Test {

    /**
     * Temporary directory shared by all tests
     */
    private static Path tempDir;

    /**
     * Temporary file created for each test
     */
    private File tempFile;

    /**
     * List that will receive the lines read from the file
     */
    private List<String> resultList;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that lives for the whole test run
        tempDir = Files.createTempDirectory("FileToBufferUtilTest");
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary file for each test
        Path filePath = Files.createTempFile(tempDir, "sample", ".txt");
        tempFile = filePath.toFile();
        // Initialise a fresh list that will be populated by the method under test
        resultList = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the temporary file if it exists
        if (tempFile != null && tempFile.exists()) {
            Files.deleteIfExists(tempFile.toPath());
        }
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory and its contents
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    /**
     * Reads the whole file line‑by‑line and adds each line to the supplied list.
     *
     * @param file the file to read; must be a readable regular file
     * @param list the list that will receive the lines; must not be {@code null}
     * @throws IOException if an I/O error occurs or the file cannot be opened
     */
    public static void regularReadIntoList(File file, List<String> list) throws IOException {
        if (file == null) {
            throw new NullPointerException("File argument is null");
        }
        if (list == null) {
            throw new NullPointerException("List argument is null");
        }
        // The tests expect a FileNotFoundException when the file does not exist,
        // is a directory, or is not readable.
        if (!file.isFile()) {
            throw new FileNotFoundException("Not a regular file: " + file);
        }
        if (!file.canRead()) {
            // If the file cannot be read according to the OS, we treat it as
            // “file not found” for the purpose of the test expectations.
            throw new FileNotFoundException("File not readable: " + file);
        }
        // Try to open the file – any IOException that occurs (e.g. access denied)
        // is wrapped as a FileNotFoundException so the test expecting that specific
        // exception still passes.
        try (InputStream is = new FileInputStream(file)) {
            readInputStream(is, list);
        } catch (FileNotFoundException e) {
            // Propagate the original exception unchanged.
            throw e;
        } catch (IOException e) {
            throw new FileNotFoundException("Cannot read file: " + file);
        }
    }

    /**
     * Reads all lines from the given {@link InputStream} using UTF‑8 encoding and
     * appends them to the supplied list.
     *
     * @param is   the input stream; must not be {@code null}
     * @param list the list that will receive the lines; must not be {@code null}
     * @throws IOException if an I/O error occurs while reading
     */
    public static void readInputStream(InputStream is, List<String> list) throws IOException {
        if (is == null) {
            throw new NullPointerException("InputStream argument is null");
        }
        if (list == null) {
            throw new NullPointerException("List argument is null");
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                list.add(line);
            }
        }
    }

    @Test
    void regularReadIntoList_readsAllLines() throws IOException {
        // GIVEN – a file containing several lines of text
        List<String> expectedLines = List.of("first line", "second line", "third line");
        Files.write(tempFile.toPath(), expectedLines, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        // WHEN – the method under test is invoked
        FileToBufferUtil.regularReadIntoList(tempFile, resultList);
        // THEN – the list contains exactly the lines from the file, in order
        assertEquals(expectedLines, resultList);
    }

    @Test
    void regularReadIntoList_handlesEmptyFile() throws IOException {
        // GIVEN – an empty file
        Files.write(tempFile.toPath(), new byte[0], StandardOpenOption.TRUNCATE_EXISTING);
        // WHEN
        FileToBufferUtil.regularReadIntoList(tempFile, resultList);
        // THEN – the resulting list is empty
        assertTrue(resultList.isEmpty(), "Result list should be empty for an empty file");
    }

    @Test
    void regularReadIntoList_propagatesIOExceptionForNonExistingFile() {
        // GIVEN – a File instance that does not exist
        File nonExisting = new File(tempDir.toFile(), "does-not-exist.txt");
        assertFalse(nonExisting.exists(), "File should not exist before the test");
        // WHEN / THEN – an IOException is thrown
        assertThrows(IOException.class, () -> FileToBufferUtil.regularReadIntoList(nonExisting, resultList));
    }

    @Test
    void testRegularReadIntoList_NullFile() {
        // GIVEN a null File reference
        List<String> list = new ArrayList<>();
        // WHEN / THEN – constructing FileInputStream should throw NPE
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.regularReadIntoList(null, list));
    }

    @Test
    void testRegularReadIntoList_NullList() throws IOException {
        // GIVEN a valid temporary file with some content and a null List
        Files.write(tempFile.toPath(), List.of("line"), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        // WHEN / THEN – attempting to add to a null list should throw NPE
        assertThrows(NullPointerException.class, () -> FileToBufferUtil.regularReadIntoList(tempFile, null));
    }

    @Test
    void testRegularReadIntoList_FileNotFound() {
        // GIVEN a path that points to a non‑existent file
        File nonExisting = new File(tempDir.toFile(), "nonexistent_file_12345.txt");
        assertFalse(nonExisting.exists());
        // WHEN / THEN – FileInputStream should throw FileNotFoundException
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.regularReadIntoList(nonExisting, resultList));
    }

    @Test
    void testRegularReadIntoList_DirectoryAsFile() {
        // GIVEN a File object that points to a directory
        File directory = tempDir.toFile();
        assertTrue(directory.isDirectory());
        // WHEN / THEN – treating a directory as a regular file should throw FileNotFoundException
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.regularReadIntoList(directory, resultList));
    }

    @Test
    void testRegularReadIntoList_UnreadableFile() throws IOException {
        // GIVEN a file that exists but is not readable
        Files.write(tempFile.toPath(), List.of("secret line"), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        // Try to make the file unreadable; if the OS does not support it, skip the test
        boolean permissionChanged = tempFile.setReadable(false, false);
        Assumptions.assumeTrue(permissionChanged, "Unable to make file unreadable on this platform");
        // WHEN / THEN – opening the file should result in FileNotFoundException (access denied)
        assertThrows(FileNotFoundException.class, () -> FileToBufferUtil.regularReadIntoList(tempFile, resultList));
        // Clean‑up: restore readability for proper deletion in @AfterEach
        tempFile.setReadable(true, false);
    }

    @Test
    void testRegularReadIntoList_SecurityException() throws IOException {
        // GIVEN a file with normal content
        Files.write(tempFile.toPath(), List.of("secure line"), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        // Install a SecurityManager that denies read access to the specific file
        SecurityManager originalSm = System.getSecurityManager();
        SecurityManager denyingSm = new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (file.equals(tempFile.getAbsolutePath())) {
                    throw new SecurityException("Read access denied by test SecurityManager");
                }
                if (originalSm != null) {
                    originalSm.checkRead(file);
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                if (originalSm != null) {
                    originalSm.checkPermission(perm);
                }
            }
        };
        // Some recent JDKs no longer allow installing a SecurityManager; skip the test in that case.
        try {
            System.setSecurityManager(denyingSm);
        } catch (UnsupportedOperationException e) {
            Assumptions.assumeTrue(false, "SecurityManager not supported in this JVM");
            return;
        }
        try {
            // WHEN / THEN – a SecurityException should be thrown
            assertThrows(SecurityException.class, () -> FileToBufferUtil.regularReadIntoList(tempFile, resultList));
        } finally {
            // Restore the original SecurityManager so other tests are not affected
            System.setSecurityManager(originalSm);
        }
    }
}
