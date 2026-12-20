package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_convertToFile_Test {

    /**
     * Instance of the class under test – created once for the whole suite.
     */
    private static ConfigurationWatchList cwl;

    @BeforeAll
    static void setupBeforeAll() {
        // ConfigurationWatchList does not require any external resources for the
        // convertToFile method, so a simple instantiation is sufficient.
        cwl = new ConfigurationWatchList();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the reference – not strictly necessary but keeps the pattern tidy.
        cwl = null;
    }

    private static Stream<Arguments> provideConvertToFileNormalCases() {
        return Stream.of(// simple file URL, no encoding
        Arguments.of("file:/tmp/config.xml", "/tmp/config.xml", "Simple file URL without encoded characters"), // encoded space (%20)
        Arguments.of("file:/tmp/My%20Config.xml", "/tmp/My Config.xml", "File URL with percent‑encoded space"), // non‑file protocol (http)
        Arguments.of("http://example.com/config.xml", null, "Non‑file protocol should return null (http)"), // plus sign interpreted as space
        Arguments.of("file:/tmp/My+Config.xml", "/tmp/My Config.xml", "File URL with plus sign should be decoded to space"), // UTF‑8 encoded character (%C3%A9 = é)
        Arguments.of("file:/tmp/%C3%A9.xml", "/tmp/é.xml", "File URL with UTF‑8 encoded character"), // Windows style absolute path
        Arguments.of("file:/C:/temp/config.xml", "C:/temp/config.xml", "Windows style absolute path"), // Authority component (localhost)
        Arguments.of("file://localhost/C:/temp/config.xml", "/C:/temp/config.xml", "File URL with authority component"), // Query string is treated as part of the path
        Arguments.of("file:/tmp/config.xml?version=1", "/tmp/config.xml?version=1", "File URL containing a query string"), // Fragment identifier is part of the path
        Arguments.of("file:/tmp/config.xml#section", "/tmp/config.xml#section", "File URL containing a fragment identifier"), // Empty path component (represents current directory)
        Arguments.of("file:", "", "File URL with empty path"), // Non‑file protocol (ftp)
        Arguments.of("ftp://example.com/config.xml", null, "Non‑file protocol should return null (ftp)"));
    }

    /**
     * Verify that a {@code file:} URL is correctly converted to a {@link File}
     * and that URL‑encoded characters (e.g. spaces) are decoded.
     */
    @Test
    void shouldConvertFileProtocolUrlToFile_withDecodedPath() throws MalformedURLException {
        // given – a file that contains a space in its name
        File expectedFile = new File("a b.xml");
        // produces a properly encoded file URL
        URL url = expectedFile.toURI().toURL();
        // when
        File actual = cwl.convertToFile(url);
        // then
        assertNotNull(actual, "convertToFile should not return null for file protocol");
        assertEquals(expectedFile.getName(), actual.getName(), "File name should be preserved after conversion");
        // The absolute path may differ on different OSes, but the name is sufficient for this test.
    }

    /**
     * Verify that a non‑file URL (e.g. {@code http:}) results in {@code null}
     * and does not throw an exception.
     */
    @Test
    void shouldReturnNullWhenUrlIsNotFileProtocol() throws MalformedURLException {
        // given
        URL httpUrl = new URL("http://example.com/config.xml");
        // when
        File result = cwl.convertToFile(httpUrl);
        // then
        assertNull(result, "convertToFile should return null for non‑file protocols");
    }

    /**
     * Verify that a malformed but syntactically correct {@code file:} URL that
     * contains percent‑encoded characters is decoded correctly.
     */
    @Test
    void shouldDecodePercentEncodedCharacters() throws MalformedURLException {
        // given – a URL created manually with percent‑encoding for a space
        URL encodedUrl = new URL("file:/tmp/a%20b.xml");
        // when
        File file = cwl.convertToFile(encodedUrl);
        // then
        assertNotNull(file, "File should be created from a valid file URL");
        assertEquals("a b.xml", file.getName(), "Percent‑encoded space should be decoded to a literal space");
    }

    /**
     * Parameterized test that checks the conversion result for a variety of
     * {@code file:} URLs as well as non‑file URLs (which should yield {@code null}).
     *
     * The expected value is either a {@link String} representing the file path,
     * {@code null} (for non‑file protocols), or a special handling rule for
     * Windows paths (the test asserts that the returned path ends with the
     * expected Windows path).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideConvertToFileNormalCases")
    void convertToFile_normalCases(String urlString, String expectedPathOrNull, String description) throws MalformedURLException {
        URL url = urlString == null ? null : new URL(urlString);
        // Act
        File result = cwl.convertToFile(url);
        // Assert
        if (expectedPathOrNull == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            // Special handling for the Windows absolute path test – we only need to
            // verify that the path ends with the expected Windows style string.
            if (expectedPathOrNull.startsWith("C:/")) {
                assertTrue(result.getPath().endsWith(expectedPathOrNull), () -> "Expected Windows path ending with '" + expectedPathOrNull + "', but got '" + result.getPath() + "'");
            } else {
                assertEquals(expectedPathOrNull, result.getPath(), () -> description + " – expected path '" + expectedPathOrNull + "', got '" + result.getPath() + "'");
            }
        }
    }

    /**
     * Verifies that passing {@code null} as the URL results in a
     * {@link NullPointerException}.
     */
    @Test
    void convertToFile_nullUrl_throwsNPE() {
        assertThrows(NullPointerException.class, () -> cwl.convertToFile(null), "Calling convertToFile with a null URL should throw NullPointerException");
    }

    /**
     * Verifies that a malformed percent‑encoding in the URL path causes
     * {@link IllegalArgumentException} to be thrown by {@link java.net.URLDecoder}.
     */
    @Test
    void convertToFile_malformedPercentEncoding_throwsIllegalArgumentException() throws MalformedURLException {
        URL malformedUrl = new URL("file:/tmp/invalid%ZZ.xml");
        assertThrows(IllegalArgumentException.class, () -> cwl.convertToFile(malformedUrl), "Malformed percent‑encoding should cause IllegalArgumentException");
    }
}
