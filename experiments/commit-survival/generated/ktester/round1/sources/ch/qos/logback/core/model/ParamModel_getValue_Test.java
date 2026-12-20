package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ParamModel_getValue_Test {

    private ParamModel paramModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        paramModel = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        paramModel = null;
    }

    /**
     * Supplies the combinations of input strings and the expected return values for the
     * {@link #getValueReturnsExactString(String, String)} test.
     */
    private static Stream<Arguments> provideValuesForGetValue() {
        return Stream.of(// Empty string case
        Arguments.of("", ""), // Regular non‑empty string case
        Arguments.of("testValue", "testValue"), // Literal "null" string case
        Arguments.of("null", "null"));
    }

    @Test
    @DisplayName("getValue() returns null when the value has not been set")
    void getValueReturnsNullWhenUnset() {
        // Given: a newly created ParamModel (set up in @BeforeEach)
        // When:
        String actual = paramModel.getValue();
        // Then:
        assertNull(actual, "Expected getValue() to return null when no value has been set");
    }

    @Test
    @DisplayName("getValue() returns the value that was set via setValue")
    void getValueReturnsSetValue() {
        // Given:
        String expected = "sampleValue";
        paramModel.setValue(expected);
        // When:
        String actual = paramModel.getValue();
        // Then:
        assertEquals(expected, actual, "getValue() should return the value that was set");
    }

    @Test
    @DisplayName("getValue() does not modify the stored value")
    void getValueIsNonMutating() {
        // Given:
        String expected = "immutableTest";
        paramModel.setValue(expected);
        // When:
        // invoke getter
        paramModel.getValue();
        // Then:
        assertEquals(expected, paramModel.getValue(), "Calling getValue() should not change the stored value");
    }

    /**
     * Parameterized test covering the edge‑case strings described in the JSON test cases:
     * <ul>
     *   <li>empty string</li>
     *   <li>regular non‑empty string ("testValue")</li>
     *   <li>the literal string "null"</li>
     * </ul>
     *
     * The test asserts that {@code getValue()} returns exactly the string that was supplied
     * to {@code setValue()}.
     */
    @ParameterizedTest(name = "[{index}] setValue({0}) → getValue() = {1}")
    @MethodSource("provideValuesForGetValue")
    @DisplayName("getValue() returns the exact string passed to setValue")
    void getValueReturnsExactString(String input, String expected) {
        // Given:
        paramModel.setValue(input);
        // When:
        String actual = paramModel.getValue();
        // Then:
        assertEquals(expected, actual, () -> String.format("Expected getValue() to return \"%s\" after setValue(\"%s\")", expected, input));
    }
}
