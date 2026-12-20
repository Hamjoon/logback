package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ComponentModel_getClassName_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ComponentModel componentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new instance before each test to guarantee isolation.
        componentModel = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference; not strictly required but keeps the pattern clear.
        componentModel = null;
    }

    /**
     * Provides a stream of arguments: the value to set via {@code setClassName}
     * and the expected value returned by {@code getClassName}.
     */
    private static Stream<Arguments> classNameProvider() {
        return Stream.of(// whitespace‑only string – should be returned unchanged
        Arguments.of("   ", "   "), // explicit null assignment – getter must return null
        Arguments.of(null, null), // long string (100 characters) – ensure no truncation
        Arguments.of(generateLongString(100), generateLongString(100)));
    }

    /**
     * Generates a string consisting of the character {@code 'A'} repeated {@code length} times.
     *
     * @param length desired length of the string
     * @return the generated string
     */
    private static String generateLongString(int length) {
        return "A".repeat(length);
    }

    @Test
    @DisplayName("getClassName() returns null when no class name has been set")
    void getClassName_returnsNullByDefault() {
        // Given: a newly constructed ComponentModel (set up in @BeforeEach)
        // When
        String result = componentModel.getClassName();
        // Then
        assertNull(result, "Expected className to be null before any value is set");
    }

    @Test
    @DisplayName("getClassName() returns the value that was set via setClassName")
    void getClassName_returnsValueSetBySetter() {
        // Given
        String expected = "ch.qos.logback.core.encoder.PatternLayoutEncoder";
        componentModel.setClassName(expected);
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals(expected, actual, "Getter should return the exact value supplied to the setter");
    }

    @Test
    @DisplayName("getClassName() correctly handles empty string")
    void getClassName_handlesEmptyString() {
        // Given
        String expected = "";
        componentModel.setClassName(expected);
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals(expected, actual, "Getter should return empty string when that is set");
    }

    @ParameterizedTest(name = "[{index}] setClassName(\"{0}\") → getClassName() == \"{1}\"")
    @MethodSource("classNameProvider")
    @DisplayName("Parameterized tests for various className edge cases")
    void getClassName_parameterizedEdgeCases(String toSet, String expected) {
        // Given – set the className (may be null)
        componentModel.setClassName(toSet);
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals(expected, actual, () -> "After setClassName(" + String.valueOf(toSet) + "), getClassName() should return " + String.valueOf(expected));
    }
}
