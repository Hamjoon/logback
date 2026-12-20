package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderRefAction_validPreconditions_Test {

    /**
     * The action under test.
     */
    private AppenderRefAction action;

    /**
     * Mocked context passed to the method.
     */
    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    /**
     * Mocked SAX attributes passed to the method.
     */
    @Mock
    private Attributes mockAttributes;

    /**
     * Holds the construction‑mock for {@link PreconditionValidator}.
     */
    private MockedConstruction<PreconditionValidator> validatorConstruction;

    @BeforeEach
    void setupBeforeEach() {
        // fresh action for each test
        action = new AppenderRefAction();
        // default construction mock – can be overridden in a test via
        // {@link #createValidatorMock(boolean, Runnable)}
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // default behaviour: valid and a harmless validateRefAttribute()
            when(mock.isValid()).thenReturn(true);
            // In the real Logback code validateRefAttribute returns the validator
            // itself (for fluent usage).  Stubbing it to return the mock is enough.
            when(mock.validateRefAttribute()).thenReturn(mock);
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // release the construction mock
        if (validatorConstruction != null) {
            validatorConstruction.close();
        }
    }

    /* --------------------------------------------------------------
     *  Helper for creating a fresh construction mock with custom stubbing
     * -------------------------------------------------------------- */
    private void createValidatorMock(boolean isValid, Runnable onValidate) {
        // close any previous construction mock
        if (validatorConstruction != null) {
            validatorConstruction.close();
        }
        validatorConstruction = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(isValid);
            if (onValidate != null) {
                // Execute the supplied runnable and then return the mock itself.
                doAnswer(invocation -> {
                    onValidate.run();
                    // The real method returns the validator, so we return the mock.
                    return mock;
                }).when(mock).validateRefAttribute();
            } else {
                // Normal stub – just return the mock.
                when(mock.validateRefAttribute()).thenReturn(mock);
            }
        });
    }

    @Test
    void whenPreconditionValidatorIsValid_thenValidPreconditionsReturnsTrue() {
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, "someName", mockAttributes);
        // Assert
        assertTrue(result, "validPreconditions should return true when the validator reports valid");
        // Verify interactions on the constructed validator
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator, times(1)).validateRefAttribute();
        verify(validator, times(1)).isValid();
    }

    @Test
    void whenPreconditionValidatorIsInvalid_thenValidPreconditionsReturnsFalse() {
        // Arrange – make the validator report invalid
        createValidatorMock(false, null);
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, "anotherName", mockAttributes);
        // Assert
        assertFalse(result, "validPreconditions should return false when the validator reports invalid");
        // Verify interactions
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator, times(1)).validateRefAttribute();
        verify(validator, times(1)).isValid();
    }

    @Test
    @DisplayName("Valid ref attribute – referenced appender exists")
    void whenRefAttributeExistsAndIsValid_thenReturnsTrue() {
        // Arrange
        createValidatorMock(true, null);
        when(mockAttributes.getValue("ref")).thenReturn("FILE");
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, "appender-ref", mockAttributes);
        // Assert
        assertTrue(result, "Method should return true when the referenced appender exists");
        // Verify
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator).isValid();
    }

    @Test
    @DisplayName("Missing ref attribute – attribute not supplied")
    void whenRefAttributeMissing_thenReturnsFalse() {
        // Arrange
        createValidatorMock(false, null);
        when(mockAttributes.getValue("ref")).thenReturn(null);
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, "appender-ref", mockAttributes);
        // Assert
        assertFalse(result, "Method should return false when the \"ref\" attribute is absent");
        // Verify
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator).isValid();
    }

    @Test
    @DisplayName("Empty ref attribute – attribute present but empty string")
    void whenRefAttributeEmpty_thenReturnsFalse() {
        // Arrange
        createValidatorMock(false, null);
        when(mockAttributes.getValue("ref")).thenReturn("");
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, "appender-ref", mockAttributes);
        // Assert
        assertFalse(result, "Method should return false when the \"ref\" attribute is empty");
        // Verify
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator).isValid();
    }

    @Test
    @DisplayName("Invalid ref attribute – referenced appender does not exist")
    void whenRefAttributePointsToUnknownAppender_thenReturnsFalse() {
        // Arrange
        createValidatorMock(false, null);
        when(mockAttributes.getValue("ref")).thenReturn("UNKNOWN");
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, "appender-ref", mockAttributes);
        // Assert
        assertFalse(result, "Method should return false when the referenced appender cannot be resolved");
        // Verify
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator).isValid();
    }

    @Test
    @DisplayName("Null Attributes object – defensive programming")
    void whenAttributesIsNull_thenReturnsFalse() {
        // Arrange
        createValidatorMock(false, null);
        Attributes nullAttributes = null;
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, "appender-ref", nullAttributes);
        // Assert
        assertFalse(result, "Method should return false when Attributes argument is null");
        // Verify
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator).isValid();
    }

    @Test
    @DisplayName("Null SaxEventInterpretationContext – defensive programming")
    void whenInterpretationContextIsNull_thenReturnsFalse() {
        // Arrange
        createValidatorMock(false, null);
        SaxEventInterpretationContext nullContext = null;
        when(mockAttributes.getValue("ref")).thenReturn("FILE");
        // Act
        boolean result = action.validPreconditions(nullContext, "appender-ref", mockAttributes);
        // Assert
        assertFalse(result, "Method should return false when the interpretation context is null");
        // Verify
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator).isValid();
    }

    @Test
    @DisplayName("Null name parameter – defensive programming")
    void whenNameIsNull_thenReturnsFalse() {
        // Arrange
        createValidatorMock(false, null);
        when(mockAttributes.getValue("ref")).thenReturn("FILE");
        // Act
        boolean result = action.validPreconditions(mockInterpretationContext, null, mockAttributes);
        // Assert
        assertFalse(result, "Method should return false when the element name is null");
        // Verify
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator).isValid();
    }

    @Test
    @DisplayName("Attributes.getValue throws RuntimeException – exception propagation")
    void whenAttributesThrowsException_thenExceptionPropagates() {
        // Arrange
        RuntimeException boom = new RuntimeException("boom");
        createValidatorMock(true, () -> {
            throw boom;
        });
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.validPreconditions(mockInterpretationContext, "appender-ref", mockAttributes), "Exception from Attributes.getValue should propagate");
        assertSame(boom, thrown, "The same RuntimeException instance should be propagated");
        // Verify that validateRefAttribute was called but isValid was never reached
        PreconditionValidator validator = validatorConstruction.constructed().get(0);
        verify(validator).validateRefAttribute();
        verify(validator, never()).isValid();
    }
}
