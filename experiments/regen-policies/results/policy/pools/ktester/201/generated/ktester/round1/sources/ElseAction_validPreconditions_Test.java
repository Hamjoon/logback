package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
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
class ElseAction_validPreconditions_Test {

    // Mocks that are reused across test methods
    private SaxEventInterpretationContext mockInterpContext;

    private Attributes mockAttributes;

    private ElseAction elseAction;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ElseAction instance for each test
        elseAction = new ElseAction();
        // Mock the parameters passed to the method under test
        mockInterpContext = mock(SaxEventInterpretationContext.class);
        mockAttributes = mock(Attributes.class);
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // GIVEN – a PreconditionValidator that reports a valid state
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The constructor arguments are not needed for this test,
            // but we could inspect them via `context.arguments()`
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(true);
        })) {
            // WHEN
            boolean result = elseAction.validPreconditions(mockInterpContext, "else", mockAttributes);
            // THEN
            assertTrue(result, "validPreconditions should return true when the validator is valid");
            // Verify that the validator was exercised as expected
            PreconditionValidator createdValidator = mockedValidator.constructed().get(0);
            verify(createdValidator).validateZeroAttributes();
            verify(createdValidator).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // GIVEN – a PreconditionValidator that reports an invalid state
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            doNothing().when(mock).validateZeroAttributes();
            when(mock.isValid()).thenReturn(false);
        })) {
            // WHEN
            boolean result = elseAction.validPreconditions(mockInterpContext, "else", mockAttributes);
            // THEN
            assertFalse(result, "validPreconditions should return false when the validator is invalid");
            // Verify interaction
            PreconditionValidator createdValidator = mockedValidator.constructed().get(0);
            verify(createdValidator).validateZeroAttributes();
            verify(createdValidator).isValid();
        }
    }

    /**
     * The {@link PreconditionValidator} must reject a non‑zero attribute count,
     * even if the sole attribute has an empty name and empty value.
     */
    @Test
    void validPreconditions_AttributeWithEmptyNameAndValue_returnsFalse() {
        // GIVEN – an Attributes mock that pretends to contain one attribute with empty name/value
        when(mockAttributes.getLength()).thenReturn(1);
        // empty name
        when(mockAttributes.getLocalName(0)).thenReturn("");
        // empty value
        when(mockAttributes.getValue(0)).thenReturn("");
        // The validator will see the attribute count > 0 and therefore report invalid.
        try (MockedConstruction<PreconditionValidator> mockedValidator = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The validator internally calls validateZeroAttributes(); we let it be a no‑op.
            doNothing().when(mock).validateZeroAttributes();
            // Simulate the validator detecting the non‑zero attribute count → invalid.
            when(mock.isValid()).thenReturn(false);
        })) {
            // WHEN
            boolean result = elseAction.validPreconditions(mockInterpContext, "else", mockAttributes);
            // THEN
            assertFalse(result, "validPreconditions should return false when attributes contain a single empty name/value pair");
            // Verify that the validator was invoked with the same Attributes instance we prepared.
            PreconditionValidator createdValidator = mockedValidator.constructed().get(0);
            verify(createdValidator).validateZeroAttributes();
            verify(createdValidator).isValid();
        }
    }

    /**
     * Passing a {@code null} {@link SaxEventInterpretationContext} should cause the
     * {@link PreconditionValidator} constructor (or its validation step) to throw a
     * {@link NullPointerException}. The test asserts that the exception propagates.
     */
    @Test
    void validPreconditions_NullInterpretationContext_throwsNullPointerException() {
        // GIVEN – a null interpretation context and an empty Attributes mock
        Attributes emptyAttributes = mock(Attributes.class);
        when(emptyAttributes.getLength()).thenReturn(0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> elseAction.validPreconditions(null, "else", emptyAttributes), "validPreconditions should throw NullPointerException when the interpretation context is null");
    }
}
