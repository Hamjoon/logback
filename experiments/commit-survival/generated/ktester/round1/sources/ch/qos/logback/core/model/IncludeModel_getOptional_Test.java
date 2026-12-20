package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class IncludeModel_getOptional_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly necessary but keeps the pattern clear.
        includeModel = null;
    }

    static Stream<Arguments> provideEmptyOrNullValues() {
        return Stream.of(// empty string
        Arguments.of("", ""), // explicit null
        Arguments.of(null, null));
    }

    static Stream<Arguments> provideMultipleSetScenarios() {
        return Stream.of(Arguments.of("first", "second", "second"), Arguments.of("alpha", null, null));
    }

    static Stream<Arguments> provideWhitespaceAndSpecialValues() {
        return Stream.of(// spaces
        Arguments.of("   "), // tab, newline, carriage return
        Arguments.of("\t\n\r"), // assorted punctuation
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?"));
    }

    @Test
    @DisplayName("getOptional() returns null when no optional value has been set")
    void getOptional_ReturnsNullByDefault() {
        // Given – a freshly constructed IncludeModel (set up in @BeforeEach)
        // When
        String result = includeModel.getOptional();
        // Then
        assertNull(result, "Optional should be null when not set");
    }

    @Test
    @DisplayName("getOptional() returns the value previously set via setOptional(String)")
    void getOptional_ReturnsValueSetBySetter() {
        // Given
        String expected = "true";
        // When
        includeModel.setOptional(expected);
        String actual = includeModel.getOptional();
        // Then
        assertEquals(expected, actual, "Optional getter should return the value set by the setter");
    }

    @Test
    @DisplayName("getOptional() correctly handles empty string")
    void getOptional_HandlesEmptyString() {
        // Given
        String expected = "";
        // When
        includeModel.setOptional(expected);
        String actual = includeModel.getOptional();
        // Then
        assertEquals(expected, actual, "Optional getter should return an empty string when set to empty");
    }

    @Test
    @DisplayName("getOptional() correctly handles arbitrary string values")
    void getOptional_HandlesArbitraryValues() {
        // Given
        String[] testValues = { "false", "maybe", "123", "some-optional-value" };
        for (String value : testValues) {
            // When
            includeModel.setOptional(value);
            String actual = includeModel.getOptional();
            // Then
            assertEquals(value, actual, () -> "Optional getter should return the exact value that was set: " + value);
        }
    }

    @ParameterizedTest(name = "[{index}] setOptional(\"{0}\") → getOptional() = \"{0}\"")
    @ValueSource(strings = { "true", "some/path/to/file" })
    @DisplayName("getOptional() returns the exact non‑null value set via setOptional")
    void getOptional_ReturnsValueAfterNonNullSet(String value) {
        // When
        includeModel.setOptional(value);
        String actual = includeModel.getOptional();
        // Then
        assertEquals(value, actual, () -> "Optional getter should return the value that was set: " + value);
    }

    @ParameterizedTest(name = "[{index}] setOptional({0}) → getOptional() = {0}")
    @MethodSource("provideEmptyOrNullValues")
    @DisplayName("getOptional() correctly handles empty string and null")
    void getOptional_HandlesEmptyOrNull(String input, String expected) {
        // When
        includeModel.setOptional(input);
        String actual = includeModel.getOptional();
        // Then
        assertEquals(expected, actual, () -> "Optional getter should return " + (expected == null ? "null" : "\"" + expected + "\""));
    }

    @ParameterizedTest(name = "[{index}] first=\"{0}\", second=\"{1}\" → final={2}")
    @MethodSource("provideMultipleSetScenarios")
    @DisplayName("getOptional() reflects the last value after multiple setOptional calls")
    void getOptional_MultipleSets(String first, String second, String expected) {
        // When
        includeModel.setOptional(first);
        includeModel.setOptional(second);
        String actual = includeModel.getOptional();
        // Then
        assertEquals(expected, actual, () -> "After setting first=\"" + first + "\" then second=\"" + second + "\", expected \"" + expected + "\"");
    }

    @ParameterizedTest(name = "[{index}] setOptional(\"{0}\") → getOptional() = \"{0}\"")
    @MethodSource("provideWhitespaceAndSpecialValues")
    @DisplayName("getOptional() preserves whitespace and special characters")
    void getOptional_WhitespaceAndSpecialChars(String value) {
        // When
        includeModel.setOptional(value);
        String actual = includeModel.getOptional();
        // Then
        assertEquals(value, actual, () -> "Optional getter should preserve the exact string: [" + value + "]");
    }

    @Test
    @DisplayName("getOptional() correctly returns a very large string")
    void getOptional_LargeString() {
        // Given: a string of 5,000 'a' characters
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String largeString = sb.toString();
        // When
        includeModel.setOptional(largeString);
        String actual = includeModel.getOptional();
        // Then
        assertEquals(5000, actual.length(), "Returned string should have length 5000");
        assertEquals(largeString, actual, "Returned string should match the large input exactly");
    }

    @Test
    @DisplayName("getOptional() returns an immutable String (modifying the external reference does not affect internal state)")
    void getOptional_ImmutableCheck() {
        // Given
        // creates a distinct String instance
        String mutable = new StringBuilder("mutable").toString();
        includeModel.setOptional(mutable);
        // When
        String retrieved = includeModel.getOptional();
        // Attempt to "modify" the retrieved reference – not possible with String,
        // but we can reassign the local variable to ensure the internal state stays unchanged.
        retrieved = "changed";
        // Then
        assertEquals("mutable", includeModel.getOptional(), "Internal optional value should remain unchanged after external reference manipulation");
    }

    @Test
    @DisplayName("Setting other fields does not affect getOptional() result")
    void getOptional_UnrelatedFieldsIndependence() {
        // Given: set optional together with other fields
        includeModel.setOptional("optValue");
        includeModel.setFile("filePath.xml");
        includeModel.setUrl("http://example.com/config.xml");
        includeModel.setResource("classpath:config.xml");
        // When
        String actual = includeModel.getOptional();
        // Then
        assertEquals("optValue", actual, "Optional getter should return its own value regardless of other fields being set");
    }
}
