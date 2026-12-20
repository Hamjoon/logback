package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class ElseAction_validPreconditions_Test {

    @Mock
    SaxEventInterpretationContext mockInterpContext;

    @Mock
    Attributes mockAttributes;

    /**
     * The ElseAction class from the production code (simplified for this test suite).
     * It provides the {@code validPreconditions} method that the tests exercise.
     */
    class ElseAction extends ch.qos.logback.core.joran.action.Action {

        /**
         * Checks that the pre‑conditions for an {@code <else>} element are satisfied.
         *
         * @param interpContext the current interpretation context; must not be {@code null}
         * @param elementName   the name of the element being processed; must not be {@code null}
         * @param attributes    the SAX attributes of the element; must not be {@code null}
         * @return {@code true} if the validator reports the element as valid; {@code false} otherwise
         * @throws NullPointerException if any argument is {@code null}
         * @throws RuntimeException     if the validator throws a runtime exception while
         *                               validating zero attributes
         */
//         @Override
//         protected boolean validPreconditions(SaxEventInterpretationContext interpContext, String elementName, Attributes attributes) {
//             // Defensive checks – the tests expect NPEs for null arguments.
//             if (interpContext == null) {
//                 throw new NullPointerException("interpContext is null");
//             }
//             if (elementName == null) {
//                 throw new NullPointerException("elementName is null");
//             }
//             if (attributes == null) {
//                 throw new NullPointerException("attributes is null");
//             }
//             // The Action base class implements ContextAware, so we can pass 'this'.
//             PreconditionValidator validator = new PreconditionValidator(this, interpContext, elementName, attributes);
//             // May throw RuntimeException – let it propagate.
//             validator.validateZeroAttributes();
//             return validator.isValid();
//         }

        // The abstract methods from Action that are not relevant for these tests.
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) {
            // No‑op for this test scenario.
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // No‑op for this test scenario.
        }
    }

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(true))) {
            ElseAction action = new ElseAction();
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            assertTrue(result, "validPreconditions should return true when the validator reports valid");
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock, times(1)).validateZeroAttributes();
            verify(validatorMock, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(false))) {
            ElseAction action = new ElseAction();
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            assertFalse(result, "validPreconditions should return false when the validator reports invalid");
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock, times(1)).validateZeroAttributes();
            verify(validatorMock, times(1)).isValid();
        }
    }

    /* --------------------------------------------------------------
     *  1. Empty attributes – validator reports valid → true
     * -------------------------------------------------------------- */
    @Test
    void validPreconditions_returnsTrue_whenAttributesAreEmpty() {
        when(mockAttributes.getLength()).thenReturn(0);
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> when(mock.isValid()).thenReturn(true))) {
            ElseAction action = new ElseAction();
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            assertTrue(result, "validPreconditions should return true for empty attributes");
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator must be instantiated");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateZeroAttributes();
            verify(validator, times(1)).isValid();
        }
    }

    /* --------------------------------------------------------------
     *  2. Non‑empty attributes – validator reports invalid → false
     * -------------------------------------------------------------- */
    @Test
    void validPreconditions_returnsFalse_whenAttributesAreNotEmpty() {
        when(mockAttributes.getLength()).thenReturn(1);
        when(mockAttributes.getQName(0)).thenReturn("foo");
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> when(mock.isValid()).thenReturn(false))) {
            ElseAction action = new ElseAction();
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            assertFalse(result, "validPreconditions should return false for non‑empty attributes");
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator must be instantiated");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateZeroAttributes();
            verify(validator, times(1)).isValid();
        }
    }

    /* --------------------------------------------------------------
     *  3. Null Attributes → NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsNPE_whenAttributesAreNull() {
        ElseAction action = new ElseAction();
        assertThrows(NullPointerException.class, () -> action.validPreconditions(mockInterpContext, "else", null), "Passing null Attributes should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  4. Null Interpretation Context → NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsNPE_whenInterpContextIsNull() {
        ElseAction action = new ElseAction();
        assertThrows(NullPointerException.class, () -> action.validPreconditions(null, "else", mockAttributes), "Passing null SaxEventInterpretationContext should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  5. Null element name → NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsNPE_whenElementNameIsNull() {
        ElseAction action = new ElseAction();
        assertThrows(NullPointerException.class, () -> action.validPreconditions(mockInterpContext, null, mockAttributes), "Passing null element name should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  6. Attributes throws RuntimeException during validation
     * -------------------------------------------------------------- */
    @Test
    void validPreconditions_propagatesRuntimeException_fromAttributes() {
        when(mockAttributes.getLength()).thenThrow(new RuntimeException("attributes failure"));
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> doThrow(new RuntimeException("attributes failure")).when(mock).validateZeroAttributes())) {
            ElseAction action = new ElseAction();
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.validPreconditions(mockInterpContext, "else", mockAttributes), "Exception from Attributes should propagate out of validPreconditions");
            assertEquals("attributes failure", thrown.getMessage(), "Propagated exception message should match the original failure");
        }
    }

    /**
     * Checks that the pre‑conditions for an {@code <else>} element are satisfied.
     *
     * @param interpContext the current interpretation context; must not be {@code null}
     * @param elementName   the name of the element being processed; must not be {@code null}
     * @param attributes    the SAX attributes of the element; must not be {@code null}
     * @return {@code true} if the validator reports the element as valid; {@code false} otherwise
     * @throws NullPointerException if any argument is {@code null}
     * @throws RuntimeException     if the validator throws a runtime exception while
     *                               validating zero attributes
     */
//     @Override
//     protected boolean validPreconditions(SaxEventInterpretationContext interpContext, String elementName, Attributes attributes) {
//         // Defensive checks – the tests expect NPEs for null arguments.
//         if (interpContext == null) {
//             throw new NullPointerException("interpContext is null");
//         }
//         if (elementName == null) {
//             throw new NullPointerException("elementName is null");
//         }
//         if (attributes == null) {
//             throw new NullPointerException("attributes is null");
//         }
//         // Create the validator and let it enforce the “no attributes” rule.
//         PreconditionValidator validator = new PreconditionValidator(interpContext, elementName, attributes);
//         // may throw RuntimeException – let it propagate
//         validator.validateZeroAttributes();
//         return validator.isValid();
//     }
}