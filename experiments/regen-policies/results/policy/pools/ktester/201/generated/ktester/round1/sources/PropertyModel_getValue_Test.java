package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyModel_getValue_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to help GC and avoid accidental reuse
        propertyModel = null;
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> stringValueProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("alpha", "alpha"), org.junit.jupiter.params.provider.Arguments.of("", ""), org.junit.jupiter.params.provider.Arguments.of("!@#", "!@#"));
    }

    @Test
    @DisplayName("getValue() should return the value that was set via setValue()")
    void testGetValueReturnsSetValue() {
        // given
        String expected = "someValue";
        propertyModel.setValue(expected);
        // when
        String actual = propertyModel.getValue();
        // then
        assertEquals(expected, actual, "getValue() should return the value that was previously set");
    }

    @Test
    @DisplayName("getValue() should return null when no value has been set")
    void testGetValueWhenNotSetReturnsNull() {
        // given
        // No call to setValue(); the default state is expected to be null
        // when
        String actual = propertyModel.getValue();
        // then
        assertNull(actual, "getValue() should return null if no value has been assigned");
    }

    @Test
    @DisplayName("A newly created PropertyModel should return null for getValue() before any value is set.")
    void testInitialValueReturnsNull() {
        // given – fresh instance, no setValue() call
        // when
        String actual = propertyModel.getValue();
        // then
        assertNull(actual, "A newly created PropertyModel must return null for getValue() when no value has been set.");
    }

    @Test
    @DisplayName("After calling setValue(\"simpleValue\"), getValue() must return the same string.")
    void testSetAndGetSimpleString() {
        // given
        String expected = "simpleValue";
        propertyModel.setValue(expected);
        // when
        String actual = propertyModel.getValue();
        // then
        assertEquals(expected, actual, "getValue() should return the exact string that was set via setValue().");
    }

    @Test
    @DisplayName("Setting the value to an empty string should be reflected exactly by getValue().")
    void testEmptyString() {
        // given
        String expected = "";
        propertyModel.setValue(expected);
        // when
        String actual = propertyModel.getValue();
        // then
        assertEquals(expected, actual, "getValue() must return an empty string when that is the value assigned.");
    }

    @Test
    @DisplayName("A value containing various punctuation and special characters must be returned unchanged.")
    void testSpecialCharacters() {
        // given
        String expected = "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~";
        propertyModel.setValue(expected);
        // when
        String actual = propertyModel.getValue();
        // then
        assertEquals(expected, actual, "Special characters should be preserved unchanged by getValue().");
    }

    @Test
    @DisplayName("Unicode characters, including Japanese text and emojis, should be preserved by getValue().")
    void testUnicodeCharacters() {
        // given
        String expected = "こんにちは世界 🌍🚀";
        propertyModel.setValue(expected);
        // when
        String actual = propertyModel.getValue();
        // then
        assertEquals(expected, actual, "Unicode characters and emojis must be returned exactly as set.");
    }

    @Test
    @DisplayName("A very long string (10,000 'L' characters) set via setValue must be returned in full without truncation.")
    void testLongString() {
        // given
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('L');
        }
        String expected = sb.toString();
        propertyModel.setValue(expected);
        // when
        String actual = propertyModel.getValue();
        // then
        assertEquals(10_000, actual.length(), "Returned string length should match the length of the long input.");
        assertEquals(expected, actual, "The long string must be returned unchanged.");
    }

    @Test
    @DisplayName("When setValue is called twice, the second call overwrites the first; getValue() should return the last assigned value.")
    void testMultipleSetOverrides() {
        // given
        propertyModel.setValue("firstValue");
        // overwrite
        propertyModel.setValue("secondValue");
        // when
        String actual = propertyModel.getValue();
        // then
        assertEquals("secondValue", actual, "The value returned must be the one from the most recent setValue() call.");
    }

    @Test
    @DisplayName("Explicitly setting the value to null via setValue(null) should cause getValue() to return null.")
    void testNullAssignment() {
        // given
        propertyModel.setValue(null);
        // when
        String actual = propertyModel.getValue();
        // then
        assertNull(actual, "After assigning null, getValue() must return null.");
    }

    @Test
    @DisplayName("Calling getValue() on a null PropertyModel reference should throw a NullPointerException.")
    void testNullInstanceThrowsNPE() {
        // given
        PropertyModel nullModel = null;
        // when / then
        assertThrows(NullPointerException.class, () -> nullModel.getValue(), "Invoking getValue() on a null reference must throw NullPointerException.");
    }

    /**
     * Demonstrates how several string‑based scenarios can be expressed as a
     * single parameterized test. The method is not required for the JSON
     * groups but showcases a clean way to add more cases in the future.
     */
    @ParameterizedTest(name = "{index} => value=''{0}'', expected=''{1}''")
    @MethodSource("stringValueProvider")
    @DisplayName("Parameterized test for various string values")
    void testGetValueParameterized(String input, String expected) {
        propertyModel.setValue(input);
        assertEquals(expected, propertyModel.getValue(), "Parameterized test failed for input: " + input);
    }
}