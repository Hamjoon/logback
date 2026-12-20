package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_setMainURL_Test {

    private ConfigurationWatchList watchList;

    @BeforeEach
    void setupBeforeEach() {
        watchList = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the watch list is cleared after each test to avoid cross‑test pollution.
        watchList.clear();
    }

    /**
     * Supplies a stream of arguments for {@link #setMainURL_withVariousFileURLs_addsFileToWatchList(URL, File)}.
     *
     * <p>Two temporary files are created with distinct extensions to ensure that
     * the method works for any file path.</p>
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> fileUrlProvider() throws IOException {
        // First temporary file
        File tmp1 = File.createTempFile("cwl-param-", ".xml");
        tmp1.deleteOnExit();
        URL url1 = tmp1.toURI().toURL();
        // Second temporary file
        File tmp2 = File.createTempFile("cwl-param-", ".properties");
        tmp2.deleteOnExit();
        URL url2 = tmp2.toURI().toURL();
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(url1, tmp1), org.junit.jupiter.params.provider.Arguments.of(url2, tmp2));
    }

    @Test
    void setMainURL_withNull_clearsMainURL_andLeavesWatchListsEmpty() {
        // Given – a watch list with no prior state (setupBeforeEach)
        // When
        watchList.setMainURL(null);
        // Then
        assertNull(watchList.getMainURL(), "mainURL should be null after setting null");
        assertTrue(watchList.emptyWatchLists(), "Both file and URL watch lists should be empty when mainURL is null");
    }

    @Test
    void setMainURL_withFileURL_addsFileToWatchList() throws IOException {
        // Given – a temporary file that will be converted to a file:// URL
        File tempFile = File.createTempFile("cwl-test-", ".xml");
        // ensure cleanup after JVM exit
        tempFile.deleteOnExit();
        URL fileUrl = tempFile.toURI().toURL();
        // Pre‑condition: watch list is empty
        assertTrue(watchList.emptyWatchLists(), "Pre‑condition: watch lists must be empty before invoking setMainURL");
        // When
        watchList.setMainURL(fileUrl);
        // Then
        // 1. The main URL stored should be exactly the URL we passed.
        assertEquals(fileUrl, watchList.getMainURL(), "The stored mainURL must match the URL supplied to setMainURL");
        // 2. The file should have been added to the file watch list.
        assertFalse(watchList.emptyWatchLists(), "Watch lists should no longer be empty after adding a watchable file URL");
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "Exactly one file should be present in the file watch list");
        File watchedFile = watchList.getCopyOfFileWatchList().get(0);
        assertEquals(tempFile.getAbsolutePath(), watchedFile.getAbsolutePath(), "The file added to the watch list must correspond to the original temporary file");
    }

    @Test
    void setMainURL_withHttpURL_doesNotAddFileButStoresURL() throws MalformedURLException {
        // Given – an HTTP URL (non‑file protocol)
        URL httpUrl = new URL("http://example.com/config.xml");
        // When
        watchList.setMainURL(httpUrl);
        // Then
        assertEquals(httpUrl, watchList.getMainURL(), "The stored mainURL must match the supplied HTTP URL");
        // The private addAsFileToWatch should ignore non‑watchable protocols,
        // therefore the file watch list stays empty.
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list must remain empty for non‑file protocols");
    }

    /**
     * Parameterized test covering several {@code file://} URLs.
     *
     * <p>Each case creates a temporary file, converts it to a {@code file://}
     * URL, invokes {@code setMainURL}, and then checks that the file appears
     * exactly once in the watch list.</p>
     */
    @ParameterizedTest(name = "[{index}] setMainURL with file URL {0}")
    @MethodSource("fileUrlProvider")
    void setMainURL_withVariousFileURLs_addsFileToWatchList(URL fileUrl, File expectedFile) {
        // Pre‑condition: watch list must be empty
        assertTrue(watchList.emptyWatchLists(), "Pre‑condition: watch lists must be empty before invoking setMainURL");
        // When
        watchList.setMainURL(fileUrl);
        // Then
        assertEquals(fileUrl, watchList.getMainURL(), "The stored mainURL must match the supplied file URL");
        assertFalse(watchList.emptyWatchLists(), "Watch lists should not be empty after adding a watchable file URL");
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "Exactly one file should be present in the file watch list");
        File watchedFile = watchList.getCopyOfFileWatchList().get(0);
        assertEquals(expectedFile.getAbsolutePath(), watchedFile.getAbsolutePath(), "The file added to the watch list must correspond to the expected temporary file");
    }
}
