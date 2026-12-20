package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

// retained for consistency with the template
@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_setMainURL_Test {

    private ConfigurationWatchList watchList;

    // used only by the non‑null test
    private File tempFile;

    // used by the directory test
    private File tempDir;

    @BeforeEach
    void setupBeforeEach() {
        watchList = new ConfigurationWatchList();
        tempFile = null;
        tempDir = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up any temporary file or directory created during a test.
        if (tempFile != null && tempFile.exists()) {
            assertTrue(tempFile.delete(), "Failed to delete temporary file");
        }
        if (tempDir != null && tempDir.exists()) {
            // delete recursively if needed
            deleteRecursively(tempDir);
        }
    }

    /**
     * Helper to delete a directory recursively.
     */
    private void deleteRecursively(File f) {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        assertTrue(f.delete(), "Failed to delete " + f.getAbsolutePath());
    }

    @Test
    void setMainURL_nullShouldLeaveMainURLNullAndWatchListEmpty() {
        // Given
        assertNull(watchList.getMainURL(), "pre‑condition: mainURL should be null");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "pre‑condition: watch list should be empty");
        // When
        watchList.setMainURL(null);
        // Then
        assertNull(watchList.getMainURL(), "mainURL must remain null after setting null");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "watch list must stay empty when mainURL is null");
    }

    @Test
    void setMainURL_nonNullFileURLAddsFileToWatchList() throws IOException {
        // Given: a temporary file and its URL
        tempFile = File.createTempFile("cwl-test-", ".txt");
        // Write something so the file really exists on disk
        assertTrue(tempFile.exists(), "temporary file must exist");
        URL fileUrl = tempFile.toURI().toURL();
        // Ensure initial state is clean
        assertNull(watchList.getMainURL(), "pre‑condition: mainURL should be null");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "pre‑condition: watch list should be empty");
        // When
        watchList.setMainURL(fileUrl);
        // Then
        assertEquals(fileUrl, watchList.getMainURL(), "mainURL must be set to the URL that was passed");
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "watch list must contain exactly one entry after setting a non‑null URL");
        File watchedFile = watchList.getCopyOfFileWatchList().get(0);
        // The file returned by the watch list should represent the same pathname as the temp file.
        assertEquals(tempFile.getAbsolutePath(), watchedFile.getAbsolutePath(), "the file added to the watch list must correspond to the URL's file");
    }

    @Test
    void setMainURL_overwritesPreviousMainURLAndWatchList() throws MalformedURLException {
        // Given: first URL
        File firstFile = new File("first.xml");
        URL firstUrl = firstFile.toURI().toURL();
        watchList.setMainURL(firstUrl);
        assertEquals(firstUrl, watchList.getMainURL());
        assertEquals(1, watchList.getCopyOfFileWatchList().size());
        // When: set a different URL
        File secondFile = new File("second.xml");
        URL secondUrl = secondFile.toURI().toURL();
        watchList.setMainURL(secondUrl);
        // Then: the mainURL must be the second one and the watch list must contain only the second file
        assertEquals(secondUrl, watchList.getMainURL(), "mainURL should be replaced by the new URL");
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "watch list should contain only the latest file");
        File watched = watchList.getCopyOfFileWatchList().get(0);
        assertEquals(secondFile.getName(), watched.getName(), "the file in the watch list must correspond to the second URL");
    }

    @Test
    void setMainURL_fileURLWithEncodedCharacters_isDecodedCorrectly() throws IOException {
        // Given: a temporary file whose name contains a space
        tempFile = File.createTempFile("my config file", ".xml");
        assertTrue(tempFile.exists(), "temporary file must exist");
        // Build a file URL with spaces encoded as %20
        String encodedPath = tempFile.getAbsolutePath().replace(File.separatorChar, '/').replace(" ", "%20");
        URL encodedUrl = new URL("file", "", "/" + encodedPath);
        // When
        watchList.setMainURL(encodedUrl);
        // Then
        assertEquals(encodedUrl, watchList.getMainURL(), "mainURL must be the exact URL instance supplied");
        List<File> watchListFiles = watchList.getCopyOfFileWatchList();
        assertEquals(1, watchListFiles.size(), "watch list should contain exactly one entry");
        File watched = watchListFiles.get(0);
        // The path should be decoded (i.e., contain the space character)
        assertEquals(tempFile.getAbsolutePath(), watched.getAbsolutePath(), "the file added to the watch list must have its path decoded correctly");
    }

    @Test
    void setMainURL_nonFileProtocol_httpDoesNotAddFileToWatchList() throws MalformedURLException {
        // Given
        URL httpUrl = new URL("http://example.com/config.xml");
        // When
        watchList.setMainURL(httpUrl);
        // Then
        assertEquals(httpUrl, watchList.getMainURL(), "mainURL should store the supplied non‑file URL");
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "watch list must remain empty for a non‑file protocol URL");
    }

    @Test
    void setMainURL_multipleInvocations_accumulateFiles() throws IOException {
        // Given: first temporary file
        File first = File.createTempFile("first-", ".xml");
        URL firstUrl = first.toURI().toURL();
        // When: first call
        watchList.setMainURL(firstUrl);
        // Then: verify state after first call
        assertEquals(firstUrl, watchList.getMainURL(), "after first call, mainURL must be the first URL");
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "after first call, watch list size must be 1");
        assertEquals(first.getAbsolutePath(), watchList.getCopyOfFileWatchList().get(0).getAbsolutePath(), "first file must be present in the watch list");
        // Given: second temporary file
        File second = File.createTempFile("second-", ".xml");
        URL secondUrl = second.toURI().toURL();
        // When: second call
        watchList.setMainURL(secondUrl);
        // Then: verify accumulation
        assertEquals(secondUrl, watchList.getMainURL(), "after second call, mainURL must be the second URL");
        assertEquals(2, watchList.getCopyOfFileWatchList().size(), "watch list must contain both files after two invocations");
        // Preserve insertion order
        assertEquals(first.getAbsolutePath(), watchList.getCopyOfFileWatchList().get(0).getAbsolutePath(), "first file should remain at index 0");
        assertEquals(second.getAbsolutePath(), watchList.getCopyOfFileWatchList().get(1).getAbsolutePath(), "second file should be added at index 1");
        // Clean up temporary files created inside the test
        assertTrue(first.delete(), "cleanup first temporary file");
        assertTrue(second.delete(), "cleanup second temporary file");
    }

    @Test
    void setMainURL_directoryURL_isAddedToWatchList() throws IOException {
        // Given: a temporary directory
        tempDir = new File(System.getProperty("java.io.tmpdir"), "cwl-dir-" + System.nanoTime());
        assertTrue(tempDir.mkdir(), "temporary directory must be created");
        URL dirUrl = tempDir.toURI().toURL();
        // When
        watchList.setMainURL(dirUrl);
        // Then
        assertEquals(dirUrl, watchList.getMainURL(), "mainURL must be the directory URL");
        List<File> files = watchList.getCopyOfFileWatchList();
        assertEquals(1, files.size(), "watch list should contain exactly one entry for the directory");
        assertEquals(tempDir.getAbsolutePath(), files.get(0).getAbsolutePath(), "the added File must represent the directory path");
    }

    @Test
    void setMainURL_unsupportedProtocol_ftpThrowsIllegalArgumentException() throws MalformedURLException {
        // Given
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        // When / Then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> watchList.setMainURL(ftpUrl), "Unsupported protocol should cause IllegalArgumentException");
        assertTrue(thrown.getMessage().toLowerCase().contains("ftp"), "exception message should mention the unsupported protocol");
    }

    @Test
    void setMainURL_malformedPercentEncodingThrowsIllegalArgumentException() throws MalformedURLException {
        // The URL constructor accepts the string, but the conversion to File should fail.
        URL malformedUrl = new URL("file:/tmp/bad%ZZconfig.xml");
        // When / Then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> watchList.setMainURL(malformedUrl), "Malformed percent‑encoding should cause IllegalArgumentException");
        assertTrue(thrown.getMessage().toLowerCase().contains("percent"), "exception message should refer to percent‑encoding");
    }
}
