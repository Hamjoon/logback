package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class AppenderRefModel_getRef_Test {

    private AppenderRefModel appenderRefModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appenderRefModel = new AppenderRefModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and ensure no accidental reuse.
        appenderRefModel = null;
    }

    /**
     * Supplies a range of strings that exercise whitespace handling,
     * special characters, Unicode characters and very long inputs.
     */
    private static Stream<Arguments> provideStringValues() {
        return Stream.of(// Whitespace only
        Arguments.of("   ", "Whitespace string"), // A collection of punctuation and symbols
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "Special characters"), // Unicode characters, including an emoji
        Arguments.of("日志记录器-🚀", "Unicode characters"), // Very long string (2 000 'a' characters)
        Arguments.of(generateLongString(2000), "Long string"));
    }

    /**
     * Generates a string consisting of the character {@code 'a'} repeated {@code length} times.
     *
     * @param length the desired length of the string
     * @return a string of repeated 'a' characters
     */
    private static String generateLongString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append('a');
        }
        return sb.toString();
    }

    @Test
    @DisplayName("getRef() should return null when ref is not set")
    void getRef_ReturnsNull_WhenNotSet() {
        // Given: a newly constructed AppenderRefModel (ref not set)
        // When:
        String actual = appenderRefModel.getRef();
        // Then:
        assertNull(actual, "Expected getRef() to return null when ref has not been set");
    }

    @Test
    @DisplayName("getRef() should return the value set via setRef(String)")
    void getRef_ReturnsValue_AfterSet() {
        // Given:
        String expected = "myAppender";
        appenderRefModel.setRef(expected);
        // When:
        String actual = appenderRefModel.getRef();
        // Then:
        assertEquals(expected, actual, "getRef() should return the value that was set");
        // Also verify that the returned reference is the same object (identity)
        assertSame(expected, actual, "getRef() should return the same String instance that was set");
    }

    @Test
    @DisplayName("getRef() should handle empty string correctly")
    void getRef_ReturnsEmptyString_WhenSetToEmpty() {
        // Given:
        String expected = "";
        appenderRefModel.setRef(expected);
        // When:
        String actual = appenderRefModel.getRef();
        // Then:
        assertEquals(expected, actual, "getRef() should correctly return an empty string");
    }

    @Test
    @DisplayName("getRef() should handle null assignment via setRef")
    void getRef_ReturnsNull_AfterExplicitNullSet() {
        // Given:
        appenderRefModel.setRef(null);
        // When:
        String actual = appenderRefModel.getRef();
        // Then:
        assertNull(actual, "getRef() should return null after setRef(null) is called");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("provideStringValues")
    void getRef_ReturnsExactValue_ForVariousInputs(String input, String description) {
        // Given: set the provided string as the reference
        appenderRefModel.setRef(input);
        // When: retrieve it via getRef()
        String actual = appenderRefModel.getRef();
        // Then: the value must be equal and the same instance must be returned
        assertEquals(input, actual, "getRef() should return the exact value for the " + description);
        assertSame(input, actual, "getRef() should return the same String instance for the " + description);
    }
}
