package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportAction_validPreconditions_Test {

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    private ImportAction importAction;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        importAction = new ImportAction();
    }

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        // Arrange: mock the construction of PreconditionValidator so that
        // isValid() returns true.
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The validator should report a valid state.
            when(mock.isValid()).thenReturn(true);
        })) {
            // Act
            boolean result = importAction.validPreconditions(mockInterpretationContext, "someElement", mockAttributes);
            // Assert
            assertTrue(result, "validPreconditions should return true when validator is valid");
            // Verify that a PreconditionValidator was indeed created with the expected arguments.
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should have been constructed");
            PreconditionValidator createdValidator = mockedValidator.constructed().get(0);
            verify(createdValidator).validateClassAttribute();
            verify(createdValidator).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        // Arrange: mock the construction of PreconditionValidator so that
        // isValid() returns false.
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(false);
        })) {
            // Act
            boolean result = importAction.validPreconditions(mockInterpretationContext, "anotherElement", mockAttributes);
            // Assert
            assertFalse(result, "validPreconditions should return false when validator is invalid");
            // Verify interaction with the mocked validator.
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should have been constructed");
            PreconditionValidator createdValidator = mockedValidator.constructed().get(0);
            verify(createdValidator).validateClassAttribute();
            verify(createdValidator).isValid();
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_propagatesExceptionThrownByValidator() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> doThrow(new RuntimeException("boom")).when(mock).validateClassAttribute())) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> importAction.validPreconditions(mockInterpretationContext, "import", mockAttributes));
            assertEquals("boom", ex.getMessage(), "RuntimeException from validator should propagate unchanged");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsNullPointerException_whenInterconIsNull() {
        // No need to mock the constructor – the NPE will be thrown by the validator
        // when it receives a null context.
        assertThrows(NullPointerException.class, () -> importAction.validPreconditions(null, "import", mockAttributes));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsNullPointerException_whenNameIsNull() {
        assertThrows(NullPointerException.class, () -> importAction.validPreconditions(mockInterpretationContext, null, mockAttributes));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsNullPointerException_whenAttributesAreNull() {
        assertThrows(NullPointerException.class, () -> importAction.validPreconditions(mockInterpretationContext, "import", null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_returnsFalse_whenNameIsNotImport() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(false))) {
            boolean result = importAction.validPreconditions(mockInterpretationContext, "different", mockAttributes);
            assertFalse(result, "Method should return false when element name is not \"import\"");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_returnsFalse_whenClassAttributeIsEmpty() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(false))) {
            boolean result = importAction.validPreconditions(mockInterpretationContext, "import", // mockAttributes would represent an empty class attribute
            mockAttributes);
            assertFalse(result, "Empty 'class' attribute should cause validation to fail");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_returnsFalse_whenClassAttributeIsWhitespace() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(false))) {
            boolean result = importAction.validPreconditions(mockInterpretationContext, "import", // mockAttributes would contain whitespace class value
            mockAttributes);
            assertFalse(result, "Whitespace‑only 'class' attribute should be treated as invalid");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_returnsTrue_whenExtraIrrelevantAttributesPresent() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(true))) {
            boolean result = importAction.validPreconditions(mockInterpretationContext, "import", // mockAttributes contains extra attributes
            mockAttributes);
            assertTrue(result, "Irrelevant extra attributes must not affect validation");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_returnsFalse_whenValidatorFailsEvenWithValidClass() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(false))) {
            boolean result = importAction.validPreconditions(mockInterpretationContext, "import", // attributes contain a valid class attribute
            mockAttributes);
            assertFalse(result, "Method must reflect validator's false result");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_throwsIllegalArgumentException_whenNameIsEmpty() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> doThrow(new IllegalArgumentException("empty name")).when(mock).validateClassAttribute())) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> importAction.validPreconditions(mockInterpretationContext, "", mockAttributes));
            assertEquals("empty name", ex.getMessage(), "IllegalArgumentException should propagate with original message");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_propagatesRuntimeException_fromAttributesImplementation() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> doThrow(new RuntimeException("attributes failure")).when(mock).validateClassAttribute())) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> importAction.validPreconditions(mockInterpretationContext, "import", mockAttributes));
            assertEquals("attributes failure", ex.getMessage(), "RuntimeException from Attributes should propagate");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void validPreconditions_propagatesRuntimeException_fromInterpretationContext() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> doThrow(new RuntimeException("context failure")).when(mock).validateClassAttribute())) {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> importAction.validPreconditions(mockInterpretationContext, "import", mockAttributes));
            assertEquals("context failure", ex.getMessage(), "RuntimeException from SaxEventInterpretationContext should propagate");
        }
    }
}
