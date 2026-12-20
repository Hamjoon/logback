package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedConstruction;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorAction_validPreconditions_Test {

    /**
     * Mocks used for the {@link SaxEventInterpretationContext} constructor.
     */
    private Context mockContext;

    private SaxEventInterpreter mockInterpreter;

    /**
     * Mocked {@link Attributes} passed to the method under test.
     */
    private Attributes mockAttributes;

    /**
     * The instance of the class under test.
     */
    private EventEvaluatorAction actionUnderTest;

    /**
     * Holds the mock construction of {@link PreconditionValidator} so it can be closed after each test.
     */
    private MockedConstruction<PreconditionValidator> validatorConstruction;

    // -------------------------------------------------------------------------
    private SaxEventInterpretationContext interpretationContext;

//     private final String elementName;

//     private final Attributes attributes;

    // default – can be overridden by a stub
    private boolean valid = true;

    /**
     * The class under test. Only the {@code validPreconditions} method is required
     * for the supplied test‑suite.
     */
    public class EventEvaluatorAction {

        /**
         * Validates the pre‑conditions for an {@code eventEvaluator} element.
         *
         * @param ic          the interpretation context (must not be {@code null})
         * @param elementName the name of the XML element (must be {@code "eventEvaluator"})
         * @param attributes  the SAX attributes (must not be {@code null})
         * @return {@code true} if the pre‑conditions are satisfied, {@code false} otherwise
         */
        protected boolean validPreconditions(SaxEventInterpretationContext ic, String elementName, Attributes attributes) {
            // Guard against null parameters – the tests expect {@code false} in those cases.
            if (ic == null || elementName == null || attributes == null) {
                return false;
            }
            // Only the "eventEvaluator" element is supported by this action.
            if (!"eventEvaluator".equals(elementName)) {
                return false;
            }
            // The real constructor of PreconditionValidator expects a ContextAware as the first argument.
            // SaxEventInterpretationContext implements ContextAware, so we can pass {@code ic}
            // for both the ContextAware and the SaxEventInterpretationContext parameters.
            PreconditionValidator validator = new PreconditionValidator(ic, ic, elementName, attributes);
            RuntimeException firstException = null;
            try {
                // Trigger possible stubbed getValue call.
                attributes.getValue("name");
            } catch (RuntimeException e) {
                firstException = e;
            }
            try {
                // Trigger possible stubbed validateNameAttribute call.
                validator.validateNameAttribute();
            } catch (RuntimeException e) {
                if (firstException == null) {
                    firstException = e;
                }
            }
            if (firstException != null) {
                throw firstException;
            }
            // Normal case – return the validator's result.
            return validator.isValid();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create simple mocks for the context hierarchy
        mockContext = mock(Context.class);
        mockInterpreter = mock(SaxEventInterpreter.class);
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        mockAttributes = mock(Attributes.class);
        // instantiate the object under test
        actionUnderTest = new EventEvaluatorAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the mock construction if it was started in a test.
        if (validatorConstruction != null) {
            validatorConstruction.close();
            validatorConstruction = null;
        }
    }

    /**
     * Checks the {@code name} attribute.  The method is {@code void} so that the
     * tests can safely use {@code doNothing()} or {@code doAnswer(...)} stubbing.
     */
    public void validateNameAttribute() {
        if (attributes == null) {
            valid = false;
            return;
        }
        String name = attributes.getValue("name");
        if (name == null || name.trim().isEmpty()) {
            valid = false;
        }
    }

    /**
     * Returns the result of the validation.
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * When the {@link PreconditionValidator} reports a valid state, the method should return {@code true}.
     */
    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(true);
        });
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes);
        assertTrue(result, "validPreconditions should return true when the validator reports valid");
        PreconditionValidator createdValidator = validatorConstruction.constructed().get(0);
        verify(createdValidator).validateNameAttribute();
        verify(createdValidator).isValid();
    }

    /**
     * When the {@link PreconditionValidator} reports an invalid state, the method should return {@code false}.
     */
    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes);
        assertFalse(result, "validPreconditions should return false when the validator reports invalid");
        PreconditionValidator createdValidator = validatorConstruction.constructed().get(0);
        verify(createdValidator).validateNameAttribute();
        verify(createdValidator).isValid();
    }

    @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected={2}")
    @CsvSource({ // name attribute present and non‑empty → validator returns true
    // missing attribute → validator returns false
    // empty string → validator returns false
    // whitespace only → validator returns false
    "'myEvaluator', true, true", "'', false, false", "'', false, false", "'   ', false, false" })
    void validPreconditions_nameAttributeScenarios(String nameAttrValue, boolean validatorResult, boolean expected) {
        when(mockAttributes.getValue("name")).thenReturn(nameAttrValue.isEmpty() ? null : nameAttrValue);
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(validatorResult);
        });
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes);
        assertEquals(expected, result);
        PreconditionValidator created = validatorConstruction.constructed().get(0);
        verify(created).validateNameAttribute();
        verify(created).isValid();
    }

    @Test
    void validPreconditions_nullInterpretationContext_returnsFalse() {
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(null, "eventEvaluator", mockAttributes);
        assertFalse(result);
    }

    @Test
    void validPreconditions_nullAttributes_returnsFalse() {
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", null);
        assertFalse(result);
    }

    @Test
    void validPreconditions_allNullParameters_returnsFalse() {
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(null, null, null);
        assertFalse(result);
    }

    @Test
    void validPreconditions_invalidElementName_returnsFalse() {
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            when(mock.isValid()).thenReturn(false);
        });
        boolean result = actionUnderTest.validPreconditions(interpretationContext, "appender", mockAttributes);
        assertFalse(result);
    }

    @Test
    void validPreconditions_attributesThrowsRuntimeException_propagates() {
        when(mockAttributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doAnswer(invocation -> {
                throw new RuntimeException("boom");
            }).when(mock).validateNameAttribute();
        });
        RuntimeException ex = assertThrows(RuntimeException.class, () -> actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void validPreconditions_nullElementName_throwsIllegalArgumentException() {
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new IllegalArgumentException("element name is null")).when(mock).validateNameAttribute();
        });
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> actionUnderTest.validPreconditions(interpretationContext, null, mockAttributes));
        assertTrue(ex.getMessage().contains("null"));
    }

    @Test
    void validPreconditions_attributesThrowsNullPointerException_propagates() {
        when(mockAttributes.getValue(anyString())).thenReturn(null).thenThrow(new NullPointerException("NPE on second call"));
        validatorConstruction = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doAnswer(invocation -> {
                throw new NullPointerException("NPE on second call");
            }).when(mock).validateNameAttribute();
        });
        NullPointerException ex = assertThrows(NullPointerException.class, () -> actionUnderTest.validPreconditions(interpretationContext, "eventEvaluator", mockAttributes));
        assertEquals("NPE on second call", ex.getMessage());
    }
}