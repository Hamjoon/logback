package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getMainURL_Test {

    private ConfigurationWatchList cwl;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        cwl = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        cwl = null;
    }

    /**
     * Supplies a stream of URL strings covering HTTP, HTTPS and file protocols.
     */
    private static Stream<String> urlProvider() {
        return Stream.of("http://example.com/config.xml", "https://secure.example.com/config.xml", "file:/tmp/config.xml");
    }

    @Test
    void getMainURL_returnsNullWhenNotSet() {
        // Given: a newly created ConfigurationWatchList (setUp already did this)
        // When: we call getMainURL without having called setMainURL
        URL result = cwl.getMainURL();
        // Then: the result should be null
        assertNull(result, "Expected getMainURL() to return null when no main URL has been set");
    }

//     @Test
//     void getMainURL_returnsSameURLAfterSet() throws MalformedURLException {
//         // Given: a specific URL (HTTP, HTTPS or file) that we will set as the main URL
//         URL expected = new URL(urlString);
//         cwl.setMainURL(expected);
//         // When: we retrieve the main URL
//         URL actual = cwl.getMainURL();
//         // Then: the retrieved URL should be exactly the one we set
//         assertEquals(expected, actual, () -> "getMainURL() should return the URL that was set via setMainURL(); expected " + expected);
//     }

    @Test
    void getMainURL_returnsNullWhenExplicitlySetToNull() {
        // Given: we explicitly set the main URL to null
        cwl.setMainURL(null);
        // When: we retrieve the main URL
        URL result = cwl.getMainURL();
        // Then: the result should be null
        assertNull(result, "getMainURL() should return null after setMainURL(null) is called");
    }

    /**
     * Verifies that a clone created via {@link ConfigurationWatchList#buildClone()}
     * retains the original main URL even after the source instance's main URL is changed.
     */
    @Test
    void cloneIndependence_originalHttpUrl_modifiedAfterClone_cloneKeepsOriginal() throws MalformedURLException {
        // Given: original instance with an HTTP main URL
        URL originalUrl = new URL("http://original.example.com/config.xml");
        cwl.setMainURL(originalUrl);
        ConfigurationWatchList clone = cwl.buildClone();
        // When: we change the original's main URL
        URL newUrl = new URL("http://changed.example.com/config.xml");
        cwl.setMainURL(newUrl);
        // Then: the clone must still return the original URL
        assertEquals(originalUrl, clone.getMainURL(), "Clone's main URL should remain unchanged after the original is modified (HTTP case)");
    }

    /**
     * Same clone‑independence test but with an HTTPS URL.
     */
    @Test
    void cloneIndependence_originalHttpsUrl_modifiedAfterClone_cloneKeepsOriginal() throws MalformedURLException {
        // Given: original instance with an HTTPS main URL
        URL originalUrl = new URL("https://original.example.com/config.xml");
        cwl.setMainURL(originalUrl);
        ConfigurationWatchList clone = cwl.buildClone();
        // When: we change the original's main URL
        URL newUrl = new URL("https://changed.example.com/config.xml");
        cwl.setMainURL(newUrl);
        // Then: the clone must still return the original HTTPS URL
        assertEquals(originalUrl, clone.getMainURL(), "Clone's main URL should remain unchanged after the original is modified (HTTPS case)");
    }
}