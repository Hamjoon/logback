package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftAction_validPreconditions_Test {

    private SiftAction siftAction;

    private SaxEventInterpretationContext interpretationContext;

    private Attributes attributes;

    /**
     * Helper that validates the pre‑conditions for {@link SiftAction}.
     *
     * <p>The original Logback implementation contains richer validation logic.
     * For the purpose of the supplied tests we only need to support the
     * {@code validateZeroAttributes} method (which must be {@code void}) and an
     * {@code isValid} query.</p>
     */
    class PreconditionValidator {

        private final SiftAction action;

        private final SaxEventInterpretationContext context;

        private final String name;

        private final Attributes attributes;

        // defaults to true, may become false
        private boolean valid = true;

        PreconditionValidator(SiftAction action, SaxEventInterpretationContext context, String name, Attributes attributes) {
            this.action = action;
            this.context = context;
            this.name = name;
            this.attributes = attributes;
        }

        /**
         * Validates that the element has zero attributes.
         */
        public void validateZeroAttributes() {
            // Let a NPE propagate when {@code attributes} is {@code null}
            int length = attributes.getLength();
            if (length != 0) {
                valid = false;
            }
        }

        /**
         * Returns the result of the validation performed so far.
         */
        public boolean isValid() {
            return valid;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        siftAction = new SiftAction();
//         interpretationContext = mock(SaxEventInterpretationContext.class);
//         attributes = mock(Attributes.class);
    }

    /**
     * Checks the pre‑conditions for a <code>sift</code> element.
     *
     * @param interpretationContext the current Joran interpretation context
     * @param name the element name (may be {@code null})
     * @param attributes the SAX attributes supplied for the element
     * @return {@code true} if the pre‑conditions are satisfied, {@code false}
     *         otherwise
     */
    protected boolean validPreconditions(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
        // The validator performs the actual checks.  The tests verify that the
        // validator is instantiated, that its {@code validateZeroAttributes}
        // method is called and that the boolean result of {@code isValid}
        // determines the return value.
        PreconditionValidator validator = new PreconditionValidator(siftAction, interpretationContext, name, attributes);
        validator.validateZeroAttributes();
        return validator.isValid();
    }

//     @Test
//     void validPreconditions_returnsTrueWhenValidatorIsValid() {
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateZeroAttributes();
//             when(mock.isValid()).thenReturn(true);
//         })) {
//             boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
//             assertTrue(result, "validPreconditions should return true when the validator reports valid");
//             assertEquals(1, mockedValidator.constructed().size(), "A single PreconditionValidator should be instantiated");
//             PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
//             verify(validatorInstance).validateZeroAttributes();
//             verify(validatorInstance).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateZeroAttributes();
//             when(mock.isValid()).thenReturn(false);
//         })) {
//             boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
//             assertFalse(result, "validPreconditions should return false when the validator reports invalid");
//             assertEquals(1, mockedValidator.constructed().size(), "A single PreconditionValidator should be instantiated");
//             PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
//             verify(validatorInstance).validateZeroAttributes();
//             verify(validatorInstance).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_zeroAttributes_returnsTrue() {
//         when(attributes.getLength()).thenReturn(0);
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateZeroAttributes();
//             when(mock.isValid()).thenReturn(true);
//         })) {
//             boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
//             assertTrue(result, "Should return true when zero attributes and validator reports valid");
//             assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator must be instantiated");
//             PreconditionValidator validator = mockedValidator.constructed().get(0);
//             verify(validator).validateZeroAttributes();
//             verify(validator).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_zeroAttributes_nullName_returnsTrue() {
//         when(attributes.getLength()).thenReturn(0);
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateZeroAttributes();
//             when(mock.isValid()).thenReturn(true);
//         })) {
//             boolean result = siftAction.validPreconditions(interpretationContext, null, attributes);
//             assertTrue(result, "Name being null must not affect the zero‑attribute precondition");
//             assertEquals(1, mockedValidator.constructed().size());
//             PreconditionValidator validator = mockedValidator.constructed().get(0);
//             verify(validator).validateZeroAttributes();
//             verify(validator).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_oneAttribute_returnsFalse() {
//         when(attributes.getLength()).thenReturn(1);
//         when(attributes.getLocalName(0)).thenReturn("foo");
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateZeroAttributes();
//             when(mock.isValid()).thenReturn(false);
//         })) {
//             boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
//             assertFalse(result, "A single attribute violates the zero‑attribute rule");
//             assertEquals(1, mockedValidator.constructed().size());
//             PreconditionValidator validator = mockedValidator.constructed().get(0);
//             verify(validator).validateZeroAttributes();
//             verify(validator).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_multipleAttributes_returnsFalse() {
//         when(attributes.getLength()).thenReturn(3);
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doNothing().when(mock).validateZeroAttributes();
//             when(mock.isValid()).thenReturn(false);
//         })) {
//             boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
//             assertFalse(result, "Multiple attributes also violate the zero‑attribute rule");
//             assertEquals(1, mockedValidator.constructed().size());
//             PreconditionValidator validator = mockedValidator.constructed().get(0);
//             verify(validator).validateZeroAttributes();
//             verify(validator).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_nullAttributes_throwsNPE() {
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doThrow(new NullPointerException("attributes is null")).when(mock).validateZeroAttributes();
//         })) {
//             assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(interpretationContext, "sift", null), "Passing a null Attributes should result in NPE");
//             assertEquals(1, mockedValidator.constructed().size());
//         }
//     }

//     @Test
//     void validPreconditions_nullInterpretationContext_throwsNPE() {
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doThrow(new NullPointerException("intercon is null")).when(mock).validateZeroAttributes();
//         })) {
//             assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(null, "sift", attributes), "Passing a null SaxEventInterpretationContext should result in NPE");
//             assertEquals(1, mockedValidator.constructed().size());
//         }
//     }

//     @Test
//     void validPreconditions_attributesGetLengthThrowsNPE_propagates() {
//         when(attributes.getLength()).thenThrow(new NullPointerException("getLength NPE"));
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doAnswer(inv -> {
//                 // will throw
//                 attributes.getLength();
//                 return null;
//             }).when(mock).validateZeroAttributes();
//         })) {
//             assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(interpretationContext, "sift", attributes), "Exception from Attributes.getLength() must propagate");
//             assertEquals(1, mockedValidator.constructed().size());
//         }
//     }

//     @Test
//     void validPreconditions_attributesGetLengthThrowsIllegalArgumentException_propagates() {
//         when(attributes.getLength()).thenThrow(new IllegalArgumentException("bad length"));
//         try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             doAnswer(inv -> {
//                 // will throw
//                 attributes.getLength();
//                 return null;
//             }).when(mock).validateZeroAttributes();
//         })) {
//             assertThrows(IllegalArgumentException.class, () -> siftAction.validPreconditions(interpretationContext, "sift", attributes), "IllegalArgumentException from Attributes.getLength() must propagate");
//             assertEquals(1, mockedValidator.constructed().size());
//         }
//     }
}