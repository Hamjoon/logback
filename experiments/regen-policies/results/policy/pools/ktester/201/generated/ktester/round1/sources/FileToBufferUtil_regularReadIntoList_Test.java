package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.io.FileNotFoundException;
import java.util.Comparator;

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
                // delegate to default checks for everything else
                if (originalSm != null) {
                    originalSm.checkRead(file);
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
                if (originalSm != null) {
                    originalSm.checkPermission(perm);
                }
            }
        };
        System.setSecurityManager(denyingSm);
        try {
            // WHEN / THEN – a SecurityException should be thrown
            assertThrows(SecurityException.class, () -> FileToBufferUtil.regularReadIntoList(tempFile, resultList));
        } finally {
            // Restore the original SecurityManager so other tests are not affected
            System.setSecurityManager(originalSm);
        }
    }
}
