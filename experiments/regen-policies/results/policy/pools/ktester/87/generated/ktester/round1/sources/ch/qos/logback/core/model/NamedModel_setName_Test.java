package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class NamedModel_setName_Test {

    private NamedModel namedModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        namedModel = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector in long test suites.
        namedModel = null;
    }

    /**
     * Supplies all simple test cases (including null) extracted from the JSON
     * description.  Each {@link Arguments} contains the input string and the
     * expected string returned by {@code getName}.
     *
     * @return a stream of arguments for the parameterised test
     */
    static Stream<Arguments> provideNames() {
        return Stream.of(// Typical non‑null, non‑empty string
        Arguments.of("Alice", "Alice"), // Empty string
        Arguments.of("", ""), // Null value
        Arguments.of(null, null), // Very long string
        Arguments.of("A very long name that exceeds typical lengths used in the application, containing many characters to test handling of large strings.", "A very long name that exceeds typical lengths used in the application, containing many characters to test handling of large strings."), // Whitespace, newline, tab, emoji
        Arguments.of("John\nDoe\t🚀", "John\nDoe\t🚀"), // Leading and trailing spaces
        Arguments.of("  leading and trailing  ", "  leading and trailing  "), // Only whitespace characters
        Arguments.of(" \t \n ", " \t \n "), // Quotes and backslashes
        Arguments.of("\"quotes\" and \\ backslashes", "\"quotes\" and \\ backslashes"), // Unicode characters outside the BMP
        Arguments.of("𝔘𝔫𝔦𝔠𝔬𝔡𝔢", "𝔘𝔫𝔦𝔠𝔬𝔡𝔢"), // Single‑character string
        Arguments.of("a", "a"), // String containing a null character (U+0000)
        Arguments.of("null\u0000char", "null\u0000char"));
    }

    @Test
    @DisplayName("setName should store the provided non‑null name")
    void setNameStoresProvidedValue() {
        // GIVEN
        String expectedName = "testModel";
        // WHEN
        namedModel.setName(expectedName);
        // THEN
        assertEquals(expectedName, namedModel.getName(), "The name stored by setName should be returned by getName");
    }

    @Test
    @DisplayName("setName should allow null values")
    void setNameAcceptsNull() {
        // GIVEN
        String expectedName = null;
        // WHEN
        namedModel.setName(expectedName);
        // THEN
        assertNull(namedModel.getName(), "When null is passed to setName, getName should return null");
    }

    @Test
    @DisplayName("Calling setName twice should overwrite the previous value")
    void setNameOverwritesPreviousValue() {
        // GIVEN
        String first = "First";
        String second = "Second";
        // WHEN
        namedModel.setName(first);
        namedModel.setName(second);
        // THEN
        assertEquals(second, namedModel.getName(), "The second call to setName should replace the previously stored value");
    }

    @Test
    @DisplayName("Setting the same name repeatedly should leave the stored value unchanged")
    void setNameRepeatedSameValue() {
        // GIVEN
        String value = "Repeat";
        // WHEN
        namedModel.setName(value);
        // second call with the same value
        namedModel.setName(value);
        // THEN
        assertEquals(value, namedModel.getName(), "Repeatedly setting the same name should not alter the stored value");
    }
}
