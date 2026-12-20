package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getProperty_Test {

    // ------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test with the mocked dependencies.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Provides a stream of arguments for the normal delegation tests.
     * Each argument consists of:
     *   - key to pass to {@code getProperty}
     *   - value that the mocked {@link Context} should return (may be {@code null})
     *   - a short description (used only for readability)
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> normalKeyProvider() {
        String longKey = "a".repeat(10_000);
        return Stream.of(// Existing property key
        org.junit.jupiter.params.provider.Arguments.of("myKey", "myValue", "Existing property key"), // Missing property key
        org.junit.jupiter.params.provider.Arguments.of("unknownKey", null, "Missing property key"), // Null key argument
        org.junit.jupiter.params.provider.Arguments.of(null, null, "Null key argument"), // Empty string key
        org.junit.jupiter.params.provider.Arguments.of("", "emptyValue", "Empty string key"), // Key with leading and trailing whitespace
        org.junit.jupiter.params.provider.Arguments.of("  spacedKey  ", "whitespaceValue", "Key with leading and trailing whitespace"), // Key containing special characters
        org.junit.jupiter.params.provider.Arguments.of("!@#$%^&*()", "specialValue", "Key containing special characters"), // Unicode key
        org.junit.jupiter.params.provider.Arguments.of("ключ", "unicodeValue", "Unicode key"), // Very long key
        org.junit.jupiter.params.provider.Arguments.of(longKey, "longValue", "Very long key"));
    }

    // ------------------------------------------------------------------------
    @Test
    void getProperty_delegatesToContext_andReturnsValue() {
        // GIVEN
        String key = "sampleKey";
        String expectedValue = "sampleValue";
        when(mockContext.getProperty(key)).thenReturn(expectedValue);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN
        assertEquals(expectedValue, actual, "The value returned by getProperty should be the one provided by the Context");
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_whenContextReturnsNull_returnsNull() {
        // GIVEN
        String key = "unknownKey";
        when(mockContext.getProperty(key)).thenReturn(null);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN
        assertNull(actual, "When the underlying Context returns null, getProperty should also return null");
        verify(mockContext, times(1)).getProperty(key);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalKeyProvider")
    void getProperty_delegatesCorrectly(String key, String expectedValue, String description) {
        // GIVEN – configure the mock Context to return the expected value for the given key
        when(mockContext.getProperty(key)).thenReturn(expectedValue);
        // WHEN
        String actual = interpretationContext.getProperty(key);
        // THEN – the returned value must match the mock's response and the mock must be invoked once
        assertEquals(expectedValue, actual, "getProperty should return the value supplied by Context for key: " + description);
        verify(mockContext, times(1)).getProperty(key);
    }

    // ------------------------------------------------------------------------
    @Test
    void getProperty_whenInternalContextIsNull_throwsNullPointerException() {
        // GIVEN – create a context with a null internal Context
        SaxEventInterpretationContext ctxWithNull = new SaxEventInterpretationContext(null, mockInterpreter);
        String anyKey = "anyKey";
        // WHEN / THEN – a NullPointerException is expected because the method dereferences the field
        assertThrows(NullPointerException.class, () -> ctxWithNull.getProperty(anyKey), "Calling getProperty when the internal Context is null must throw NullPointerException");
    }

    // ------------------------------------------------------------------------
    @Test
    void getProperty_whenContextThrowsIllegalStateException_propagatesException() {
        // GIVEN
        String key = "anyKey";
        when(mockContext.getProperty(key)).thenThrow(new IllegalStateException("boom"));
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> interpretationContext.getProperty(key), "IllegalStateException from Context.getProperty must propagate");
        assertEquals("boom", thrown.getMessage());
        verify(mockContext, times(1)).getProperty(key);
    }

    @Test
    void getProperty_whenContextThrowsNullPointerException_propagatesException() {
        // GIVEN
        String key = "anyKey";
        when(mockContext.getProperty(key)).thenThrow(new NullPointerException("null inside context"));
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> interpretationContext.getProperty(key), "NullPointerException from Context.getProperty must propagate");
        assertEquals("null inside context", thrown.getMessage());
        verify(mockContext, times(1)).getProperty(key);
    }
}
