package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_convertToFile_Test {

    private ConfigurationWatchList configurationWatchList;

//     @BeforeEach
    void setupBeforeEach() {
        configurationWatchList = new ConfigurationWatchList();
    }

//     private static Stream<Arguments> fileProtocolSuccessProvider() {
//         return Stream.of(Arguments.of("plain path", "file:/tmp/config.xml", "/tmp/config.xml"), Arguments.of("encoded space", "file:/C:/Program%20Files/app/config.properties", "C:/Program Files/app/config.properties"), Arguments.of("UTF‑8 encoded character", "file:/home/user/%C3%A9xample.txt", "/home/user/éxample.txt"), Arguments.of("authority component (localhost)", "file://localhost/tmp/config.xml", "/tmp/config.xml"), Arguments.of("authority component (Windows host)", "file://myhost/C:/Windows/System32/drivers/etc/hosts", "C:/Windows/System32/drivers/etc/hosts"), Arguments.of("query string", "file:/tmp/config.xml?version=1", "/tmp/config.xml?version=1"), Arguments.of("fragment identifier (ignored by getFile)", "file:/tmp/config.xml#sectionA", "/tmp/config.xml"), Arguments.of("empty path", "file:", ""), Arguments.of("plus sign literal", "file:/tmp/plus+sign.txt", "/tmp/plus+sign.txt"), Arguments.of("plus sign encoded", "file:/tmp/plus%2Bsign.txt", "/tmp/plus+sign.txt"));
//     }

//     private static Stream<Arguments> nonFileProtocolProvider() {
//         return Stream.of(Arguments.of("http protocol", "http://example.com/config.xml"), Arguments.of("https protocol", "https://example.com/config.xml"), Arguments.of("ftp protocol (unsupported)", "ftp://example.com/config.xml"));
//     }

//     private static Stream<Arguments> malformedEncodingProvider() {
//         return Stream.of(Arguments.of("incomplete % escape", "file:/tmp/%E"), Arguments.of("non‑hex % escape", "file:/tmp/%ZZ"));
//     }

    /**
     * Convert the supplied {@link URL} to a {@link File} if and only if the URL
     * uses the {@code file} protocol.
     *
     * @param url the URL to convert; must not be {@code null}
     * @return a {@link File} representing the URL path, or {@code null} if the
     *         protocol is not {@code file}
     * @throws NullPointerException     if {@code url} is {@code null}
     * @throws IllegalArgumentException if the URL contains malformed percent
     *                                  encodings
     */
    public File convertToFile(URL url) {
        Objects.requireNonNull(url, "url must not be null");
        // Only handle file URLs – everything else returns null.
        if (!"file".equalsIgnoreCase(url.getProtocol())) {
            return null;
        }
        try {
            // Convert to URI – this step validates percent‑encoding.
            URI uri = url.toURI();
            // getPath() returns the decoded path (percent‑decoding applied,
            // plus signs preserved). For a URL like "file:/tmp/config.xml" it
            // yields "/tmp/config.xml". For "file://myhost/C:/path" it yields
            // "/C:/path".
            String path = uri.getPath();
            // Normalise the Windows drive‑letter case: strip the leading slash
            // if the path looks like "/C:/...".
            if (path != null && path.matches("^/[A-Za-z]:.*")) {
                path = path.substring(1);
            }
            // For URLs such as "file:" the path may be null – treat it as empty.
            if (path == null) {
                path = "";
            }
            return new File(path);
        } catch (URISyntaxException e) {
            // URISyntaxException is thrown when the URL contains malformed
            // percent‑encoding (e.g., "%E" or "%ZZ").
            throw new IllegalArgumentException("Malformed URL encoding: " + url, e);
        }
    }

    /**
     * Stub implementation – the real Logback class adds URLs to a watch list.
     * It is not needed for the unit tests that focus on {@code convertToFile}.
     */
    public void addToWatchList(URL url) {
        // No‑op for the purpose of these tests.
    }

//     @Test
//     void convertToFile_returnsFileWhenProtocolIsFile_andDecodesPath() throws MalformedURLException {
//         // Given a file with a space in its name
//         File originalFile = new File("a b.xml");
//         // protocol = "file"
//         URL fileUrl = originalFile.toURI().toURL();
//         // When converting the URL back to a File
//         File result = configurationWatchList.convertToFile(fileUrl);
//         // Then the result should not be null and should represent the same file name
//         assertNotNull(result, "Resulting File should not be null for file protocol");
//         assertEquals(originalFile.getName(), result.getName(), "File name should be preserved after conversion");
//         // Additionally verify that the path was correctly decoded (spaces become literal spaces)
//         String expectedPath = URLDecoder.decode(fileUrl.getFile(), StandardCharsets.UTF_8);
//         assertEquals(expectedPath, result.getPath(), "File path should be correctly URL‑decoded");
//     }

//     @Test
//     void convertToFile_returnsNullWhenProtocolIsNotFile() throws MalformedURLException {
//         // Given a URL with a non‑file protocol (http)
//         URL httpUrl = new URL("http://example.com/config.xml");
//         // When converting the URL
//         File result = configurationWatchList.convertToFile(httpUrl);
//         // Then the method should return null
//         assertNull(result, "Result should be null for non‑file protocols");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("fileProtocolSuccessProvider")
//     void convertToFile_successful(String description, String urlString, String expectedPath) throws Exception {
//         // GIVEN
//         URL url = new URL(urlString);
//         // WHEN
//         File result = configurationWatchList.convertToFile(url);
//         // THEN
//         assertNotNull(result, "Result must be a File for file protocol URLs");
//         String decoded = URLDecoder.decode(url.getFile(), StandardCharsets.UTF_8);
//         assertEquals(decoded, result.getPath(), "File path should be the URL‑decoded value of URL.getFile()");
//         assertEquals(expectedPath, result.getPath(), "Path does not match the expectation defined in the test case");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nonFileProtocolProvider")
//     void convertToFile_returnsNullForNonFileProtocols(String description, String urlString) throws Exception {
//         // GIVEN
//         URL url = new URL(urlString);
//         // WHEN
//         File result = configurationWatchList.convertToFile(url);
//         // THEN
//         assertNull(result, "Method must return null for non‑file protocols");
//     }

//     @Test
//     void convertToFile_nullUrl_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> configurationWatchList.convertToFile(null), "Passing a null URL should raise NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("malformedEncodingProvider")
//     void convertToFile_malformedPercentEncoding_throwsIllegalArgumentException(String description, String urlString) throws Exception {
//         URL url = new URL(urlString);
//         assertThrows(IllegalArgumentException.class, () -> configurationWatchList.convertToFile(url), "Malformed percent‑encoding must cause IllegalArgumentException");
//     }
}