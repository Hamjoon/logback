package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getProperty_Test {

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    // for manual reset if needed
    private AutoCloseable mocksCloseable;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (not strictly required with @ExtendWith,
        // but kept for completeness if additional manual mocks are added later).
        mocksCloseable = MockitoAnnotations.openMocks(this);
        // Create the object under test with the mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the open mocks to avoid memory leaks.
        if (mocksCloseable != null) {
            mocksCloseable.close();
        }
    }

    @Test
    void getProperty_delegatesToContext_andReturnsValue() {
        // GIVEN
        String key = "sample.key";
        String expectedValue = "sampleValue";
        when(mockContext.getProperty(key)).thenReturn(expectedValue);
        // WHEN
        String actualValue = interpretationContext.getProperty(key);
        // THEN
        assertEquals(expectedValue, actualValue, "The value returned by getProperty should match the one provided by the Context");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_whenContextReturnsNull_returnsNull() {
        // GIVEN
        String key = "missing.key";
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN
        String actualValue = interpretationContext.getProperty(key);
        // THEN
        assertNull(actualValue, "When the Context returns null, getProperty should also return null");
        verify(mockContext, times(1)).getProperty(key);
    }

    @ParameterizedTest(name = "[{index}] key=\"{0}\" → null")
    @CsvSource({ // key not present
    "'non.existent'", // empty string key – Context treats it as absent
    "''", // whitespace only key – also absent
    "'   '", // key with special characters – absent
    "'prop!@#'" })
    void getProperty_whenKeyNotFound_returnsNull(String key) {
        // GIVEN
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN
        assertNull(actual, "For a non‑existent or invalid key the method should forward the null result from Context");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_whenContextReturnsEmptyString_returnsEmptyString() {
        // GIVEN
        String key = "empty.value";
        when(mockContext.getProperty(key)).thenReturn("");
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN
        assertEquals("", actual, "If the underlying Context stores an empty string, getProperty must return that empty string");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_withUnicodeKeyAndValue_returnsUnicodeValue() {
        // GIVEN
        String key = "unicode.key";
        // Russian word for "value"
        String unicodeValue = "значение";
        when(mockContext.getProperty(key)).thenReturn(unicodeValue);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN
        assertEquals(unicodeValue, actual, "Unicode characters in keys and values should be handled transparently");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_whenContextIsNull_throwsNullPointerException() {
        // GIVEN: create a new interpretation context with a null Context reference
        SaxEventInterpretationContext ctxWithNull = new SaxEventInterpretationContext(null, mockInterpreter);
        String key = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ctxWithNull.getProperty(key), "If the underlying Context reference is null, getProperty should propagate a NullPointerException");
    }
}
