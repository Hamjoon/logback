package ch.qos.logback.core.joran.spi;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URLConnection;
import java.net.URLStreamHandler;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_isWatchableProtocol_Test {

    /**
     * Protocols that can be watched – case‑sensitive.
     */
    private static final Set<String> WATCHABLE_PROTOCOLS = Set.of("file", "http", "https");

    /**
     * Parameter source for the first group of test cases.
     *
     * @return a stream of {@link Arguments} containing:
     *         <ul>
     *           <li>the {@link URL} to test (or {@code null})</li>
     *           <li>the expected boolean result</li>
     *           <li>a short description used as the assertion message</li>
     *         </ul>
     */
    private static Stream<Arguments> basicGroupProvider() {
        return Stream.of(Arguments.of(null, false, "When the supplied URL is null the method should immediately return false without attempting to read the protocol."), Arguments.of(urlOf("file:/tmp/config.xml"), true, "A URL with the \"file\" protocol is listed in WATCHABLE_PROTOCOLS, therefore the method must return true."), Arguments.of(urlOf("http://example.com/config.xml"), true, "A URL with the \"http\" protocol is watchable; the method should return true."), Arguments.of(urlOf("https://example.com/config.xml"), true, "A URL with the \"https\" protocol is watchable; the method should return true."), Arguments.of(urlOf("ftp://example.com/config.xml"), false, "A URL with a protocol not present in WATCHABLE_PROTOCOLS (e.g., \"ftp\") must cause the method to return false."), Arguments.of(urlOf("FILE:/tmp/config.xml"), false, "Protocol comparison is case‑sensitive; an upper‑case \"FILE\" protocol is not recognised as watchable, so the method should return false."));
    }

    /**
     * Parameter source for the second group of test cases.
     *
     * @return a stream of {@link Arguments} with the same structure as
     *         {@link #basicGroupProvider()}.
     */
    private static Stream<Arguments> additionalGroupProvider() {
        return Stream.of(Arguments.of(urlOf("Http://example.com/config.xml"), false, "Protocol string is mixed‑case \"Http\"; isWatchableProtocol performs a case‑sensitive match, so the method must return false."), Arguments.of(urlOf("HTTPS://example.com/config.xml"), false, "Upper‑case \"HTTPS\" protocol is not recognised because the check is case‑sensitive; expected result is false."), Arguments.of(urlOf("file://localhost/tmp/config.xml"), true, "A \"file\" URL that includes an authority component (\"localhost\") is still watchable; the method should return true."), Arguments.of(urlOf("file:relative/config.xml"), true, "A relative‑path \"file\" URL uses the watchable \"file\" protocol; the method must return true."), Arguments.of(urlOf("http://example.com:8080/config.xml"), true, "An \"http\" URL with an explicit port number remains watchable; expected result is true."), Arguments.of(urlOf("http://user:pass@example.com/config.xml"), true, "An \"http\" URL containing user‑info is still watchable; the method should return true."), Arguments.of(urlOf("http://example.com/config.xml?param=value"), true, "An \"http\" URL with a query string does not affect watchability; expected true."), Arguments.of(urlOf("https://example.com/config.xml#section"), true, "An \"https\" URL containing a fragment identifier is watchable; the method must return true."), Arguments.of(urlOf("gopher://example.com/resource"), false, "The \"gopher\" protocol is not listed in WATCHABLE_PROTOCOLS; the method should return false."), Arguments.of(urlOf("mailto:user@example.com"), false, "A \"mailto\" URL is non‑watchable; expected result is false."));
    }

    /**
     * Creates a {@link URL} from the supplied string.
     *
     * <p>If the string cannot be parsed, the test suite fails fast with a
     * {@link RuntimeException}.  This approach keeps the test data concise
     * while still surfacing malformed test inputs.</p>
     *
     * @param spec the URL specification
     * @return a {@link URL} instance
     */
    private static URL urlOf(String spec) {
        try {
            // Use a custom {@link URLStreamHandler} so that the URL constructor
            // does not try to resolve a protocol handler. This allows us to
            // create URLs for protocols that are not known to the JDK
            // (e.g., "custom", "gopher", "mailto") without throwing a
            // {@link MalformedURLException}.
            return new URL(null, spec, new URLStreamHandler() {

                @Override
                protected URLConnection openConnection(URL u) throws IOException {
                    throw new UnsupportedOperationException("Not needed for tests");
                }
            });
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid URL in test data: " + spec, e);
        }
    }

    /**
     * Determines whether the protocol of the given {@link URL} is one that can be
     * watched (i.e., {@code file}, {@code http}, or {@code https}).
     *
     * @param url the URL to examine; may be {@code null}
     * @return {@code true} if the protocol is watchable; {@code false} otherwise
     */
    public static boolean isWatchableProtocol(URL url) {
        if (url == null) {
            return false;
        }
        // The protocol is taken exactly as it appears in the URL (case‑sensitive)
        String protocol = url.getProtocol();
        return WATCHABLE_PROTOCOLS.contains(protocol);
    }

    /**
     * Adds a URL to the watch list if it is watchable.
     */
    public void addToWatchList(URL url) {
        // Stub – not needed for the tests.
    }

    /**
     * Checks whether the URL uses HTTP or HTTPS.
     */
    private boolean isHTTP_Or_HTTPS(URL url) {
        // Stub – not needed for the tests.
        return false;
    }

    /**
     * Converts a URL to a {@link File}.
     */
    private static File convertToFile(URL url) {
        // Stub – not needed for the tests.
        return null;
    }

    @Test
    void whenUrlIsNull_thenReturnsFalse() {
        assertFalse(ConfigurationWatchList.isWatchableProtocol((URL) null), "null URL should not be considered watchable");
    }

    @Test
    void whenProtocolIsFile_thenReturnsTrue() throws MalformedURLException {
        File file = new File("dummy.properties");
        URL fileUrl = file.toURI().toURL();
        assertTrue(ConfigurationWatchList.isWatchableProtocol(fileUrl), "file protocol should be watchable");
    }

    @Test
    void whenProtocolIsHttp_thenReturnsTrue() throws MalformedURLException {
        URL httpUrl = new URL("http://example.com/config.xml");
        assertTrue(ConfigurationWatchList.isWatchableProtocol(httpUrl), "http protocol should be watchable");
    }

    @Test
    void whenProtocolIsHttps_thenReturnsTrue() throws MalformedURLException {
        URL httpsUrl = new URL("https://example.com/config.xml");
        assertTrue(ConfigurationWatchList.isWatchableProtocol(httpsUrl), "https protocol should be watchable");
    }

    @Test
    void whenProtocolIsNotWatchable_thenReturnsFalse() throws MalformedURLException {
        URL ftpUrl = new URL("ftp://example.com/config.xml");
        assertFalse(ConfigurationWatchList.isWatchableProtocol(ftpUrl), "ftp protocol should NOT be watchable");
    }

    @Test
    void whenProtocolIsCustomNonWatchable_thenReturnsFalse() throws MalformedURLException {
        URL customUrl = urlOf("custom://host/path");
        assertFalse(ConfigurationWatchList.isWatchableProtocol(customUrl), "custom protocol should NOT be watchable");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicGroupProvider")
    void basicGroupTests(URL url, boolean expected, String description) {
        assertEquals(expected, ConfigurationWatchList.isWatchableProtocol(url), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalGroupProvider")
    void additionalGroupTests(URL url, boolean expected, String description) {
        assertEquals(expected, ConfigurationWatchList.isWatchableProtocol(url), description);
    }
}
