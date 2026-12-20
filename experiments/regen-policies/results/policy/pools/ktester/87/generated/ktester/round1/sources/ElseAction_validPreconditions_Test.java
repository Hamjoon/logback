package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ElseAction_validPreconditions_Test {

    @Mock
    SaxEventInterpretationContext mockInterpContext;

    @Mock
    Attributes mockAttributes;

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        // Arrange – mock construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The constructor arguments are not needed for the behaviour we verify
            when(mock.isValid()).thenReturn(true);
            // validateZeroAttributes is a void method; default behaviour (do nothing) is fine
        })) {
            ElseAction action = new ElseAction();
            // Act
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            // Assert
            assertTrue(result, "validPreconditions should return true when the validator reports valid");
            // Verify that exactly one PreconditionValidator was created
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            // Verify that the validator was asked to validate zero attributes
            verify(validatorMock, times(1)).validateZeroAttributes();
            // Verify that isValid() was queried
            verify(validatorMock, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        // Arrange – mock construction of PreconditionValidator with isValid() = false
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(false);
        })) {
            ElseAction action = new ElseAction();
            // Act
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            // Assert
            assertFalse(result, "validPreconditions should return false when the validator reports invalid");
            // Verify construction and interaction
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
        // Arrange – attributes report zero length
        when(mockAttributes.getLength()).thenReturn(0);
        // Mock construction of PreconditionValidator to return true for isValid()
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> when(mock.isValid()).thenReturn(true))) {
            ElseAction action = new ElseAction();
            // Act
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            // Assert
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
        // Arrange – attributes report a single entry
        when(mockAttributes.getLength()).thenReturn(1);
        when(mockAttributes.getQName(0)).thenReturn("foo");
        // Mock construction of PreconditionValidator to return false for isValid()
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> when(mock.isValid()).thenReturn(false))) {
            ElseAction action = new ElseAction();
            // Act
            boolean result = action.validPreconditions(mockInterpContext, "else", mockAttributes);
            // Assert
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
        // No mocking of PreconditionValidator – we want the real constructor to be invoked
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
        // Arrange – make getLength() throw a RuntimeException
        when(mockAttributes.getLength()).thenThrow(new RuntimeException("attributes failure"));
        // Mock construction of PreconditionValidator so that its validateZeroAttributes()
        // throws the same RuntimeException when invoked.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The validator will delegate to the real method which accesses attributes,
            // but we explicitly make it throw to simulate the failure.
            doThrow(new RuntimeException("attributes failure")).when(mock).validateZeroAttributes();
        })) {
            ElseAction action = new ElseAction();
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.validPreconditions(mockInterpContext, "else", mockAttributes), "Exception from Attributes should propagate out of validPreconditions");
            assertEquals("attributes failure", thrown.getMessage(), "Propagated exception message should match the original failure");
        }
    }
}
