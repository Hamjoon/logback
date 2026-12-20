package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NamedComponentModel_getName_Test {

    /**
     * Instance under test.
     */
    private NamedComponentModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly necessary but keeps the pattern clear.
        model = null;
    }

    @Test
    @DisplayName("getName() returns null when name has not been set")
    void getName_returnsNullWhenNotSet() {
        // Given: a newly created NamedComponentModel with no name assigned.
        // When: we call getName().
        String result = model.getName();
        // Then: the result should be null.
        assertNull(result, "Expected getName() to return null when name is not set");
    }

    @Test
    @DisplayName("getName() returns the exact value set via setName")
    void getName_returnsValueSetBySetName() {
        // Given: a specific name.
        String expectedName = "myComponent";
        // When: we set the name and then retrieve it.
        model.setName(expectedName);
        String actualName = model.getName();
        // Then: the retrieved name matches the one we set.
        assertEquals(expectedName, actualName, "getName() should return the value previously set by setName()");
    }

    @Test
    @DisplayName("getName() returns the last value set when called multiple times")
    void getName_returnsLastSetValue() {
        // Given: two different names set sequentially.
        String firstName = "first";
        String secondName = "second";
        // When: we set the first name, then the second, and finally call getName().
        model.setName(firstName);
        model.setName(secondName);
        String result = model.getName();
        // Then: the result should be the second (most recent) name.
        assertEquals(secondName, result, "getName() should reflect the most recent value assigned via setName()");
    }

    @ParameterizedTest(name = "setName({0}) → getName() returns {0}")
    @CsvSource({ // empty string
    "'', ''", // whitespace only
    "'   ', '   '", "'component-1', 'component-1'", // literal string "null" vs actual null (handled below)
    "'null', null" })
    @DisplayName("Parameterized test for various name values")
    void getName_parameterizedValues(String input, String expected) {
        // The CSV source cannot directly represent a null value, so we treat the literal "null"
        // as a signal to pass a real null to setName().
        String nameToSet = "null".equals(input) ? null : input;
        // When: set the name (which may be null) and retrieve it.
        model.setName(nameToSet);
        String actual = model.getName();
        // Then: the getter should return exactly what was set.
        assertEquals(nameToSet, actual, () -> "Expected getName() to return the same value that was set via setName()");
    }
}
