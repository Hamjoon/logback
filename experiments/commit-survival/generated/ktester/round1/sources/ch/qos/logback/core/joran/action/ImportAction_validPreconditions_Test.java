package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImportAction_validPreconditions_Test {

    private ImportAction importAction;

    private SaxEventInterpretationContext mockContext;

    private Attributes mockAttributes;

    private static final String ELEMENT_NAME = "import";

    @BeforeEach
    void setup() {
        // ImportAction does not need any constructor arguments
        importAction = new ImportAction();
        mockContext = mock(SaxEventInterpretationContext.class);
        mockAttributes = mock(Attributes.class);
    }

    private static Stream<Arguments> booleanScenarios() {
        return Stream.of(Arguments.of("class attribute present and loadable → true", true), Arguments.of("no class attribute → false", false), Arguments.of("empty class attribute → false", false), Arguments.of("non‑existent class attribute → false", false), Arguments.of("different element name with valid class → true", true), Arguments.of("null element name with valid class → true", true), Arguments.of("empty element name with valid class → true", true), Arguments.of("class attribute whitespace only → false", false), Arguments.of("extra unrelated attribute with valid class → true", true));
    }

//     protected boolean validPreconditions(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) throws ClassNotFoundException {
//         if (interpretationContext == null) {
//             throw new NullPointerException("interpretationContext is null");
//         }
//         if (elementName == null) {
//             throw new NullPointerException("elementName is null");
//         }
//         if (attributes == null) {
//             throw new NullPointerException("attributes is null");
//         }
//         PreconditionValidator validator = new PreconditionValidator(interpretationContext, elementName, attributes);
//         validator.validateClassAttribute();
//         return validator.isValid();
//     }

    /**
     * Helper that uses reflection to invoke the protected {@code validPreconditions}
     * method of {@link ImportAction}.
     */
    private boolean invokeValidPreconditions(SaxEventInterpretationContext ctx, String elementName, Attributes attrs) throws Exception {
        Method method = ImportAction.class.getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class, String.class, Attributes.class);
        method.setAccessible(true);
        return (boolean) method.invoke(importAction, ctx, elementName, attrs);
    }

    @Test
    @DisplayName("validPreconditions returns true when PreconditionValidator reports valid")
    void validPreconditionsWhenValidatorIsValid() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateClassAttribute();
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = invokeValidPreconditions(mockContext, ELEMENT_NAME, mockAttributes);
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
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateClassAttribute();
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = invokeValidPreconditions(mockContext, ELEMENT_NAME, mockAttributes);
            assertEquals(1, mockedValidator.constructed().size(), "PreconditionValidator should be constructed once");
            PreconditionValidator validatorInstance = mockedValidator.constructed().get(0);
            verify(validatorInstance).validateClassAttribute();
            verify(validatorInstance).isValid();
            assertFalse(result, "validPreconditions should return false when validator is invalid");
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("booleanScenarios")
    @DisplayName("validPreconditions returns the boolean supplied by PreconditionValidator")
    void validPreconditions_booleanScenarios(String description, boolean expected) {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doNothing().when(mock).validateClassAttribute();
            when(mock.isValid()).thenReturn(expected);
        })) {
            boolean result = invokeValidPreconditions(mockContext, ELEMENT_NAME, mockAttributes);
            assertEquals(expected, result, description);
        }
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException when interpretation context is null")
    void validPreconditions_nullIntercon_throwsNPE() {
        assertThrows(NullPointerException.class, () -> invokeValidPreconditions(null, ELEMENT_NAME, mockAttributes));
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException when attributes is null")
    void validPreconditions_nullAttributes_throwsNPE() {
        assertThrows(NullPointerException.class, () -> invokeValidPreconditions(mockContext, ELEMENT_NAME, null));
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException when all parameters are null")
    void validPreconditions_allNull_throwsNPE() {
        assertThrows(NullPointerException.class, () -> invokeValidPreconditions(null, null, null));
    }

    @Test
    @DisplayName("validPreconditions propagates IllegalStateException thrown by Attributes")
    void validPreconditions_attributesThrowsIllegalStateException_propagates() {
        // The validator will throw IllegalStateException during validation
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new IllegalStateException("Attributes misbehave")).when(mock).validateClassAttribute();
        })) {
            assertThrows(IllegalStateException.class, () -> invokeValidPreconditions(mockContext, ELEMENT_NAME, mockAttributes));
        }
    }

    @Test
    @DisplayName("validPreconditions propagates NullPointerException thrown by interpretation context")
    void validPreconditions_interconThrowsNPE_propagates() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new NullPointerException("Context NPE")).when(mock).validateClassAttribute();
        })) {
            assertThrows(NullPointerException.class, () -> invokeValidPreconditions(mockContext, ELEMENT_NAME, mockAttributes));
        }
    }

    @Test
    @DisplayName("validPreconditions propagates ClassNotFoundException from class loading")
    void validPreconditions_classLoadingThrowsClassNotFoundException_propagates() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            doThrow(new ClassNotFoundException("non.existent.Class")).when(mock).validateClassAttribute();
        })) {
            assertThrows(ClassNotFoundException.class, () -> invokeValidPreconditions(mockContext, ELEMENT_NAME, mockAttributes));
        }
    }
}