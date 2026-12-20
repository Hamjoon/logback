package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ParamModel_setValue_Test {

    private ParamModel paramModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        paramModel = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in large test suites.
        paramModel = null;
    }

    @Test
    @DisplayName("setValue should store the provided non‑null string")
    void setValueStoresNonNullString() {
        // given
        String expected = "someValue";
        // when
        paramModel.setValue(expected);
        // then
        assertEquals(expected, paramModel.getValue(), "The value returned by getValue() should match the string passed to setValue()");
    }

    @Test
    @DisplayName("setValue should allow null values")
    void setValueAcceptsNull() {
        // given
        String expected = null;
        // when
        paramModel.setValue(expected);
        // then
        assertNull(paramModel.getValue(), "After setting a null value, getValue() should return null");
    }

    /**
     * Parameterized test covering a range of typical and edge‑case strings,
     * including empty, whitespace, Unicode characters and special symbols.
     *
     * The test asserts that the value stored by {@code setValue} can be retrieved
     * unchanged via {@code getValue}.
     */
    @ParameterizedTest(name = "setValue should correctly store \"{0}\"")
    @ValueSource(strings = { // empty string
    "", // single space
    " ", // whitespace characters
    "\t\n", // simple word
    "simple", // digits
    "1234567890", // dash
    "value-with-dash", // underscore
    "value_with_underscore", // dot
    "value.with.dot", // commas
    "value,with,comma", // semicolons
    "value;with;semicolon", // colon
    "value:with:colon", // slash
    "value/with/slash", // backslash
    "value\\with\\backslash", // email‑like
    "value@domain.com", // Chinese characters
    "汉字测试", // emoji
    "emoji-😀-test", // spaces around
    "   leading and trailing spaces   " })
    @DisplayName("setValue should store various non‑null strings unchanged")
    void setValueStoresVariousStrings(String input) {
        // when
        paramModel.setValue(input);
        // then
        assertEquals(input, paramModel.getValue(), () -> "Expected getValue() to return the exact string that was set: \"" + input + "\"");
    }

    /**
     * Explicit test that {@code setValue(null)} does not throw any exception.
     * This complements the {@code setValueAcceptsNull} test which only checks the state.
     */
    @Test
    @DisplayName("setValue(null) should not throw")
    void setValueNullDoesNotThrow() {
        assertDoesNotThrow(() -> paramModel.setValue(null), "Calling setValue(null) should not throw any exception");
        assertNull(paramModel.getValue(), "After setting null, getValue() must return null");
    }

    /**
     * Defensive test: calling {@code setValue} repeatedly should always reflect the last value.
     */
    @Test
    @DisplayName("setValue should overwrite previous value")
    void setValueOverwritesPrevious() {
        // first assignment
        paramModel.setValue("first");
        assertEquals("first", paramModel.getValue(), "Initial value should be stored correctly");
        // second assignment
        paramModel.setValue("second");
        assertEquals("second", paramModel.getValue(), "Subsequent call to setValue should overwrite the previous value");
    }
}