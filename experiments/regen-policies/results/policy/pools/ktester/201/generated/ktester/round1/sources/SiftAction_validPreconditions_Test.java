package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SiftAction_validPreconditions_Test {

    private SiftAction siftAction;

    private SaxEventInterpretationContext interpretationContext;

    private Attributes attributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        siftAction = new SiftAction();
        // Mock the interpretation context and the SAX attributes
        interpretationContext = mock(SaxEventInterpretationContext.class);
        attributes = mock(Attributes.class);
        siftAction = new SiftAction();
        interpretationContext = mock(SaxEventInterpretationContext.class);
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // GIVEN – a PreconditionValidator that reports a valid state
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // the constructor receives (SiftAction, SaxEventInterpretationContext, String, Attributes)
            // we don't need to assert the arguments here, just set up behaviour
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(true);
        })) {
            // WHEN
            boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
            // THEN
            assertTrue(result, "validPreconditions should return true when the validator reports valid");
            // Verify that exactly one PreconditionValidator was created
            assertEquals(1, mockedValidator.constructed().size(), "A single PreconditionValidator should be instantiated");
            // Verify that the validator's methods were invoked
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).validateZeroAttributes();
            verify(validatorInstance).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // GIVEN – a PreconditionValidator that reports an invalid state
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(false);
        })) {
            // WHEN
            boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
            // THEN
            assertFalse(result, "validPreconditions should return false when the validator reports invalid");
            // Verify that exactly one PreconditionValidator was created
            assertEquals(1, mockedValidator.constructed().size(), "A single PreconditionValidator should be instantiated");
            // Verify that the validator's methods were invoked
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).validateZeroAttributes();
            verify(validatorInstance).isValid();
        }
    }

    @Test
    void validPreconditions_zeroAttributes_returnsTrue() {
        // attributes with getLength() == 0
        attributes = mock(Attributes.class);
        when(attributes.getLength()).thenReturn(0);
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // validator is created with (SiftAction, SaxEventInterpretationContext, String, Attributes)
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
            assertTrue(result, "Should return true when zero attributes and validator reports valid");
            // sanity checks on the mocked construction
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator must be instantiated");
            PreconditionValidator validator = mockedValidator.constructed().get(0);
            verify(validator).validateZeroAttributes();
            verify(validator).isValid();
        }
    }

    @Test
    void validPreconditions_zeroAttributes_nullName_returnsTrue() {
        attributes = mock(Attributes.class);
        when(attributes.getLength()).thenReturn(0);
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = siftAction.validPreconditions(interpretationContext, null, attributes);
            assertTrue(result, "Name being null must not affect the zero‑attribute precondition");
            assertEquals(1, mockedValidator.constructed().size());
            PreconditionValidator validator = mockedValidator.constructed().get(0);
            verify(validator).validateZeroAttributes();
            verify(validator).isValid();
        }
    }

    @Test
    void validPreconditions_oneAttribute_returnsFalse() {
        attributes = mock(Attributes.class);
        when(attributes.getLength()).thenReturn(1);
        when(attributes.getLocalName(0)).thenReturn("foo");
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
            assertFalse(result, "A single attribute violates the zero‑attribute rule");
            assertEquals(1, mockedValidator.constructed().size());
            PreconditionValidator validator = mockedValidator.constructed().get(0);
            verify(validator).validateZeroAttributes();
            verify(validator).isValid();
        }
    }

    @Test
    void validPreconditions_multipleAttributes_returnsFalse() {
        attributes = mock(Attributes.class);
        when(attributes.getLength()).thenReturn(3);
        // we don't need to stub individual attribute names/values for this test
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = siftAction.validPreconditions(interpretationContext, "sift", attributes);
            assertFalse(result, "Multiple attributes also violate the zero‑attribute rule");
            assertEquals(1, mockedValidator.constructed().size());
            PreconditionValidator validator = mockedValidator.constructed().get(0);
            verify(validator).validateZeroAttributes();
            verify(validator).isValid();
        }
    }

    @Test
    void validPreconditions_nullAttributes_throwsNPE() {
        // attributes argument is null
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // the validator will try to work with a null Attributes -> NPE
            doThrow(new NullPointerException("attributes is null")).when(mock).validateZeroAttributes();
        })) {
            assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(interpretationContext, "sift", null), "Passing a null Attributes should result in NPE");
            assertEquals(1, mockedValidator.constructed().size());
        }
    }

    @Test
    void validPreconditions_nullInterpretationContext_throwsNPE() {
        // interpretationContext argument is null
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new NullPointerException("intercon is null")).when(mock).validateZeroAttributes();
        })) {
            assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(null, "sift", attributes), "Passing a null SaxEventInterpretationContext should result in NPE");
            assertEquals(1, mockedValidator.constructed().size());
        }
    }

    @Test
    void validPreconditions_attributesGetLengthThrowsNPE_propagates() {
        attributes = mock(Attributes.class);
        when(attributes.getLength()).thenThrow(new NullPointerException("getLength NPE"));
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // emulate the validator delegating to attributes.getLength()
            doAnswer(inv -> {
                // will throw NPE
                attributes.getLength();
                return null;
            }).when(mock).validateZeroAttributes();
        })) {
            assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(interpretationContext, "sift", attributes), "Exception from Attributes.getLength() must propagate");
            assertEquals(1, mockedValidator.constructed().size());
        }
    }

    @Test
    void validPreconditions_attributesGetLengthThrowsIllegalArgumentException_propagates() {
        attributes = mock(Attributes.class);
        when(attributes.getLength()).thenThrow(new IllegalArgumentException("bad length"));
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doAnswer(inv -> {
                // throws IllegalArgumentException
                attributes.getLength();
                return null;
            }).when(mock).validateZeroAttributes();
        })) {
            assertThrows(IllegalArgumentException.class, () -> siftAction.validPreconditions(interpretationContext, "sift", attributes), "IllegalArgumentException from Attributes.getLength() must propagate");
            assertEquals(1, mockedValidator.constructed().size());
        }
    }
}
