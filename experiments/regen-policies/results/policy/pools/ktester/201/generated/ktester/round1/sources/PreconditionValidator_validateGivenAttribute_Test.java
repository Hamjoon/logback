package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateGivenAttribute_Test {

    // Mocks for the constructor dependencies
    @Mock
    ContextAware originMock;

    @Mock
    Context contextMock;

    @Mock
    SaxEventInterpretationContext seicMock;

    @Mock
    Attributes attributesMock;

    // The object under test (a spy so we can stub/verify protected methods)
    PreconditionValidator validatorSpy;

    @BeforeEach
    void setupBeforeEach() {
        // originMock must return a Context for ContextAwareBase initialisation
        when(originMock.getContext()).thenReturn(contextMock);
        // Build a real validator and wrap it with a spy so that we can stub/verify
        // the protected helper methods (isInvalidAttribute, addMissingAttributeError, …)
        PreconditionValidator realValidator = new PreconditionValidator(originMock, seicMock, "testTag", attributesMock);
        validatorSpy = spy(realValidator);
        // By default the attribute is considered valid unless a test overrides it
        doReturn(false).when(validatorSpy).isInvalidAttribute(anyString());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks to avoid cross‑test interference
        reset(originMock, contextMock, seicMock, attributesMock, validatorSpy);
    }

    @Test
    void validateGivenAttribute_WhenAttributeIsInvalid_ShouldRecordErrorAndMarkInvalid() {
        // Arrange – make the attribute appear invalid
        String invalidAttr = "invalidAttr";
        doReturn(true).when(validatorSpy).isInvalidAttribute(invalidAttr);
        // Act
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(invalidAttr);
        // Assert – method returns the same instance
        assertSame(validatorSpy, returned, "validateGivenAttribute should return 'this'");
        // The validator should now be marked as invalid
        assertFalse(validatorSpy.isValid(), "Validator should be marked as invalid");
        // addMissingAttributeError must have been invoked exactly once with the attribute name
        verify(validatorSpy, times(1)).addMissingAttributeError(invalidAttr);
    }

    @Test
    void validateGivenAttribute_WhenAttributeIsValid_ShouldDoNothingAndRemainValid() {
        // Arrange – attribute is considered valid (default stub returns false)
        String validAttr = "validAttr";
        // Act
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(validAttr);
        // Assert – method returns the same instance
        assertSame(validatorSpy, returned, "validateGivenAttribute should return 'this'");
        // The validator should still be valid
        assertTrue(validatorSpy.isValid(), "Validator should remain valid");
        // No error should have been recorded
        verify(validatorSpy, never()).addMissingAttributeError(anyString());
    }

    @Test
    void validateGivenAttribute_NullAttribute_ShouldBeTreatedAsInvalid() {
        // Arrange – null attribute is considered invalid
        String nullAttr = null;
        doReturn(true).when(validatorSpy).isInvalidAttribute(nullAttr);
        // Act
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(nullAttr);
        // Assert – same instance is returned
        assertSame(validatorSpy, returned);
        // Validator must be marked invalid
        assertFalse(validatorSpy.isValid(), "Validator should be invalid after null attribute");
        // addMissingAttributeError must be called with null
        verify(validatorSpy, times(1)).addMissingAttributeError(nullAttr);
    }

    @Test
    void validateGivenAttribute_EmptyStringAttribute_ShouldBeTreatedAsInvalid() {
        // Arrange – empty string is considered invalid
        String emptyAttr = "";
        doReturn(true).when(validatorSpy).isInvalidAttribute(emptyAttr);
        // Act
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(emptyAttr);
        // Assert – same instance is returned
        assertSame(validatorSpy, returned);
        // Validator must be marked invalid
        assertFalse(validatorSpy.isValid(), "Validator should be invalid after empty attribute");
        // addMissingAttributeError must be called with the empty string
        verify(validatorSpy, times(1)).addMissingAttributeError(emptyAttr);
    }

    @Test
    void validateGivenAttribute_ValidatorAlreadyInvalid_ShouldLeaveStateUnchanged() {
        // Arrange – manually set the validator's valid flag to false
        // The field has package visibility, so we can modify it directly.
        validatorSpy.valid = false;
        // The attribute is valid (default stub returns false)
        String anyAttr = "anyAttr";
        // Act
        PreconditionValidator returned = validatorSpy.validateGivenAttribute(anyAttr);
        // Assert – same instance is returned
        assertSame(validatorSpy, returned);
        // The valid flag must stay false
        assertFalse(validatorSpy.isValid(), "Validator should stay invalid");
        // No error should be recorded because the attribute is valid
        verify(validatorSpy, never()).addMissingAttributeError(anyString());
    }

    @Test
    void validateGivenAttribute_isInvalidAttributeThrowsException_ShouldPropagate() {
        // Arrange – make isInvalidAttribute throw a RuntimeException
        String anyValue = "anyValue";
        RuntimeException expected = new RuntimeException("boom from isInvalidAttribute");
        doThrow(expected).when(validatorSpy).isInvalidAttribute(anyValue);
        // Act & Assert – the exception must bubble up
        RuntimeException actual = assertThrows(RuntimeException.class, () -> validatorSpy.validateGivenAttribute(anyValue), "Exception from isInvalidAttribute should propagate");
        assertSame(expected, actual);
    }

    @Test
    void validateGivenAttribute_addMissingAttributeErrorThrowsException_ShouldPropagate() {
        // Arrange – attribute is considered invalid
        String invalidAttr = "invalidAttr";
        doReturn(true).when(validatorSpy).isInvalidAttribute(invalidAttr);
        // Stub addMissingAttributeError to throw
        RuntimeException expected = new RuntimeException("boom from addMissingAttributeError");
        doThrow(expected).when(validatorSpy).addMissingAttributeError(invalidAttr);
        // Act & Assert – the exception must bubble up and the validator's valid flag
        // will not be reset because the exception occurs before the method returns.
        RuntimeException actual = assertThrows(RuntimeException.class, () -> validatorSpy.validateGivenAttribute(invalidAttr), "Exception from addMissingAttributeError should propagate");
        assertSame(expected, actual);
    }
}