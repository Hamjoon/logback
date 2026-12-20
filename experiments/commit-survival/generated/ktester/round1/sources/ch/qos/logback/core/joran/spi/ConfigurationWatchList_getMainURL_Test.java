package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getMainURL_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConfigurationWatchList cwl;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new instance before each test to guarantee isolation.
        cwl = new ConfigurationWatchList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify the reference – helps the GC in long test suites.
        cwl = null;
    }

    @Test
    @DisplayName("getMainURL() returns null when no URL has been set")
    void getMainURL_returnsNullByDefault() {
        // Given: a freshly constructed ConfigurationWatchList (no main URL set)
        // When
        URL result = cwl.getMainURL();
        // Then
        assertNull(result, "Expected getMainURL() to return null when not initialized");
    }

    @Test
    @DisplayName("getMainURL() returns the URL previously set via setMainURL")
    void getMainURL_returnsPreviouslySetValue() throws MalformedURLException {
        // Given
        URL expected = new URL("file:/tmp/example.xml");
        cwl.setMainURL(expected);
        // When
        URL actual = cwl.getMainURL();
        // Then
        assertEquals(expected, actual, "getMainURL() should return the exact URL that was set with setMainURL()");
    }

    @Test
    @DisplayName("getMainURL() returns the same instance that was set (reference equality)")
    void getMainURL_returnsSameReference() throws MalformedURLException {
        // Given
        URL url = new URL("http://example.com/config.xml");
        cwl.setMainURL(url);
        // When
        URL returned = cwl.getMainURL();
        // Then
        assertSame(url, returned, "The returned URL should be the same instance that was supplied to setMainURL()");
    }

    @Test
    @DisplayName("Changing the URL after setting does not affect the stored main URL")
    void getMainURL_isImmutableAfterSet() throws MalformedURLException {
        // Given
        URL original = new URL("file:/original.xml");
        cwl.setMainURL(original);
        // When: we create a new URL object and assign it to a different variable
        URL other = new URL("file:/other.xml");
        // (We do NOT call setMainURL again – we just want to ensure the stored
        // reference inside cwl stays unchanged.)
        // Then
        assertEquals(original, cwl.getMainURL(), "The stored main URL should remain unchanged after external URL objects are created");
    }

    @Test
    @DisplayName("setMainURL(null) clears any previously stored main URL")
    void setMainURL_nullClearsStoredValue() throws MalformedURLException {
        // Given a non‑null URL is set first
        URL first = new URL("http://example.com/first.xml");
        cwl.setMainURL(first);
        assertNotNull(cwl.getMainURL(), "Pre‑condition: mainURL should be non‑null after first set");
        // When we set null
        cwl.setMainURL(null);
        // Then getMainURL() must return null
        assertNull(cwl.getMainURL(), "Calling setMainURL(null) should clear the stored main URL");
    }

    @Test
    @DisplayName("clear() resets mainURL to null")
    void clear_resetsMainURL() throws MalformedURLException {
        // Given a main URL has been set
        URL url = new URL("http://example.com/config.xml");
        cwl.setMainURL(url);
        assertNotNull(cwl.getMainURL(), "Pre‑condition: mainURL should be set before clear()");
        // When clear() is invoked
        cwl.clear();
        // Then the main URL must be null
        assertNull(cwl.getMainURL(), "clear() should reset the internal mainURL field to null");
    }

    @Test
    @DisplayName("buildClone() retains the original mainURL")
    void buildClone_retainsMainURL() throws MalformedURLException {
        // Given a main URL is set on the original instance
        URL url = new URL("http://example.org/clone-config.xml");
        cwl.setMainURL(url);
        // When a clone is built
        ConfigurationWatchList clone = cwl.buildClone();
        // Then the clone must expose the same main URL
        assertNotNull(clone, "Clone should not be null");
        assertEquals(url, clone.getMainURL(), "Clone's getMainURL() must return the same URL as the original");
    }

    @Test
    @DisplayName("addToWatchList does not modify mainURL")
    void addToWatchList_doesNotAffectMainURL() throws MalformedURLException {
        // Ensure we start with no main URL
        assertNull(cwl.getMainURL(), "Pre‑condition: mainURL should be null before adding to watch list");
        // When a URL is added to the watch list
        URL watchUrl = new URL("file:/watch/me.xml");
        cwl.addToWatchList(watchUrl);
        // Then mainURL must still be null
        assertNull(cwl.getMainURL(), "Adding to the watch list must not change the mainURL field");
    }

    @Test
    @DisplayName("Successive setMainURL calls replace the stored value")
    void successiveSetMainURL_callsReplaceValue() throws MalformedURLException {
        // First URL
        URL first = new URL("http://example.com/first-config.xml");
        cwl.setMainURL(first);
        assertEquals(first, cwl.getMainURL(), "Pre‑condition: first URL should be stored");
        // Second URL
        URL second = new URL("https://example.net/second-config.xml");
        cwl.setMainURL(second);
        // Then the stored URL must be the second one
        assertEquals(second, cwl.getMainURL(), "The second call to setMainURL should replace the previously stored URL");
    }
}
