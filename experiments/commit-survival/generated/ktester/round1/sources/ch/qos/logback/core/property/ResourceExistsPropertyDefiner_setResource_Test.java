package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ResourceExistsPropertyDefiner_setResource_Test {

    /**
     * Instance under test.
     */
    private ResourceExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        definer = new ResourceExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in long test suites.
        definer = null;
    }

    @Test
    @DisplayName("setResource stores the supplied string and getResource returns it")
    void setResource_ShouldStoreValue() {
        // given
        String expectedResource = "classpath:my/config.xml";
        // when
        definer.setResource(expectedResource);
        // then
        assertEquals(expectedResource, definer.getResource(), "The resource string set via setResource should be returned by getResource");
    }

    @Test
    @DisplayName("setResource accepts null without throwing")
    void setResource_ShouldAcceptNull() {
        // given
        String expectedResource = null;
        // when
        definer.setResource(expectedResource);
        // then
        assertNull(definer.getResource(), "When null is passed to setResource, getResource should return null");
    }

    @ParameterizedTest(name = "[{index}] setResource(''{0}'') should be returned unchanged")
    @ValueSource(strings = { // empty string
    "", // whitespace only
    "   ", "classpath:/app.properties", "file:/tmp/some%20file.txt", "http://example.com/resource" })
    @DisplayName("setResource correctly stores various non‑null strings")
    void setResource_ShouldHandleVariousStrings(String input) {
        // when
        definer.setResource(input);
        // then
        assertEquals(input, definer.getResource(), () -> "Expected getResource() to return the exact string that was set: '" + input + "'");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("setResource correctly handles null and empty strings")
    void setResource_ShouldHandleNullAndEmpty(String input) {
        // when
        definer.setResource(input);
        // then
        assertEquals(input, definer.getResource(), () -> "Expected getResource() to return the same value that was set (null or empty).");
    }

    @Test
    @DisplayName("Multiple calls to setResource replace the previous value")
    void setResource_MultipleInvocations_ShouldOverridePreviousValue() {
        // first set
        String first = "classpath:first.xml";
        definer.setResource(first);
        assertEquals(first, definer.getResource(), "First call to setResource should be reflected by getResource");
        // second set
        String second = "classpath:second.xml";
        definer.setResource(second);
        assertEquals(second, definer.getResource(), "Second call to setResource should override the previous value");
    }
}
