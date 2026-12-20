package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getMainURL_Test {

    private ConfigurationWatchList watchList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        watchList = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the instance reference to help GC (not strictly required)
        watchList = null;
    }

    /**
     * Parameter source for URLs that should be stored and returned unchanged.
     */
    private static Stream<Arguments> provideUrlsForSetAndGet() {
        return Stream.of(Arguments.of("http://example.com/config.xml", "HTTP URL"), Arguments.of("file:/tmp/config.xml", "File protocol URL"));
    }

    @Test
    void getMainURL_returnsNullWhenNotSet() {
        // Given: a newly created ConfigurationWatchList (mainURL is not set)
        // When
        URL result = watchList.getMainURL();
        // Then
        assertNull(result, "Expected getMainURL() to return null when mainURL has not been set");
    }

    @Test
    void getMainURL_returnsPreviouslySetURL() throws MalformedURLException {
        // Given
        URL expected = new URL("file:/tmp/example.xml");
        watchList.setMainURL(expected);
        // When
        URL actual = watchList.getMainURL();
        // Then
        assertEquals(expected, actual, "getMainURL() should return the URL that was set via setMainURL()");
    }

    @ParameterizedTest(name = "setMainURL({1}) should be returned unchanged")
    @MethodSource("provideUrlsForSetAndGet")
    void setMainURL_and_getMainURL_returnsSameURL(String urlString, String description) throws MalformedURLException {
        // Given
        URL expected = new URL(urlString);
        watchList.setMainURL(expected);
        // When
        URL actual = watchList.getMainURL();
        // Then
        assertEquals(expected, actual, () -> "getMainURL() should return the same URL that was set via setMainURL() for " + description);
    }

    @Test
    void setMainURL_null_clearsPreviouslySetValue() throws MalformedURLException {
        // Given: a non‑null URL is first set
        URL initial = new URL("http://example.org/initial.xml");
        watchList.setMainURL(initial);
        assertNotNull(watchList.getMainURL(), "Precondition failed – main URL should be set");
        // When: we clear it by passing null
        watchList.setMainURL(null);
        // Then: getMainURL must return null
        assertNull(watchList.getMainURL(), "Calling setMainURL(null) should clear the main URL; subsequent getMainURL() must return null");
    }

    @Test
    void buildClone_retainsMainURL() throws MalformedURLException {
        // Given: a main URL is set on the original watch list
        URL originalUrl = new URL("http://example.org/app.conf");
        watchList.setMainURL(originalUrl);
        assertEquals(originalUrl, watchList.getMainURL(), "Precondition failed – original watch list must return the set URL");
        // When: a clone is created
        ConfigurationWatchList clone = watchList.buildClone();
        // Then: the clone must have the same main URL as the original
        assertNotNull(clone, "buildClone() should not return null");
        assertEquals(originalUrl, clone.getMainURL(), "Cloned ConfigurationWatchList must retain the same main URL as the original");
    }

    @Test
    void getMainURL_unchanged_afterAddingToWatchList() throws MalformedURLException {
        // Given: set a main URL
        URL main = new URL("https://service.local/config.yaml");
        watchList.setMainURL(main);
        assertEquals(main, watchList.getMainURL(), "Precondition failed – main URL should be set before modifying watch list");
        // When: add unrelated URLs to the watch list
        watchList.addToWatchList(new URL("file:/tmp/other1.xml"));
        watchList.addToWatchList(new URL("http://another.host/other2.xml"));
        // Then: the main URL must remain unchanged
        assertEquals(main, watchList.getMainURL(), "After adding URLs to the watch list, getMainURL() should still return the originally set URL");
    }
}
