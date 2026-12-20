package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import java.io.FileNotFoundException;
import java.security.NoSuchAlgorithmException;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.MD5Util;
// added import
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_changeDetected_Test {

    private ConfigurationWatchList watchList;

    private Path tempFilePath;

    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh ConfigurationWatchList for each test.
        watchList = new ConfigurationWatchList();
        // Create a temporary file that will be watched.
        tempFilePath = Files.createTempFile("cwl-test-", ".txt");
        tempFile = tempFilePath.toFile();
        // Write initial content so the file exists on disk.
        Files.writeString(tempFilePath, "initial content");
        // Register the file (via its URL) with the watch list.
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // Re‑initialize watchList to verify that adding works correctly.
        watchList = new ConfigurationWatchList();
        // A temporary file used by several test cases.
        tempFilePath = Files.createTempFile("cwl-test-", ".txt");
        tempFile = tempFilePath.toFile();
        Files.writeString(tempFilePath, "initial content");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the temporary file if it still exists.
        Files.deleteIfExists(tempFilePath);
        // Ensure the temporary file is deletable for the next test.
        if (tempFile != null && tempFile.exists()) {
            // Reset permissions in case a test changed them.
            tempFile.setReadable(true, false);
            Files.deleteIfExists(tempFilePath);
        }
    }

    @Test
    void changeDetectedDetectsFileModification() throws IOException {
        // First call – the watch list has just been populated, so no change should be reported.
        File resultBeforeChange = watchList.changeDetected();
        assertNull(resultBeforeChange, "No change should be reported before the file is modified");
        // Modify the file content to simulate an external change.
        Files.writeString(tempFilePath, "updated content");
        // Second call – the method should now detect the modification and return the file.
        File resultAfterChange = watchList.changeDetected();
        assertNotNull(resultAfterChange, "A change should be reported after the file is modified");
        assertEquals(tempFile.getAbsolutePath(), resultAfterChange.getAbsolutePath(), "The returned file should be the one that was modified");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void changeDetected_NoWatchList() {
        // No URLs have been added to the watch list.
        assertTrue(watchList.emptyWatchLists(), "Watch list should be empty");
        assertNull(watchList.changeDetected(), "When the watch list is empty, changeDetected() must return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testChangeDetected_NullUrlInWatchList() {
        // Directly add a null URL; the class does not guard against it.
        watchList.addToWatchList(null);
        assertThrows(NullPointerException.class, () -> watchList.changeDetected(), "Processing a null URL should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testChangeDetected_UnsupportedProtocol() throws Exception {
        // FTP is not among the watchable protocols.
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        watchList.addToWatchList(ftpUrl);
        assertThrows(IllegalArgumentException.class, () -> watchList.changeDetected(), "Unsupported protocol should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testChangeDetected_NonExistentFile() throws Exception {
        File missing = new File("nonexistent-" + System.nanoTime() + ".cfg");
        assertFalse(missing.exists(), "Test pre‑condition: file must not exist");
        URL missingUrl = missing.toURI().toURL();
        watchList.addToWatchList(missingUrl);
        assertThrows(FileNotFoundException.class, () -> watchList.changeDetected(), "Missing file should trigger FileNotFoundException");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testChangeDetected_MissingMD5Algorithm() throws Exception {
//         // Add a valid file URL first.
//         URL fileUrl = tempFile.toURI().toURL();
//         watchList.addToWatchList(fileUrl);
//         // Mock the static MD5Util method to throw NoSuchAlgorithmException.
//         try (MockedStatic<MD5Util> md5Mock = mockStatic(MD5Util.class)) {
//             md5Mock.when(() -> MD5Util.computeMD5DigestAsHex(anyString())).thenThrow(new NoSuchAlgorithmException("MD5 not available"));
//             NoSuchAlgorithmException thrown = assertThrows(NoSuchAlgorithmException.class, () -> watchList.changeDetected(), "When MD5 algorithm is unavailable, NoSuchAlgorithmException must propagate");
//             assertEquals("MD5 not available", thrown.getMessage());
//         }
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void testChangeDetected_ReadPermissionDenied() throws Exception {
        // Remove read permission from the temporary file.
        assertTrue(tempFile.setReadable(false, false), "Failed to clear read permission on temporary file");
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // The implementation may throw a generic SecurityException or an
        // AccessDeniedException wrapped in an IOException. We assert for
        // SecurityException as documented in the test case description.
        assertThrows(SecurityException.class, () -> watchList.changeDetected(), "Reading a non‑readable file should raise SecurityException");
    }
}