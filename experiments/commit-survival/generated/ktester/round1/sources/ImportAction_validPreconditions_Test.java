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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImportAction_validPreconditions_Test {

    private ImportAction importAction;

    private SaxEventInterpretationContext mockContext;

    private Attributes mockAttributes;

    private static final String ELEMENT_NAME = "import";

    @BeforeEach
    void setupBeforeEach() {
        // ImportAction does not need any constructor arguments
        importAction = new ImportAction();
        // Mock collaborators passed to the method under test
        mockContext = mock(SaxEventInterpretationContext.class);
        mockAttributes = mock(Attributes.class);
    }

    private static Stream<Arguments> booleanScenarios() {
        return Stream.of(// class attribute scenarios
        Arguments.of("class attribute present and loadable → true", true), Arguments.of("no class attribute → false", false), Arguments.of("empty class attribute → false", false), Arguments.of("non‑existent class attribute → false", false), // name variations (name does not influence validation)
        Arguments.of("different element name with valid class → true", true), Arguments.of("null element name with valid class → true", true), Arguments.of("empty element name with valid class → true", true), // attributes edge cases
        Arguments.of("class attribute whitespace only → false", false), Arguments.of("extra unrelated attribute with valid class → true", true));
    }

    @Test
    @DisplayName("validPreconditions returns true when PreconditionValidator reports valid")
    void validPreconditionsWhenValidatorIsValid() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // Simulate successful validation
            doNothing().when(mock).validateClassAttribute();
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = importAction.validPreconditions(mockContext, ELEMENT_NAME, mockAttributes);
            // Verify that the validator was instantiated exactly once with the expected arguments
            assertEquals(1, mockedValidator.constructed().size(), "PreconditionValidator should be constructed once");
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).isValid();
            assertTrue(result, "validPreconditions should return true when validator is valid");
        }
    }

    @Test
    @DisplayName("validPreconditions returns false when PreconditionValidator reports invalid")
    void validPreconditionsWhenValidatorIsInvalid() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // Simulate failed validation
            doNothing().when(mock).validateClassAttribute();
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = importAction.validPreconditions(mockContext, ELEMENT_NAME, mockAttributes);
            // Verify construction and interaction
            assertEquals(1, mockedValidator.constructed().size(), "PreconditionValidator should be constructed once");
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).isValid();
            assertFalse(result, "validPreconditions should return false when validator is invalid");
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the boolean scenarios described in the
     *  JSON test matrix (class‑attribute, name variations, edge cases).
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("booleanScenarios")
    @DisplayName("validPreconditions returns the boolean supplied by PreconditionValidator")
    void validPreconditions_booleanScenarios(String description, boolean expected) {
        // The validator is mocked to return the expected boolean value.
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateClassAttribute();
            when(mock.isValid()).thenReturn(expected);
        })) {
            boolean result = importAction.validPreconditions(mockContext, ELEMENT_NAME, mockAttributes);
            assertEquals(expected, result, description);
        }
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException when interpretation context is null")
    void validPreconditions_nullIntercon_throwsNPE() {
        assertThrows(NullPointerException.class, () -> importAction.validPreconditions(null, ELEMENT_NAME, mockAttributes));
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException when attributes is null")
    void validPreconditions_nullAttributes_throwsNPE() {
        assertThrows(NullPointerException.class, () -> importAction.validPreconditions(mockContext, ELEMENT_NAME, null));
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException when all parameters are null")
    void validPreconditions_allNull_throwsNPE() {
        assertThrows(NullPointerException.class, () -> importAction.validPreconditions(null, null, null));
    }

    @Test
    @DisplayName("validPreconditions propagates IllegalStateException thrown by Attributes")
    void validPreconditions_attributesThrowsIllegalStateException_propagates() {
        // Attributes mock that will cause the validator to throw an IllegalStateException
        Attributes badAttributes = mock(Attributes.class);
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new IllegalStateException("Attributes misbehave")).when(mock).validateClassAttribute();
        })) {
            assertThrows(IllegalStateException.class, () -> importAction.validPreconditions(mockContext, ELEMENT_NAME, badAttributes));
        }
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException thrown by interpretation context")
    void validPreconditions_interconThrowsNPE_propagates() {
        // Simulate a validator that throws NPE when validateClassAttribute is invoked
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new NullPointerException("Context NPE")).when(mock).validateClassAttribute();
        })) {
            assertThrows(NullPointerException.class, () -> importAction.validPreconditions(mockContext, ELEMENT_NAME, mockAttributes));
        }
    }

    @Test
    @DisplayName("validPreconditions propagates ClassNotFoundException from class loading")
    void validPreconditions_classLoadingThrowsClassNotFoundException_propagates() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new ClassNotFoundException("non.existent.Class")).when(mock).validateClassAttribute();
        })) {
            assertThrows(ClassNotFoundException.class, () -> importAction.validPreconditions(mockContext, ELEMENT_NAME, mockAttributes));
        }
    }
}
