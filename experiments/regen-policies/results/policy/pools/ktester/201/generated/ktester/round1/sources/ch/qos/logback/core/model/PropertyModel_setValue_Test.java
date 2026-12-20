package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class PropertyModel_setValue_Test {

    /**
     * Instance under test, created fresh before each test method.
     */
    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        propertyModel = null;
    }

    /**
     * Provides the data for {@link #testSetValue(String, String, String)}.
     *
     * @return a stream of arguments: input value, expected value, description
     */
    private static Stream<Arguments> provideSetValueCases() {
        // a very long string (≈300 characters) to test that no truncation occurs
        String veryLongString = "aVeryLongString...........................................................................................................................................................................................................................................";
        return Stream.of(Arguments.of("simpleString", "simpleString", "Set a regular non‑empty string and verify getValue returns the same string."), Arguments.of("", "", "Set an empty string and ensure getValue returns an empty string (no NullPointerException)."), Arguments.of(null, null, "Set a null value and verify that getValue returns null (setter should accept null)."), Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   ", "Set a string containing leading and trailing whitespace and confirm it is preserved exactly."), Arguments.of("unicode‑测试-🚀", "unicode‑测试-🚀", "Set a string with Unicode characters and emojis to ensure proper handling of non‑ASCII characters."), Arguments.of(veryLongString, veryLongString, "Set a very long string (several hundred characters) to verify the setter stores it without truncation."));
    }

    @Test
    @DisplayName("setValue should store the provided string and be retrievable via getValue")
    void testSetValue() {
        // given
        String expected = "someValue";
        // when
        propertyModel.setValue(expected);
        // then
        assertEquals(expected, propertyModel.getValue(), "The value returned by getValue() should match the value passed to setValue()");
    }

    @Test
    @DisplayName("setValue should allow overwriting an existing value")
    void testSetValueOverwrite() {
        // given
        propertyModel.setValue("initial");
        String newValue = "updated";
        // when
        propertyModel.setValue(newValue);
        // then
        assertEquals(newValue, propertyModel.getValue(), "Subsequent calls to setValue should replace the previous value");
    }

    @Test
    @DisplayName("setValue should accept null without throwing")
    void testSetValueWithNull() {
        // when
        propertyModel.setValue(null);
        // then
        assertNull(propertyModel.getValue(), "When null is passed to setValue, getValue should return null");
    }
}
