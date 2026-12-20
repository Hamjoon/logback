package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_hasAtLeastOneWatchableFile_Test {

    private ConfigurationWatchList watchList;

    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh ConfigurationWatchList for each test
        watchList = new ConfigurationWatchList();
        // Create a temporary file that will be used in the positive test case
        tempFile = File.createTempFile("cwl-test-", ".xml");
        // Ensure the file actually exists on the filesystem
        assertTrue(tempFile.exists(), "Temporary file should exist before test execution");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the temporary file if it still exists
        if (tempFile != null && tempFile.exists()) {
            boolean deleted = tempFile.delete();
            // It's fine if deletion fails on some platforms; we just log it for debugging
            if (!deleted) {
                System.err.println("Warning: could not delete temporary file " + tempFile.getAbsolutePath());
            }
        }
    }

    @Test
    void hasAtLeastOneWatchableFile_returnsFalseWhenListIsEmpty() {
        // Given: a newly created ConfigurationWatchList with no files added
        // When:
        boolean result = watchList.hasAtLeastOneWatchableFile();
        // Then:
        assertFalse(result, "hasAtLeastOneWatchableFile() should return false when the watch list is empty");
    }

    @Test
    void hasAtLeastOneWatchableFile_returnsTrueWhenAtLeastOneFileIsAdded() throws Exception {
        // Given: a ConfigurationWatchList and a temporary file converted to a URL
        URL fileUrl = tempFile.toURI().toURL();
        // When: the URL is added to the watch list
        watchList.addToWatchList(fileUrl);
        // Then: the method should report that at least one watchable file exists
        assertTrue(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should return true after a file URL is added to the list");
    }

    @Test
    void hasAtLeastOneWatchableFile_returnsTrueWhenFileUrlAdded() throws Exception {
        // GIVEN: a file URL
        URL fileUrl = tempFile.toURI().toURL();
        // WHEN: the URL is added to the watch list
        watchList.addToWatchList(fileUrl);
        // THEN: the method reports at least one watchable file
        assertTrue(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should return true after a file URL is added");
    }

    @Test
    void hasAtLeastOneWatchableFile_staysFalseWhenNonFileUrlAdded() throws Exception {
        // GIVEN: an HTTP URL (non‑watchable for files)
        URL httpUrl = new URL("http://example.com/config.xml");
        // WHEN: the URL is added
        watchList.addToWatchList(httpUrl);
        // THEN: the result must still be false because no File was added
        assertFalse(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should remain false after adding a non‑file URL");
    }

    @Test
    void hasAtLeastOneWatchableFile_returnsTrueWhenMultipleFileUrlsAdded() throws Exception {
        // GIVEN: two distinct temporary files
        File secondTemp = File.createTempFile("cwl-test-second-", ".xml");
        try {
            URL firstUrl = tempFile.toURI().toURL();
            URL secondUrl = secondTemp.toURI().toURL();
            // WHEN: both URLs are added
            watchList.addToWatchList(firstUrl);
            watchList.addToWatchList(secondUrl);
            // THEN: the watch list contains at least one file
            assertTrue(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should return true after adding multiple file URLs");
        } finally {
            // clean up the second temporary file
            if (secondTemp.exists()) {
                secondTemp.delete();
            }
        }
    }

    @Test
    void hasAtLeastOneWatchableFile_returnsFalseAfterClear() throws Exception {
        // GIVEN: a file URL added
        watchList.addToWatchList(tempFile.toURI().toURL());
        assertTrue(watchList.hasAtLeastOneWatchableFile(), "Pre‑condition: should be true after adding a file URL");
        // WHEN: the watch list is cleared
        watchList.clear();
        // THEN: the method must return false again
        assertFalse(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should return false after clear()");
    }

    @Test
    void hasAtLeastOneWatchableFile_returnsTrueWhenDuplicateFileUrlAdded() throws Exception {
        // GIVEN: the same file URL added twice
        URL fileUrl = tempFile.toURI().toURL();
        watchList.addToWatchList(fileUrl);
        // duplicate
        watchList.addToWatchList(fileUrl);
        // THEN: the list is non‑empty, so the method returns true
        assertTrue(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should return true even when the same file URL is added twice");
    }

    @Test
    void hasAtLeastOneWatchableFile_ignoresNullUrl() {
        // GIVEN: a null URL
        // WHEN: addToWatchList is called with null (should not throw)
        assertDoesNotThrow(() -> watchList.addToWatchList(null), "addToWatchList(null) should not throw an exception");
        // THEN: the watch list remains empty
        assertFalse(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should remain false after adding null");
    }

    @Test
    void hasAtLeastOneWatchableFile_ignoresUnsupportedProtocol() throws Exception {
        // GIVEN: an FTP URL (unsupported protocol)
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        // WHEN: the URL is added
        watchList.addToWatchList(ftpUrl);
        // THEN: still no watchable files
        assertFalse(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should be false after adding an unsupported protocol URL");
    }

    @Test
    void hasAtLeastOneWatchableFile_handlesEncodedFileUrl() throws Exception {
        // GIVEN: a temporary file whose name contains a space (needs encoding)
        File encodedTemp = new File(tempFile.getParentFile(), "cwl encoded " + System.nanoTime() + ".xml");
        assertTrue(encodedTemp.createNewFile(), "Encoded temporary file should be created");
        try {
            // Build a file URL with encoded spaces (%20)
            String path = encodedTemp.getAbsolutePath().replace(File.separatorChar, '/');
            String encodedPath = URLEncoder.encode(path, StandardCharsets.UTF_8.name()).replace("+", // URLEncoder encodes spaces as '+', convert to %20
            "%20");
            URL encodedUrl = new URL("file", "", encodedPath);
            // WHEN: the encoded URL is added
            watchList.addToWatchList(encodedUrl);
            // THEN: the watch list recognises it as a watchable file
            assertTrue(watchList.hasAtLeastOneWatchableFile(), "hasAtLeastOneWatchableFile() should return true for a file URL containing encoded characters");
        } finally {
            // Clean up the extra temporary file
            if (encodedTemp.exists()) {
                encodedTemp.delete();
            }
        }
    }
}
