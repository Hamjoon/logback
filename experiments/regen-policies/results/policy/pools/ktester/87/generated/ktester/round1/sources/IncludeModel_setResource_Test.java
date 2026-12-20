package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class IncludeModel_setResource_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        includeModel = null;
    }

    /**
     * Supplies the different input / expected pairs described in the JSON.
     */
    private static Stream<Arguments> provideSingleCallResources() {
        // 1. Typical non‑empty resource path
        Arguments typical = Arguments.of("config/default.xml", "config/default.xml");
        // 2. Empty string (valid value)
        Arguments empty = Arguments.of("", "");
        // 3. Null value
        Arguments nullVal = Arguments.of(null, null);
        // 4. Very long string (10 000 characters)
        StringBuilder sb = new StringBuilder();
        String chunk = "aVeryLongResourceName_";
        while (sb.length() < 10_000) {
            sb.append(chunk);
        }
        String longString = sb.substring(0, 10_000);
        Arguments longStringArg = Arguments.of(longString, longString);
        // 5. Unicode + query‑parameter rich string
        String unicode = "classpath:/my‑resources/äöü/文件.xml?param=1&flag=true";
        Arguments unicodeArg = Arguments.of(unicode, unicode);
        return Stream.of(typical, empty, nullVal, longStringArg, unicodeArg);
    }

    @Test
    @DisplayName("setResource should store the provided non‑null value")
    void setResourceStoresValue() {
        // GIVEN
        String expectedResource = "classpath:my-config.xml";
        // WHEN
        includeModel.setResource(expectedResource);
        // THEN
        assertEquals(expectedResource, includeModel.getResource(), "The resource value returned by getResource() should match the value set by setResource()");
    }

    @Test
    @DisplayName("setResource should accept and store a null value")
    void setResourceAcceptsNull() {
        // GIVEN
        String expectedResource = null;
        // WHEN
        includeModel.setResource(expectedResource);
        // THEN
        assertNull(includeModel.getResource(), "The resource field should be null after setting a null value");
    }

    @Test
    @DisplayName("setResource should not affect other properties")
    void setResourceDoesNotChangeOtherFields() {
        // GIVEN
        includeModel.setFile("someFile.xml");
        includeModel.setUrl("http://example.com/config");
        includeModel.setOptional("true");
        String newResource = "classpath:new-config.xml";
        // WHEN
        includeModel.setResource(newResource);
        // THEN
        assertEquals("someFile.xml", includeModel.getFile(), "File property must remain unchanged");
        assertEquals("http://example.com/config", includeModel.getUrl(), "Url property must remain unchanged");
        assertEquals("true", includeModel.getOptional(), "Optional property must remain unchanged");
        assertEquals(newResource, includeModel.getResource(), "Resource property must be updated");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for single‑call scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setResource(''{0}'') → getResource() = ''{1}''")
    @MethodSource("provideSingleCallResources")
    @DisplayName("setResource stores the supplied value (single call scenarios)")
    void setResourceSingleCall(String input, String expected) {
        // WHEN
        includeModel.setResource(input);
        // THEN
        assertEquals(expected, includeModel.getResource(), () -> "Expected getResource() to return the value set via setResource()");
    }

    /* -------------------------------------------------------------
     *  Test for multiple invocations – last call wins
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Calling setResource twice overwrites the previous value")
    void setResourceMultipleCallsOverwrite() {
        // GIVEN
        includeModel.setResource("first.xml");
        // WHEN – second call
        includeModel.setResource("second.xml");
        // THEN
        assertEquals("second.xml", includeModel.getResource(), "The resource value should reflect the last call to setResource()");
    }

    /* -------------------------------------------------------------
     *  Test that setting resource does not affect other fields
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("setResource must not modify other properties (optional, file, url)")
    void setResourceDoesNotAffectOtherProperties() {
        // GIVEN – set other fields first
        includeModel.setOptional("true");
        includeModel.setFile("/tmp/config.xml");
        includeModel.setUrl("http://example.com/config");
        // WHEN – set the resource
        includeModel.setResource("onlyResource.xml");
        // THEN – verify each property independently
        assertEquals("onlyResource.xml", includeModel.getResource(), "Resource should be updated to the supplied value");
        assertEquals("true", includeModel.getOptional(), "Optional property must remain unchanged");
        assertEquals("/tmp/config.xml", includeModel.getFile(), "File property must remain unchanged");
        assertEquals("http://example.com/config", includeModel.getUrl(), "Url property must remain unchanged");
    }
}
