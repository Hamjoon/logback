package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class IncludeModel_getOptional_Test {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new IncludeModel before each test to guarantee isolation.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly necessary but makes the intent clear.
        includeModel = null;
    }

    /**
     * Supplies the test data for {@link #testGetOptionalDefault(String, String[], String)}.
     *
     * <p>Each {@link Arguments} object contains:
     * <ul>
     *   <li>a human‑readable description (from the JSON),</li>
     *   <li>the input array (empty for this case),</li>
     *   <li>the expected result (null).</li>
     * </ul>
     */
    private static Stream<Arguments> provideGetOptionalDefaultCases() {
        return Stream.of(// JSON: {'group': 'GetOptional_Default', 'cases': [{'input': [], 'expected': None, 'description': 'When a new IncludeModel instance is created and no optional value is set, getOptional() should return null.'}]}
        Arguments.of("When a new IncludeModel instance is created and no optional value is set, getOptional() should return null.", new String[] {}, null));
    }

    @Test
    @DisplayName("getOptional() returns the value set via setOptional()")
    void testGetOptionalReturnsSetValue() {
        // GIVEN
        String expected = "true";
        // WHEN
        includeModel.setOptional(expected);
        String actual = includeModel.getOptional();
        // THEN
        assertEquals(expected, actual, "IncludeModel#getOptional() should return the value that was set");
    }

    @Test
    @DisplayName("getOptional() returns null when no value has been set")
    void testGetOptionalReturnsNullWhenUnset() {
        // GIVEN – no call to setOptional()
        // WHEN
        String actual = includeModel.getOptional();
        // THEN
        assertNull(actual, "IncludeModel#getOptional() should return null if setOptional() has never been invoked");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideGetOptionalDefaultCases")
    @DisplayName("GetOptional_Default – default behaviour")
    void testGetOptionalDefault(String description, String[] input, String expected) {
        // The JSON case does not require any input manipulation; we simply
        // invoke the getter on a freshly created instance.
        // GIVEN – includeModel is already a new instance (setUp @BeforeEach)
        // WHEN
        String actual = includeModel.getOptional();
        // THEN
        assertEquals(expected, actual, () -> "Scenario: " + description + " – expected null when optional is unset");
    }
}
