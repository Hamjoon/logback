package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class IncludeModel_getUrl_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        includeModel = null;
    }

    /**
     * Supplies the arguments for {@link #getUrl_VariousSingleValues}.
     */
    private static Stream<Arguments> singleUrlProvider() {
        return Stream.of(// default state already covered by a dedicated test, but we keep it for completeness
        Arguments.of(null, null), Arguments.of("http://example.com/config.xml", "http://example.com/config.xml"), Arguments.of("", ""), Arguments.of("   ", "   "), Arguments.of("config/file.xml", "config/file.xml"), Arguments.of("http://example.com/?q=1&c=2", "http://example.com/?q=1&c=2"));
    }

    @Test
    void getUrl_ReturnsNull_WhenNotSet() {
        // Given: a newly created IncludeModel (no URL set)
        // When: getUrl() is invoked
        // Then: it should return null
        assertNull(includeModel.getUrl(), "URL should be null before being set");
    }

    @Test
    void getUrl_ReturnsValue_AfterSetUrl() {
        // Given: a specific URL string
        String expectedUrl = "http://example.com/resource";
        // When: the URL is set via the public setter
        includeModel.setUrl(expectedUrl);
        // Then: getUrl() should return the same value
        assertEquals(expectedUrl, includeModel.getUrl(), "Getter should return the value that was set via setUrl()");
    }

    @Test
    void getUrl_ReturnsNull_AfterSettingNull() {
        // Given: the URL is explicitly set to null
        includeModel.setUrl(null);
        // When/Then: getUrl() should return null
        assertNull(includeModel.getUrl(), "Getter should return null when the URL has been set to null");
    }

    /**
     * Tests a variety of single‑set URL values, including empty,
     * whitespace‑only, relative paths, query strings and null.
     *
     * @param urlToSet   value passed to {@code setUrl}
     * @param expected   the value we expect {@code getUrl()} to return
     */
    @ParameterizedTest(name = "[{index}] setUrl({0}) → expected: {1}")
    @MethodSource("singleUrlProvider")
    void getUrl_VariousSingleValues(String urlToSet, String expected) {
        // When: set the URL (may be null)
        includeModel.setUrl(urlToSet);
        // Then: getter must return the exact same reference/value
        assertEquals(expected, includeModel.getUrl(), () -> "After setUrl(" + urlToSet + "), getUrl() should return " + expected);
    }

    @Test
    void getUrl_SecondSetOverridesFirst() {
        // First call
        includeModel.setUrl("first");
        // Second call – should overwrite the first value
        includeModel.setUrl("second");
        assertEquals("second", includeModel.getUrl(), "The last call to setUrl should overwrite previous values");
    }

    @Test
    void getUrl_UnchangedWhenOtherPropertiesAreSetAfterUrl() {
        // Set URL first
        includeModel.setUrl("http://final.com");
        // Set other properties – they must not affect the stored URL
        includeModel.setFile("someFile.xml");
        includeModel.setResource("someResource");
        includeModel.setOptional("true");
        assertEquals("http://final.com", includeModel.getUrl(), "Setting file/resource/optional after URL must not modify the URL");
    }
}
