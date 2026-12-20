package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ParamModel_getValue_Test {

    /**
     * Instance of the class under test.
     */
    private ParamModel paramModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        paramModel = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering references exist.
        paramModel = null;
    }

    @Test
    @DisplayName("getValue() should return the value previously set")
    void shouldReturnSetValue() {
        // given
        String expected = "someValue";
        paramModel.setValue(expected);
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, "getValue() must return the value set via setValue()");
    }

    @Test
    @DisplayName("getValue() should return null when no value has been set")
    void shouldReturnNullWhenValueNotSet() {
        // given – do not set any value (default is null)
        // when
        String actual = paramModel.getValue();
        // then
        assertNull(actual, "getValue() must return null when the value has not been initialized");
    }

    @Test
    @DisplayName("getValue() should return null when value is explicitly set to null")
    void shouldReturnNullWhenValueExplicitlySetToNull() {
        // given
        paramModel.setValue(null);
        // when
        String actual = paramModel.getValue();
        // then
        assertNull(actual, "getValue() must return null when the value is explicitly set to null");
    }

    @Test
    @DisplayName("getValue() should return an empty string after setValue(\"\")")
    void shouldReturnEmptyString() {
        // given
        paramModel.setValue("");
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals("", actual, "getValue() must return an empty string when setValue(\"\") is called");
    }

    @Test
    @DisplayName("getValue() should preserve leading/trailing whitespace")
    void shouldPreserveWhitespace() {
        // given
        String expected = "  spaced  ";
        paramModel.setValue(expected);
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, "Whitespace should be preserved exactly as set");
    }

    @Test
    @DisplayName("getValue() should return a long alphanumeric string without alteration")
    void shouldReturnLongAlphanumericString() {
        // given
        String expected = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        paramModel.setValue(expected);
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, "The long alphanumeric string must be returned unchanged");
    }

    @Test
    @DisplayName("getValue() should return the most recent value after resetting")
    void shouldReturnMostRecentValueAfterReset() {
        // given
        paramModel.setValue("firstValue");
        paramModel.setValue("secondValue");
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals("secondValue", actual, "After resetting, getValue() must return the latest value");
    }

    @Test
    @DisplayName("getValue() should preserve newline and tab control characters")
    void shouldPreserveControlCharacters() {
        // given
        String expected = "\n\t";
        paramModel.setValue(expected);
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, "Control characters (newline, tab) must be preserved exactly");
    }

    @Test
    @DisplayName("getValue() should preserve Unicode emoji characters")
    void shouldPreserveUnicodeCharacters() {
        // given
        String expected = "😀🚀";
        paramModel.setValue(expected);
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, "Unicode characters must be returned without loss or corruption");
    }

    @Test
    @DisplayName("getValue() should correctly handle a very long string (10,000 characters)")
    void shouldHandleVeryLongString() {
        // given
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String expected = sb.toString();
        paramModel.setValue(expected);
        // when
        String actual = paramModel.getValue();
        // then
        assertEquals(expected, actual, "The very long string must be returned unchanged, without truncation");
    }
}
