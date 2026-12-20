package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_addSubstitutionProperty_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context // dependency required by the constructor
    mockContext;

    @Mock
    SaxEventInterpreter // dependency required by the constructor
    mockInterpreter;

    // class under test
    SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test method.
        // The real SaxEventInterpretationContext constructor expects a Context and a SaxEventInterpreter.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        interpretationContext = null;
    }

    // -----------------------------------------------------------------------
    @Test
    void addSubstitutionProperty_throwsUnsupportedOperationException() {
        // GIVEN
        String key = "myKey";
        String value = "myValue";
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> interpretationContext.addSubstitutionProperty(key, value), "addSubstitutionProperty should throw UnsupportedOperationException");
    }

    /**
     * Parameterized version of the above test. It runs the same assertion
     * for several representative inputs, including empty strings and {@code null}
     * values. Even though the current implementation ignores the arguments,
     * the contract is that an {@code UnsupportedOperationException} is always
     * thrown.
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'', value=''{1}'' → UnsupportedOperationException")
    @CsvSource({ "'someKey', 'someValue'", // both empty
    "'', ''", // empty value
    "'nonNullKey', ''", // empty key
    "'', 'nonNullValue'", // literal null string for value
    "'nullKey', null", // literal null string for key
    "null, 'nullValue'" })
    void addSubstitutionProperty_variousInputs_throwsUnsupportedOperationException(String key, String value) {
        // GIVEN
        // The CSV source may provide the literal string "null". Treat it as a real null reference.
        String effectiveKey = "null".equals(key) ? null : key;
        String effectiveValue = "null".equals(value) ? null : value;
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> interpretationContext.addSubstitutionProperty(effectiveKey, effectiveValue), () -> String.format("addSubstitutionProperty(%s, %s) should throw UnsupportedOperationException", effectiveKey, effectiveValue));
    }
}
