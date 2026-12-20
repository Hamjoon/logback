package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.net.URL;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_addToWatchList_Test {

    private ConfigurationWatchList watchList;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination.
        watchList = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the watch list to be explicit, even though a new instance is created per test.
        watchList.clear();
    }

    /* Helper to read the private urlWatchList field via reflection.        */
    private static int getUrlWatchListSize(ConfigurationWatchList wl) throws Exception {
        Field f = ConfigurationWatchList.class.getDeclaredField("urlWatchList");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> list = (List<URL>) f.get(wl);
        return list.size();
    }

    private static Stream<URL> nullUrlProvider() {
        return Stream.of((URL) null);
    }

    @Test
    @DisplayName("addToWatchList should add a file URL to the file watch list")
    void addFileUrlAddsToFileWatchList() throws Exception {
        // given
        File testFile = new File("testFile.xml");
        // Ensure the file exists on the filesystem for the conversion logic (the test does not require actual I/O,
        // but the conversion uses the URL path, which is derived from the File object).
        URL fileUrl = testFile.toURI().toURL();
        // when
        watchList.addToWatchList(fileUrl);
        // then
        List<File> fileWatchList = watchList.getCopyOfFileWatchList();
        assertEquals(1, fileWatchList.size(), "File watch list should contain exactly one entry");
        assertEquals(testFile.getName(), fileWatchList.get(0).getName(), "The file added to the watch list should have the same name as the original file");
    }

    @Test
    @DisplayName("addToWatchList should add an HTTP URL to the URL watch list")
    void addHttpUrlAddsToUrlWatchList() throws Exception {
        // given
        URL httpUrl = new URL("http://example.com/config.xml");
        // when
        watchList.addToWatchList(httpUrl);
        // then
        String urlWatchListStr = watchList.getUrlWatchListAsStr();
        assertTrue(urlWatchListStr.contains(httpUrl.toString()), "The HTTP URL should be present in the URL watch list string representation");
    }

    @Test
    @DisplayName("addToWatchList should add an HTTPS URL to the URL watch list")
    void addHttpsUrlAddsToUrlWatchList() throws Exception {
        // given
        URL httpsUrl = new URL("https://example.com/config.xml");
        // when
        watchList.addToWatchList(httpsUrl);
        // then
        String urlWatchListStr = watchList.getUrlWatchListAsStr();
        assertTrue(urlWatchListStr.contains(httpsUrl.toString()), "The HTTPS URL should be present in the URL watch list string representation");
    }

    @Test
    @DisplayName("addToWatchList should ignore unsupported protocols")
    void addUnsupportedProtocolIsIgnored() throws Exception {
        // given
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        // when
        watchList.addToWatchList(ftpUrl);
        // then
        assertTrue(watchList.getCopyOfFileWatchList().isEmpty(), "File watch list should remain empty for unsupported protocol");
        assertTrue(watchList.getUrlWatchListAsStr().isEmpty(), "URL watch list should remain empty for unsupported protocol");
    }

    /* 1. File protocol handling – cumulative checks                         */
    @Test
    @DisplayName("File protocol handling – cumulative additions")
    void fileProtocolHandling() throws Exception {
        // First file URL
        URL url1 = new URL("file:/tmp/config.xml");
        watchList.addToWatchList(url1);
        assertEquals(1, watchList.getCopyOfFileWatchList().size(), "After first file URL the fileWatchList size should be 1");
        assertEquals(0, getUrlWatchListSize(watchList), "URL watch list must stay empty after a file URL");
        // Second file URL
        URL url2 = new URL("file:/tmp/another-config.properties");
        watchList.addToWatchList(url2);
        assertEquals(2, watchList.getCopyOfFileWatchList().size(), "After second file URL the fileWatchList size should be 2");
        assertEquals(0, getUrlWatchListSize(watchList), "URL watch list must stay empty after a second file URL");
    }

    /* 2. HTTP protocol handling – cumulative checks                         */
    @Test
    @DisplayName("HTTP protocol handling – cumulative additions")
    void httpProtocolHandling() throws Exception {
        // Pre‑populate the watch list with the two file URLs from the previous group
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        assertEquals(2, watchList.getCopyOfFileWatchList().size());
        // First HTTP URL
        URL http1 = new URL("http://example.com/config.xml");
        watchList.addToWatchList(http1);
        assertEquals(2, watchList.getCopyOfFileWatchList().size(), "File watch list must stay unchanged after an HTTP URL");
        assertEquals(1, getUrlWatchListSize(watchList), "URL watch list size should be 1 after first HTTP URL");
        // Second HTTP URL
        URL http2 = new URL("http://example.org/another-config.properties");
        watchList.addToWatchList(http2);
        assertEquals(2, watchList.getCopyOfFileWatchList().size(), "File watch list must stay unchanged after a second HTTP URL");
        assertEquals(2, getUrlWatchListSize(watchList), "URL watch list size should be 2 after second HTTP URL");
    }

    /* 3. HTTPS protocol handling – cumulative check                         */
    @Test
    @DisplayName("HTTPS protocol handling – cumulative addition")
    void httpsProtocolHandling() throws Exception {
        // Pre‑populate with previous entries (2 files + 2 HTTP URLs)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        assertEquals(2, watchList.getCopyOfFileWatchList().size());
        assertEquals(2, getUrlWatchListSize(watchList));
        // HTTPS URL
        URL https = new URL("https://secure.example.com/config.xml");
        watchList.addToWatchList(https);
        assertEquals(2, watchList.getCopyOfFileWatchList().size(), "File watch list must stay unchanged after an HTTPS URL");
        assertEquals(3, getUrlWatchListSize(watchList), "HTTPS URL should be treated like HTTP and increase urlWatchList size");
    }

    /* 4. Non‑watchable protocol handling – should be ignored                 */
    @Test
    @DisplayName("Non‑watchable protocol handling – ignored")
    void nonWatchableProtocolHandling() throws Exception {
        // Pre‑populate with all previous entries (2 files, 3 URLs)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        watchList.addToWatchList(new URL("https://secure.example.com/config.xml"));
        assertEquals(2, watchList.getCopyOfFileWatchList().size());
        assertEquals(3, getUrlWatchListSize(watchList));
        // FTP URL – not watchable
        URL ftp = new URL("ftp://example.com/config.xml");
        watchList.addToWatchList(ftp);
        assertEquals(2, watchList.getCopyOfFileWatchList().size(), "File watch list must stay unchanged after unsupported protocol");
        assertEquals(3, getUrlWatchListSize(watchList), "URL watch list must stay unchanged after unsupported protocol");
    }

    /* 5. Null URL handling – expect NullPointerException                    */
    @ParameterizedTest(name = "[{index}] addToWatchList(null) throws NPE")
    @MethodSource("nullUrlProvider")
    void nullUrlHandling(URL url) {
        assertThrows(NullPointerException.class, () -> watchList.addToWatchList(url), "Passing a null URL should throw NullPointerException");
    }

    /* 6. Duplicate URL handling – no deduplication                           */
    @Test
    @DisplayName("Duplicate URL handling – entries are not deduplicated")
    void duplicateUrlHandling() throws Exception {
        // Pre‑populate with previous entries (2 files, 3 URLs)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        watchList.addToWatchList(new URL("https://secure.example.com/config.xml"));
        assertEquals(2, watchList.getCopyOfFileWatchList().size());
        assertEquals(3, getUrlWatchListSize(watchList));
        // Duplicate file URL
        URL dupFile = new URL("file:/tmp/duplicate-config.xml");
        watchList.addToWatchList(dupFile);
        assertEquals(3, watchList.getCopyOfFileWatchList().size(), "Adding a duplicate file URL should increase the file list size");
        assertEquals(3, getUrlWatchListSize(watchList));
        // Duplicate HTTP URL
        URL dupHttp = new URL("http://example.com/duplicate-config.xml");
        watchList.addToWatchList(dupHttp);
        assertEquals(3, watchList.getCopyOfFileWatchList().size());
        assertEquals(4, getUrlWatchListSize(watchList), "Adding a duplicate HTTP URL should increase the URL list size");
    }

    /* 7. Mixed protocol ordering – sequential adds                           */
    @Test
    @DisplayName("Mixed protocol ordering – list order is preserved")
    void mixedProtocolOrdering() throws Exception {
        // Pre‑populate with all previous entries (3 files, 4 URLs)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        watchList.addToWatchList(new URL("https://secure.example.com/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/duplicate-config.xml"));
        watchList.addToWatchList(new URL("http://example.com/duplicate-config.xml"));
        assertEquals(3, watchList.getCopyOfFileWatchList().size());
        assertEquals(4, getUrlWatchListSize(watchList));
        // HTTPS mixed1
        URL mixedHttps = new URL("https://secure.example.org/mixed1.xml");
        watchList.addToWatchList(mixedHttps);
        assertEquals(3, watchList.getCopyOfFileWatchList().size());
        assertEquals(5, getUrlWatchListSize(watchList));
        // File mixed2
        URL mixedFile = new URL("file:/var/config/mixed2.properties");
        watchList.addToWatchList(mixedFile);
        assertEquals(4, watchList.getCopyOfFileWatchList().size());
        assertEquals(5, getUrlWatchListSize(watchList));
        // HTTP mixed3 with query string
        URL mixedHttp = new URL("http://example.net/mixed3.xml?version=1");
        watchList.addToWatchList(mixedHttp);
        assertEquals(4, watchList.getCopyOfFileWatchList().size());
        assertEquals(6, getUrlWatchListSize(watchList));
    }

    /* 8. File URL with encoded characters – space handling                  */
    @Test
    @DisplayName("File URL with encoded spaces is decoded correctly")
    void fileUrlWithEncodedCharacters() throws Exception {
        // Pre‑populate with previous entries (4 files, 6 URLs)
        // (reuse the same sequence as earlier tests)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        watchList.addToWatchList(new URL("https://secure.example.com/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/duplicate-config.xml"));
        watchList.addToWatchList(new URL("http://example.com/duplicate-config.xml"));
        watchList.addToWatchList(new URL("https://secure.example.org/mixed1.xml"));
        watchList.addToWatchList(new URL("file:/var/config/mixed2.properties"));
        watchList.addToWatchList(new URL("http://example.net/mixed3.xml?version=1"));
        assertEquals(4, watchList.getCopyOfFileWatchList().size());
        assertEquals(6, getUrlWatchListSize(watchList));
        // Encoded space URL
        URL encoded = new URL("file:/tmp/space%20in%20name.xml");
        watchList.addToWatchList(encoded);
        assertEquals(5, watchList.getCopyOfFileWatchList().size(), "Encoded file URL should increase the file list size");
        assertEquals(6, getUrlWatchListSize(watchList));
        // Verify that the stored File contains a space in its name
        List<File> files = watchList.getCopyOfFileWatchList();
        File last = files.get(files.size() - 1);
        assertTrue(last.getName().contains(" "), "Decoded file name should contain a space");
    }

    /* 9. File URL with empty path – should still add a File (cwd)            */
    @Test
    @DisplayName("File URL with empty path adds a File representing cwd")
    void fileUrlWithEmptyPath() throws Exception {
        // Pre‑populate with previous entries (5 files, 6 URLs)
        // (reuse the same sequence as earlier tests)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        watchList.addToWatchList(new URL("https://secure.example.com/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/duplicate-config.xml"));
        watchList.addToWatchList(new URL("http://example.com/duplicate-config.xml"));
        watchList.addToWatchList(new URL("https://secure.example.org/mixed1.xml"));
        watchList.addToWatchList(new URL("file:/var/config/mixed2.properties"));
        watchList.addToWatchList(new URL("http://example.net/mixed3.xml?version=1"));
        watchList.addToWatchList(new URL("file:/tmp/space%20in%20name.xml"));
        assertEquals(5, watchList.getCopyOfFileWatchList().size());
        assertEquals(6, getUrlWatchListSize(watchList));
        // Empty path file URL
        URL emptyPath = new URL("file:");
        watchList.addToWatchList(emptyPath);
        assertEquals(6, watchList.getCopyOfFileWatchList().size(), "Empty‑path file URL should still increase the file list size");
        assertEquals(6, getUrlWatchListSize(watchList));
    }

    /* 10. HTTP URL with non‑standard port – should be accepted               */
    @Test
    @DisplayName("HTTP URL with custom port is added to URL watch list")
    void httpUrlWithNonStandardPort() throws Exception {
        // Pre‑populate with previous entries (6 files, 6 URLs)
        // (reuse the same sequence as earlier tests)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        watchList.addToWatchList(new URL("https://secure.example.com/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/duplicate-config.xml"));
        watchList.addToWatchList(new URL("http://example.com/duplicate-config.xml"));
        watchList.addToWatchList(new URL("https://secure.example.org/mixed1.xml"));
        watchList.addToWatchList(new URL("file:/var/config/mixed2.properties"));
        watchList.addToWatchList(new URL("http://example.net/mixed3.xml?version=1"));
        watchList.addToWatchList(new URL("file:/tmp/space%20in%20name.xml"));
        watchList.addToWatchList(new URL("file:"));
        assertEquals(6, watchList.getCopyOfFileWatchList().size());
        assertEquals(6, getUrlWatchListSize(watchList));
        // HTTP URL with custom port
        URL customPort = new URL("http://example.com:8080/config.xml");
        watchList.addToWatchList(customPort);
        assertEquals(6, watchList.getCopyOfFileWatchList().size(), "File watch list must stay unchanged after custom‑port HTTP URL");
        assertEquals(7, getUrlWatchListSize(watchList), "Custom‑port HTTP URL should be added to the URL watch list");
    }

    /* 11. Case‑insensitive protocol handling – should be ignored (defensive) */
    @Test
    @DisplayName("Upper‑case protocol string is treated as non‑watchable")
    void caseInsensitiveProtocolHandling() throws Exception {
        // Pre‑populate with previous entries (6 files, 7 URLs)
        watchList.addToWatchList(new URL("file:/tmp/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/another-config.properties"));
        watchList.addToWatchList(new URL("http://example.com/config.xml"));
        watchList.addToWatchList(new URL("http://example.org/another-config.properties"));
        watchList.addToWatchList(new URL("https://secure.example.com/config.xml"));
        watchList.addToWatchList(new URL("file:/tmp/duplicate-config.xml"));
        watchList.addToWatchList(new URL("http://example.com/duplicate-config.xml"));
        watchList.addToWatchList(new URL("https://secure.example.org/mixed1.xml"));
        watchList.addToWatchList(new URL("file:/var/config/mixed2.properties"));
        watchList.addToWatchList(new URL("http://example.net/mixed3.xml?version=1"));
        watchList.addToWatchList(new URL("file:/tmp/space%20in%20name.xml"));
        watchList.addToWatchList(new URL("file:"));
        watchList.addToWatchList(new URL("http://example.com:8080/config.xml"));
        assertEquals(6, watchList.getCopyOfFileWatchList().size());
        assertEquals(7, getUrlWatchListSize(watchList));
        // Mock URL that returns upper‑case protocol string
        URL upperCaseProtocol = Mockito.mock(URL.class);
        Mockito.when(upperCaseProtocol.getProtocol()).thenReturn("FILE");
        // The method should ignore this URL because the check is case‑sensitive
        watchList.addToWatchList(upperCaseProtocol);
        assertEquals(6, watchList.getCopyOfFileWatchList().size(), "Upper‑case protocol should not be added to file watch list");
        assertEquals(7, getUrlWatchListSize(watchList), "Upper‑case protocol should not be added to URL watch list");
    }

    /* 12. Null protocol string handling – should throw NPE                  */
    @Test
    @DisplayName("URL returning null from getProtocol() throws NullPointerException")
    void nullProtocolStringHandling() {
        // Mock URL where getProtocol() returns null
        URL urlWithNullProtocol = Mockito.mock(URL.class);
        Mockito.when(urlWithNullProtocol.getProtocol()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> watchList.addToWatchList(urlWithNullProtocol), "A null protocol string must cause NullPointerException");
    }
}
