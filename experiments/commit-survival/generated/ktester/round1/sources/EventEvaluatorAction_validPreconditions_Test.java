package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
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
class EventEvaluatorAction_validPreconditions_Test {

    // Mocks that are reused across tests
    private Context mockContext;

    private SaxEventInterpreter mockInterpreter;

    private Attributes mockAttributes;

    private SaxEventInterpretationContext interpretationContext;

    private EventEvaluatorAction action;

    @BeforeEach
    void setupBeforeEach() {
        mockContext = mock(Context.class);
        mockInterpreter = mock(SaxEventInterpreter.class);
        mockAttributes = mock(Attributes.class);
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        action = new EventEvaluatorAction();
    }

    /**
     * Supplies the different combinations that should make {@code validPreconditions}
     * return {@code false}.  The fourth argument tells the mocked validator whether
     * {@code isValid()} should return {@code true} or {@code false}.
     */
    private static Stream<Arguments> provideInvalidPreconditionCases() {
        // A generic mock Attributes instance – its behaviour is irrelevant because the
        // validator is mocked.
        Attributes anyAttributes = mock(Attributes.class);
        return Stream.of(// missing "name" attribute
        Arguments.of("missing name attribute", "myEvaluator", anyAttributes, false), // empty "name" attribute
        Arguments.of("empty name attribute", "myEvaluator", anyAttributes, false), // null Attributes argument
        Arguments.of("null Attributes argument", "myEvaluator", null, false), // null name parameter
        Arguments.of("null name parameter", null, anyAttributes, false));
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // Arrange – mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // Verify the constructor arguments
            assertSame(action, ctx.arguments().get(0));
            assertSame(interpretationContext, ctx.arguments().get(1));
            assertEquals("myName", ctx.arguments().get(2));
            assertSame(mockAttributes, ctx.arguments().get(3));
            // Stub the behaviour of the validator
            // validateNameAttribute() returns the validator itself (fluent API)
            when(mock.validateNameAttribute()).thenReturn(mock);
            when(mock.isValid()).thenReturn(true);
        })) {
            // Act
            boolean result = action.validPreconditions(interpretationContext, "myName", mockAttributes);
            // Assert
            assertTrue(result, "validPreconditions should return true when the validator reports valid");
            // Verify that the validator's methods were invoked exactly once
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance, times(1)).validateNameAttribute();
            verify(validatorInstance, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // Arrange – mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.validateNameAttribute()).thenReturn(mock);
            when(mock.isValid()).thenReturn(false);
        })) {
            // Act
            boolean result = action.validPreconditions(interpretationContext, "otherName", mockAttributes);
            // Assert
            assertFalse(result, "validPreconditions should return false when the validator reports invalid");
            // Verify interactions
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance, times(1)).validateNameAttribute();
            verify(validatorInstance, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideInvalidPreconditionCases")
    void validPreconditions_returnsFalseForInvalidScenarios(String description, String name, Attributes attrs, boolean validatorValidity) {
        // Arrange – mock construction of the validator to return the desired validity
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.validateNameAttribute()).thenReturn(mock);
            when(mock.isValid()).thenReturn(validatorValidity);
        })) {
            // Act
            boolean result = action.validPreconditions(interpretationContext, name, attrs);
            // Assert
            assertFalse(result, () -> "validPreconditions should return false for case: " + description);
            // Verify interactions
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateNameAttribute();
            verify(validator, times(1)).isValid();
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void validPreconditions_throwsNPEWhenInterpretationContextIsNull() {
        assertThrows(NullPointerException.class, () -> action.validPreconditions(null, "myEvaluator", mockAttributes), "When the SaxEventInterpretationContext argument is null a NullPointerException is expected");
    }
}
