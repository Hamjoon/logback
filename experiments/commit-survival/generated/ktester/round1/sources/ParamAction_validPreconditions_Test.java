package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ParamAction_validPreconditions_Test {

    private ParamAction paramActionSpy;

    private SaxEventInterpretationContext mockContext;

    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy on it to verify protected addWarn calls
        ParamAction real = new ParamAction();
        paramActionSpy = spy(real);
        // Mock the external collaborators
        mockContext = mock(SaxEventInterpretationContext.class);
        mockAttributes = mock(Attributes.class);
    }

    @Test
    void validPreconditions_returnsTrueAndAddsWarnings_whenPreconditionValidatorIsValid() {
        // Arrange
        String elementName = "param";
        // Mock construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // stub the validation methods – they are void, just verify later
            doNothing().when(mock).validateNameAttribute();
            doNothing().when(mock).validateValueAttribute();
            // make isValid() return true
            when(mock.isValid()).thenReturn(true);
        })) {
            // Act
            boolean result = paramActionSpy.validPreconditions(mockContext, elementName, mockAttributes);
            // Assert result comes from the validator
            assertTrue(result, "validPreconditions should return true when validator reports valid");
            // Verify that a PreconditionValidator instance was created with the correct arguments
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
            PreconditionValidator constructedValidator = mocked.constructed().get(0);
            verify(constructedValidator).validateNameAttribute();
            verify(constructedValidator).validateValueAttribute();
            verify(constructedValidator).isValid();
            // Verify that the two deprecation warnings were added
            verify(paramActionSpy).addWarn("<param> element is deprecated in favor of a more direct syntax." + paramActionSpy.atLine(mockContext));
            verify(paramActionSpy).addWarn("For details see " + CoreConstants.CODES_URL + "#param");
        }
    }

    @Test
    void validPreconditions_returnsFalseAndAddsWarnings_whenPreconditionValidatorIsInvalid() {
        // Arrange
        String elementName = "param";
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateNameAttribute();
            doNothing().when(mock).validateValueAttribute();
            when(mock.isValid()).thenReturn(false);
        })) {
            // Act
            boolean result = paramActionSpy.validPreconditions(mockContext, elementName, mockAttributes);
            // Assert
            assertFalse(result, "validPreconditions should return false when validator reports invalid");
            // Verify validator interactions
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
            PreconditionValidator constructedValidator = mocked.constructed().get(0);
            verify(constructedValidator).validateNameAttribute();
            verify(constructedValidator).validateValueAttribute();
            verify(constructedValidator).isValid();
            // Verify warnings are still added even when validation fails
            verify(paramActionSpy).addWarn("<param> element is deprecated in favor of a more direct syntax." + paramActionSpy.atLine(mockContext));
            verify(paramActionSpy).addWarn("For details see " + CoreConstants.CODES_URL + "#param");
        }
    }

    @Test
    void validPreconditions_throwsNPE_whenInterconIsNull() {
        // Arrange
        String elementName = "param";
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // No need to stub behaviour – the NPE occurs before validator usage
        })) {
            // Act & Assert
            NullPointerException npe = assertThrows(NullPointerException.class, () -> paramActionSpy.validPreconditions(null, elementName, mockAttributes), "Method should throw NPE when SaxEventInterpretationContext is null");
            // The deprecation warnings are added *after* the call to atLine(),
            // therefore they should never be recorded in this failure scenario.
            verify(paramActionSpy, never()).addWarn(anyString());
            // Ensure the validator was still constructed (the constructor itself does not NPE)
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should still be constructed before the NPE");
        }
    }

    @Test
    void validPreconditions_throwsNPE_whenNameIsNull() {
        // Arrange
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // No stubbing required
        })) {
            // Act & Assert
            NullPointerException npe = assertThrows(NullPointerException.class, () -> paramActionSpy.validPreconditions(mockContext, null, mockAttributes), "Method should throw NPE when element name is null");
            verify(paramActionSpy, never()).addWarn(anyString());
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should still be constructed before the NPE");
        }
    }

    @Test
    void validPreconditions_throwsNPE_whenAttributesIsNull() {
        // Arrange
        String elementName = "param";
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // No stubbing required
        })) {
            // Act & Assert
            NullPointerException npe = assertThrows(NullPointerException.class, () -> paramActionSpy.validPreconditions(mockContext, elementName, null), "Method should throw NPE when Attributes argument is null");
            verify(paramActionSpy, never()).addWarn(anyString());
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator should still be constructed before the NPE");
        }
    }
}
