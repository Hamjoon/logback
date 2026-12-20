package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class NamedComponentModel_getName_Test {

    /**
     * Instance of the class under test.
     */
    private NamedComponentModel namedComponentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        namedComponentModel = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in long test suites.
        namedComponentModel = null;
    }

    /**
     * Supplies test arguments for {@link #getName_ReturnsExactValue_ForVariousInputs}.
     *
     * @return a stream of {@link Arguments} where each argument consists of
     *         {@code (String setNameValue, String expectedGetNameResult)}.
     */
    private static Stream<Arguments> provideNamesForGetName() {
        // Empty string case
        Arguments empty = Arguments.of("", "");
        // Whitespace‑only case (three spaces)
        Arguments whitespace = Arguments.of("   ", "   ");
        // Very long string (1000 characters). Using repeat for readability.
        String longString = "VeryLongComponentName_" + "x".repeat(1000);
        Arguments veryLong = Arguments.of(longString, longString);
        return Stream.of(empty, whitespace, veryLong);
    }

    @Test
    @DisplayName("getName() returns null when name has not been set")
    void getName_ReturnsNull_WhenNameNotSet() {
        // Given: a newly created NamedComponentModel with no name assigned.
        // (Setup performed in @BeforeEach)
        // When
        String actualName = namedComponentModel.getName();
        // Then
        assertNull(actualName, "Expected getName() to return null when no name is set");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName(String)")
    void getName_ReturnsSetValue() {
        // Given
        String expectedName = "myComponent";
        namedComponentModel.setName(expectedName);
        // When
        String actualName = namedComponentModel.getName();
        // Then
        assertEquals(expectedName, actualName, "getName() should return the exact value that was set via setName()");
    }

    @Test
    @DisplayName("getName() returns the latest value after multiple setName calls")
    void getName_ReturnsLatestValue_AfterMultipleSets() {
        // Given
        namedComponentModel.setName("first");
        namedComponentModel.setName("second");
        namedComponentModel.setName("finalName");
        // When
        String actualName = namedComponentModel.getName();
        // Then
        assertEquals("finalName", actualName, "getName() should reflect the most recent value assigned by setName()");
    }

    /**
     * Parameterized test that covers a variety of edge‑case inputs:
     * <ul>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     *   <li>very long string (1000 characters)</li>
     * </ul>
     *
     * The expected value is simply the value that was set via {@code setName}.
     */
    @ParameterizedTest(name = "[{index}] setName({0}) → getName() = {1}")
    @MethodSource("provideNamesForGetName")
    @DisplayName("getName() returns the exact value that was set for various inputs")
    void getName_ReturnsExactValue_ForVariousInputs(String input, String expected) {
        // Given
        namedComponentModel.setName(input);
        // When
        String actual = namedComponentModel.getName();
        // Then
        assertEquals(expected, actual, () -> "Expected getName() to return the same string that was set via setName()");
    }
}
