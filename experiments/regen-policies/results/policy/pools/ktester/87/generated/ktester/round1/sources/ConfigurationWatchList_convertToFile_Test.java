package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_convertToFile_Test {

    /**
     * The class under test.
     */
    private ConfigurationWatchList watchList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        watchList = new ConfigurationWatchList();
    }

    static Stream<Arguments> fileProtocolProvider() throws MalformedURLException {
        return Stream.of(Arguments.of("Simple absolute path without encoded characters", new URL("file:/tmp/config.xml"), new File("/tmp/config.xml")), Arguments.of("Encoded space (%20) in file name", new URL("file:/tmp/My%20Config.xml"), new File("/tmp/My Config.xml")), Arguments.of("Windows‑style absolute path with encoded space", new URL("file:/C:/Program%20Files/app/config.xml"), new File("/C:/Program Files/app/config.xml")), Arguments.of("Relative path (no leading slash)", new URL("file:relative/config.xml"), new File("relative/config.xml")), Arguments.of("Query string is retained (method does not strip it)", new URL("file:/tmp/config.xml?version=1"), new File("/tmp/config.xml?version=1")), Arguments.of("Additional encoded character – hash (#)", new URL("file:/tmp/config%23file.xml"), new File("/tmp/config#file.xml")), Arguments.of("Additional encoded character – plus (+)", new URL("file:/tmp/config%2Bfile.xml"), new File("/tmp/config+file.xml")), Arguments.of("Unicode character (é) encoded in UTF‑8", new URL("file:/tmp/config%C3%A9.xml"), new File("/tmp/configé.xml")));
    }

    static Stream<Arguments> nonFileProtocolProvider() throws MalformedURLException {
        return Stream.of(Arguments.of("HTTP protocol", new URL("http://example.com/config.xml")), Arguments.of("JAR protocol", new URL("jar:file:/tmp/app.jar!/config.xml")), Arguments.of("Upper‑case FILE protocol (case‑sensitive check)", new URL("FILE:/tmp/config.xml")));
    }

    static Stream<Arguments> malformedEncodingProvider() throws MalformedURLException {
        return Stream.of(Arguments.of("Invalid percent sequence %ZZ", new URL("file:/tmp/config%ZZ.xml")), Arguments.of("Incomplete percent sequence %2", new URL("file:/tmp/config%2.xml")));
    }

    @Test
    @DisplayName("convertToFile should return a File for a file URL and decode the path")
    void shouldConvertFileUrlToFile() throws MalformedURLException {
        // given – a file that contains a space in its name (to verify URL decoding)
        File original = new File("a b.xml");
        URL fileUrl = original.toURI().toURL();
        // when
        File result = watchList.convertToFile(fileUrl);
        // then
        assertNotNull(result, "Resulting File must not be null for a file URL");
        assertEquals(original.getName(), result.getName(), "The file name after conversion should match the original name");
        // The parent directories may differ (e.g., absolute vs relative), but the name is the key part.
    }

    @Test
    @DisplayName("convertToFile should return null for non‑file URLs")
    void shouldReturnNullForNonFileUrl() throws MalformedURLException {
        // given – an HTTP URL (any non‑file protocol)
        URL httpUrl = new URL("http://example.com/config.xml");
        // when
        File result = watchList.convertToFile(httpUrl);
        // then
        assertNull(result, "Result should be null when the URL protocol is not 'file'");
    }

    // ---------- file protocol handling ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fileProtocolProvider")
    @DisplayName("convertToFile – file protocol handling")
    void convertToFile_fileProtocol(String description, URL url, File expected) {
        File result = watchList.convertToFile(url);
        assertNotNull(result, "Result must not be null for a valid file URL");
        assertEquals(expected.getPath(), result.getPath(), "Decoded file path should match expected value – " + description);
    }

    // ---------- non‑file protocol handling ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonFileProtocolProvider")
    @DisplayName("convertToFile – non‑file protocol handling")
    void convertToFile_nonFileProtocol(String description, URL url) {
        File result = watchList.convertToFile(url);
        assertNull(result, "Result must be null for non‑file protocol – " + description);
    }

    // ---------- null URL handling ----------
    @Test
    @DisplayName("convertToFile – null URL handling")
    void convertToFile_nullUrl() {
        assertThrows(NullPointerException.class, () -> watchList.convertToFile(null), "Passing null should result in NullPointerException");
    }

    // ---------- malformed percent‑encoding handling ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("malformedEncodingProvider")
    @DisplayName("convertToFile – malformed percent‑encoding handling")
    void convertToFile_malformedEncoding(String description, URL url) {
        assertThrows(IllegalArgumentException.class, () -> watchList.convertToFile(url), "Malformed percent‑encoding must cause IllegalArgumentException – " + description);
    }
}
