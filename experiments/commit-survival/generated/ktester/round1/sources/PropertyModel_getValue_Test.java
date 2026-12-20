package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class PropertyModel_getValue_Test {

    /**
     * Instance under test – created fresh before each test method.
     */
    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // PropertyModel has a public no‑arg constructor inherited from NamedModel.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        propertyModel = null;
    }

    /**
     * Supplies a single test case containing a variety of special characters.
     * The string mirrors the one defined in the JSON test case.
     */
    private static Stream<String> specialCharactersProvider() {
        // The JSON expected value:
        // "!@#$%^&*()_+-=[]{}|;':\",./<>?"
        String special = "!@#$%^&*()_+-=[]{}|;':\\\",./<>?";
        return Stream.of(special);
    }

    @Test
    @DisplayName("getValue() returns null when value has not been set")
    void getValue_returnsNullWhenUnset() {
        // Given – a freshly created PropertyModel (set up in @BeforeEach)
        // When
        String actual = propertyModel.getValue();
        // Then
        assertNull(actual, "Expected getValue() to return null when no value has been set");
    }

    @Test
    @DisplayName("getValue() returns the value that was set via setValue()")
    void getValue_returnsPreviouslySetValue() {
        // Given
        String expected = "somePropertyValue";
        propertyModel.setValue(expected);
        // When
        String actual = propertyModel.getValue();
        // Then
        assertEquals(expected, actual, "getValue() should return the value set by setValue()");
    }

    @Test
    @DisplayName("getValue() reflects the most recent setValue() call")
    void getValue_reflectsLatestAssignment() {
        // Given multiple assignments
        propertyModel.setValue("first");
        propertyModel.setValue("second");
        propertyModel.setValue("final");
        // When
        String actual = propertyModel.getValue();
        // Then
        assertEquals("final", actual, "getValue() should reflect the latest value assigned");
    }

    @Test
    @DisplayName("setValue(null) results in getValue() returning null")
    void setValue_nullResultsInNullReturn() {
        // Given
        propertyModel.setValue(null);
        // When
        String actual = propertyModel.getValue();
        // Then
        assertNull(actual, "After setting null, getValue() should return null");
    }

    @Test
    @DisplayName("PropertyModel.getValue - default state")
    void getValue_defaultState() {
        // Description: When a new PropertyModel instance is created and no value
        // has been set, getValue() should return null.
        // When
        String actual = propertyModel.getValue();
        // Then
        assertNull(actual, "Expected getValue() to return null for a freshly created instance");
    }

    @Test
    @DisplayName("PropertyModel.getValue - typical non‑null value")
    void getValue_typicalNonNullValue() {
        // Description: After calling setValue(\"exampleValue\") on a PropertyModel
        // instance, getValue() should return the exact string that was set.
        // Given
        String expected = "exampleValue";
        propertyModel.setValue(expected);
        // When
        String actual = propertyModel.getValue();
        // Then
        assertEquals(expected, actual, "getValue() should return the value that was set via setValue()");
    }

    @Test
    @DisplayName("PropertyModel.getValue - empty string")
    void getValue_emptyString() {
        // Description: If setValue(\"\") is used to assign an empty string,
        // getValue() must return an empty string (not null).
        // Given
        String expected = "";
        propertyModel.setValue(expected);
        // When
        String actual = propertyModel.getValue();
        // Then
        assertEquals(expected, actual, "getValue() should return an empty string when that is the value set");
    }

    @ParameterizedTest(name = "Special characters test – value: \"{0}\"")
    @MethodSource("specialCharactersProvider")
    @DisplayName("PropertyModel.getValue - special characters")
    void getValue_specialCharacters(String input) {
        // Description: Set value to a string containing special characters;
        // getValue() should return the same string with all characters preserved.
        // Given
        propertyModel.setValue(input);
        // When
        String actual = propertyModel.getValue();
        // Then
        assertEquals(input, actual, "getValue() must preserve all special characters of the assigned string");
    }
}
