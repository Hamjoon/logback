package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_addSubstitutionProperty_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor requires a Context and a SaxEventInterpreter.
        // Both are provided as Mockito mocks.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Supplies all input combinations described in the JSON test cases.
     *
     * @return a stream of arguments (key, value)
     */
    static Stream<Arguments> invalidInputProvider() {
        // Normal non‑null strings
        Arguments case1 = Arguments.of("someKey", "someValue");
        // Empty strings for both key and value
        Arguments case2 = Arguments.of("", "");
        // Null key, valid value
        Arguments case3 = Arguments.of(null, "validValue");
        // Valid key, null value
        Arguments case4 = Arguments.of("validKey", null);
        // Both key and value null
        Arguments case5 = Arguments.of(null, null);
        // Edge case inputs
        // whitespace key
        Arguments case6 = Arguments.of("   ", "someValue");
        // control characters
        Arguments case7 = Arguments.of("\t\n", "\r");
        // punctuation mix
        Arguments case8 = Arguments.of("key-with-dash_and_underscore", "value123!@#");
        // Cyrillic characters
        Arguments case9 = Arguments.of("ключ", "значение");
        // empty value
        Arguments case10 = Arguments.of("validKey", "");
        // empty key
        Arguments case11 = Arguments.of("", "someValue");
        // Very long strings (generated programmatically to avoid an enormous literal)
        String longKey = "a".repeat(5000);
        String longValue = "b".repeat(5000);
        Arguments case12 = Arguments.of(longKey, longValue);
        return Stream.of(case1, case2, case3, case4, case5, case6, case7, case8, case9, case10, case11, case12);
    }

    @Test
    void addSubstitutionProperty_throwsUnsupportedOperationException() {
        // Given
        String key = "sampleKey";
        String value = "sampleValue";
        // When / Then
        assertThrows(UnsupportedOperationException.class, () -> interpretationContext.addSubstitutionProperty(key, value), "addSubstitutionProperty should throw UnsupportedOperationException");
    }

    /**
     * A simple sanity test that the non‑parameterised version still behaves as expected.
     * This mirrors the original test that was provided in the framework.
     */
    @Test
    void addSubstitutionProperty_throwsUnsupportedOperationException_simple() {
        String key = "sampleKey";
        String value = "sampleValue";
        assertThrows(UnsupportedOperationException.class, () -> interpretationContext.addSubstitutionProperty(key, value), "addSubstitutionProperty should throw UnsupportedOperationException");
    }
}
