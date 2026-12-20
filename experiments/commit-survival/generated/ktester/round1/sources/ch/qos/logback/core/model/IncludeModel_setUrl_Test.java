package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@org.junit.jupiter.api.extension.ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@ExtendWith(MockitoExtension.class)
class IncludeModel_setUrl_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        includeModel = null;
    }

    private static Stream<Arguments> provideFunctionalityCases() {
        return Stream.of(// Typical case
        Arguments.of("http://example.com/config.xml"), // Edge case – empty string
        Arguments.of(""), // Null handling
        Arguments.of((String) null), // Stress case – very long URL
        Arguments.of("file:///C:/path/to/very/long/configuration/file/that/has/a/very/large/name/and/many/segments.xml"), // Special characters – credentials, query, fragment
        Arguments.of("ftp://user:pass@host:21/resource?query=param#fragment"));
    }

    private static Stream<Arguments> provideEdgeCases() {
        return Stream.of(// Whitespace only
        Arguments.of("   "), // Unicode characters in host/path
        Arguments.of("http://例子.测试/配置.xml"), // Control character – newline inside the string
        Arguments.of("http://example.com/config\n.xml"));
    }

    @Test
    @DisplayName("setUrl should store the given URL and be retrievable via getUrl")
    void testSetUrlStoresValue() {
        // Given
        String expectedUrl = "http://example.com/config.xml";
        // When
        includeModel.setUrl(expectedUrl);
        // Then
        assertEquals(expectedUrl, includeModel.getUrl(), "The URL set via setUrl should be returned by getUrl");
    }

    @Test
    @DisplayName("setUrl should not affect other properties")
    void testSetUrlDoesNotAlterOtherFields() {
        // Given: initialise other fields with distinct values
        String initialFile = "config.xml";
        String initialOptional = "true";
        String initialResource = "classpath:/config.xml";
        includeModel.setFile(initialFile);
        includeModel.setOptional(initialOptional);
        includeModel.setResource(initialResource);
        // initial URL, will be overwritten
        includeModel.setUrl("http://old-url");
        // When: change only the URL
        String newUrl = "https://new.example.com/config.xml";
        includeModel.setUrl(newUrl);
        // Then: other fields remain unchanged
        assertEquals(initialFile, includeModel.getFile(), "setUrl must not modify the file property");
        assertEquals(initialOptional, includeModel.getOptional(), "setUrl must not modify the optional property");
        assertEquals(initialResource, includeModel.getResource(), "setUrl must not modify the resource property");
        assertEquals(newUrl, includeModel.getUrl(), "The new URL should be stored correctly");
    }

    @Test
    @DisplayName("setUrl should accept null values")
    void testSetUrlAcceptsNull() {
        // When
        includeModel.setUrl(null);
        // Then
        assertNull(includeModel.getUrl(), "Setting a null URL should result in a null value from getUrl");
    }

    /**
     * Verifies that {@code setUrl} stores the supplied value and that
     * all other properties stay {@code null}.  The test covers typical,
     * empty, {@code null}, very long and complex URL strings.
     */
    @ParameterizedTest(name = "[{index}] url=''{0}''")
    @MethodSource("provideFunctionalityCases")
    void testSetUrlFunctionality(String url) {
        // When
        includeModel.setUrl(url);
        // Then – URL getter reflects exactly what was set (including null)
        if (url == null) {
            assertNull(includeModel.getUrl(), "Setting a null URL should result in a null value from getUrl");
        } else {
            assertEquals(url, includeModel.getUrl(), "The URL set via setUrl should be returned by getUrl");
        }
        // And – other fields must remain untouched (null by default)
        assertNull(includeModel.getFile(), "setUrl must not modify the file property");
        assertNull(includeModel.getOptional(), "setUrl must not modify the optional property");
        assertNull(includeModel.getResource(), "setUrl must not modify the resource property");
    }

    /**
     * Additional edge cases: whitespace‑only strings, Unicode characters,
     * and control characters (newline).  The expectations are identical
     * to the basic functionality test – the exact string must be stored
     * unchanged and other fields stay {@code null}.
     */
    @ParameterizedTest(name = "[{index}] url=''{0}''")
    @MethodSource("provideEdgeCases")
    void testSetUrlEdgeCases(String url) {
        // When
        includeModel.setUrl(url);
        // Then
        assertEquals(url, includeModel.getUrl(), "The URL (including whitespace/unicode/control chars) should be stored unchanged");
        // Verify other properties are still null
        assertAll("other properties remain null", () -> assertNull(includeModel.getFile()), () -> assertNull(includeModel.getOptional()), () -> assertNull(includeModel.getResource()));
    }

    /**
     * Checks that a second call to {@code setUrl} overwrites the previous
     * value.  No other fields are involved in this scenario.
     */
    @Test
    @DisplayName("setUrl called twice should keep the last value")
    void testSetUrlOverwriteBehavior() {
        // Given: first URL
        String firstUrl = "http://first.com/config.xml";
        includeModel.setUrl(firstUrl);
        assertEquals(firstUrl, includeModel.getUrl(), "Pre‑condition: first URL should be stored");
        // When: second URL overwrites the first one
        String secondUrl = "http://second.com/config.xml";
        includeModel.setUrl(secondUrl);
        // Then: the getter returns the second URL
        assertEquals(secondUrl, includeModel.getUrl(), "The second call to setUrl must replace the previous value");
        // And other fields are still null
        assertAll("other properties remain null after overwrite", () -> assertNull(includeModel.getFile()), () -> assertNull(includeModel.getOptional()), () -> assertNull(includeModel.getResource()));
    }

    /**
     * Verifies that setting other properties before calling {@code setUrl}
     * does not affect those properties.  Only the URL is changed.
     */
    @Test
    @DisplayName("setUrl must not alter already set file/optional/resource fields")
    void testSetUrlInteractionWithOtherFields() {
        // Given: other fields are populated
        includeModel.setFile("config.xml");
        includeModel.setOptional("true");
        // resource stays null intentionally
        // When: setUrl is called
        String url = "http://example.com/combined.xml";
        includeModel.setUrl(url);
        // Then: URL is stored correctly
        assertEquals(url, includeModel.getUrl(), "The URL should be stored correctly");
        // And the previously set fields stay unchanged
        assertEquals("config.xml", includeModel.getFile(), "File property must remain unchanged after setUrl");
        assertEquals("true", includeModel.getOptional(), "Optional property must remain unchanged after setUrl");
        assertNull(includeModel.getResource(), "Resource property should still be null");
    }
}