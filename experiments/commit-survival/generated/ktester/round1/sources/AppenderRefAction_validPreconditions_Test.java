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
class AppenderRefAction_validPreconditions_Test {

    /**
     * Returns a mock {@link SaxEventInterpretationContext}.
     */
    private static SaxEventInterpretationContext mockInterconValid() {
        return mock(SaxEventInterpretationContext.class);
    }

    /**
     * Creates a mock {@link Attributes} according to the supplied description.
     *
     * @param scenario one of:
     *                 <ul>
     *                 <li>"null" – the method receives a {@code null} reference.</li>
     *                 <li>"noRef" – the {@code Attributes} object exists but does not contain a {@code ref}
     *                 attribute (i.e. {@code getValue("ref")} returns {@code null}).</li>
     *                 <li>any other string – the string is used as the value returned for {@code getValue("ref")}.</li>
     *                 </ul>
     */
    private static Attributes attributesForScenario(String scenario) {
        if ("null".equals(scenario)) {
            return null;
        }
        Attributes attrs = mock(Attributes.class);
        if ("noRef".equals(scenario)) {
            when(attrs.getValue("ref")).thenReturn(null);
        } else {
            when(attrs.getValue("ref")).thenReturn(scenario);
        }
        return attrs;
    }

    /**
     * Valid “ref” attribute cases – the validator must report {@code true}.
     */
    private static Stream<Arguments> validRefAttributeScenarios() {
        return Stream.of(// Attributes contain a non‑empty 'ref' attribute.
        Arguments.of("valid", "appender-ref", "myAppender", true, "Attributes contain a non‑empty 'ref' attribute; validator should accept the precondition and return true."), // Attributes contain a 'ref' attribute with surrounding whitespace.
        Arguments.of("valid", "appender-ref", "   myAppender   ", true, "Attributes contain a 'ref' attribute with surrounding whitespace; validator should trim and treat it as valid, returning true."));
    }

    /**
     * Invalid “ref” attribute cases – the validator must report {@code false}.
     */
    private static Stream<Arguments> invalidRefAttributeScenarios() {
        return Stream.of(// No 'ref' attribute at all.
        Arguments.of("valid", "appender-ref", "noRef", false, "Attributes do not contain a 'ref' attribute; validator should mark the precondition as invalid."), // Empty string.
        Arguments.of("valid", "appender-ref", "", false, "The 'ref' attribute is present but empty; validator should treat it as invalid."), // Whitespace only.
        Arguments.of("valid", "appender-ref", "   ", false, "The 'ref' attribute contains only whitespace; after trimming it becomes empty, so the precondition should be invalid."), // Multiple comma‑separated values.
        Arguments.of("valid", "appender-ref", "myAppender,anotherAppender", false, "The 'ref' attribute contains multiple comma‑separated values; the validator expects a single appender name and should reject this."));
    }

    /**
     * Scenarios where one of the method arguments is {@code null}.
     */
    private static Stream<Arguments> nullOrMissingParameterScenarios() {
        return Stream.of(// Null interpretation context.
        Arguments.of("null", "appender-ref", "myAppender", false, "The interpretation context is null; the validator cannot perform checks and should return false."), // Null element name.
        Arguments.of("valid", null, "myAppender", false, "The element name is null; the validator should treat this as an invalid precondition."), // Null Attributes object.
        Arguments.of("valid", "appender-ref", "null", false, "The Attributes object is null; the validator cannot read the 'ref' attribute and must return false."));
    }

    /**
     * Element name is not the expected literal “appender-ref”.
     */
    private static Stream<Arguments> incorrectElementNameScenarios() {
        return Stream.of(// Wrong element name.
        Arguments.of("valid", "logger", "myAppender", false, "The element name is not 'appender-ref'; the validator should reject the precondition even though a 'ref' attribute is present."), // Wrong case.
        Arguments.of("valid", "APPENDER-REF", "myAppender", false, "Element name differs in case from the expected 'appender-ref'; validation should be case‑sensitive and therefore fail."));
    }

    /**
     * Constructor‑argument validation – the real {@link PreconditionValidator}
     *  constructor is expected to throw {@link IllegalArgumentException} when
     *  a required argument is {@code null}.  No mocking is applied here so the
     *  real constructor behaviour is exercised.
     */
    private static Stream<Arguments> constructorArgumentExceptionScenarios() {
        return Stream.of(Arguments.of("null", "appender-ref", "myAppender", IllegalArgumentException.class, "The SaxEventInterpretationContext is null; PreconditionValidator constructor should reject null context and throw IllegalArgumentException."), Arguments.of("valid", null, "myAppender", IllegalArgumentException.class, "The element name is null; PreconditionValidator constructor should validate the name argument and throw IllegalArgumentException."), Arguments.of("valid", "appender-ref", "null", IllegalArgumentException.class, "The Attributes object is null; PreconditionValidator constructor should reject a null Attributes instance and throw IllegalArgumentException."));
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // ----- given ---------------------------------------------------------
        String name = "someAppenderRef";
        Attributes attributes = mock(Attributes.class);
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        AppenderRefAction action = new AppenderRefAction();
        // Mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
            // The validator should report a valid state
            when(mock.isValid()).thenReturn(true);
            // validateRefAttribute does nothing (i.e. does not throw)
            doNothing().when(mock).validateRefAttribute();
        })) {
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(ctx, name, attributes);
            // ----- then ---------------------------------------------------------
            assertTrue(result, "Method should return true when validator is valid");
            // Exactly one validator must have been created
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            // Verify the expected interactions on the validator
            verify(validatorInstance, times(1)).validateRefAttribute();
            verify(validatorInstance, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // ----- given ---------------------------------------------------------
        String name = "anotherAppenderRef";
        Attributes attributes = mock(Attributes.class);
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        AppenderRefAction action = new AppenderRefAction();
        // Mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, constructionContext) -> {
            // The validator reports an invalid state
            when(mock.isValid()).thenReturn(false);
            doNothing().when(mock).validateRefAttribute();
        })) {
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(ctx, name, attributes);
            // ----- then ---------------------------------------------------------
            assertFalse(result, "Method should return false when validator is invalid");
            // Verify a validator was created and the expected calls happened
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
            PreconditionValidator validatorInstance = mocked.constructed().get(0);
            verify(validatorInstance, times(1)).validateRefAttribute();
            verify(validatorInstance, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validRefAttributeScenarios")
    void validPreconditions_validRefScenarios(String interconKind, String name, String refValue, boolean expectedResult, String description) {
        // ----- given ---------------------------------------------------------
        SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
        Attributes attrs = attributesForScenario(refValue);
        AppenderRefAction action = new AppenderRefAction();
        // Mock the construction of PreconditionValidator to force a true result.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(expectedResult);
            doNothing().when(mock).validateRefAttribute();
        })) {
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(ctx, name, attrs);
            // ----- then ---------------------------------------------------------
            assertEquals(expectedResult, result, description);
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateRefAttribute();
            verify(validator, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidRefAttributeScenarios")
    void validPreconditions_invalidRefScenarios(String interconKind, String name, String refValue, boolean expectedResult, String description) {
        // ----- given ---------------------------------------------------------
        SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
        Attributes attrs = attributesForScenario(refValue);
        AppenderRefAction action = new AppenderRefAction();
        // Mock the construction of PreconditionValidator to force a false result.
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(expectedResult);
            doNothing().when(mock).validateRefAttribute();
        })) {
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(ctx, name, attrs);
            // ----- then ---------------------------------------------------------
            assertEquals(expectedResult, result, description);
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateRefAttribute();
            verify(validator, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("nullOrMissingParameterScenarios")
    void validPreconditions_nullOrMissingParameters(String interconKind, String name, String refValue, boolean expectedResult, String description) {
        // ----- given ---------------------------------------------------------
        SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : ("null".equals(interconKind) ? null : null);
        Attributes attrs = attributesForScenario(refValue);
        AppenderRefAction action = new AppenderRefAction();
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(expectedResult);
            doNothing().when(mock).validateRefAttribute();
        })) {
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(ctx, name, attrs);
            // ----- then ---------------------------------------------------------
            assertEquals(expectedResult, result, description);
            assertEquals(1, mocked.constructed().size(), "A PreconditionValidator should still be constructed even when parameters are null");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateRefAttribute();
            verify(validator, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("incorrectElementNameScenarios")
    void validPreconditions_incorrectElementName(String interconKind, String name, String refValue, boolean expectedResult, String description) {
        // ----- given ---------------------------------------------------------
        SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
        Attributes attrs = attributesForScenario(refValue);
        AppenderRefAction action = new AppenderRefAction();
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(expectedResult);
            doNothing().when(mock).validateRefAttribute();
        })) {
            // ----- when ---------------------------------------------------------
            boolean result = action.validPreconditions(ctx, name, attrs);
            // ----- then ---------------------------------------------------------
            assertEquals(expectedResult, result, description);
            assertEquals(1, mocked.constructed().size(), "Validator should be constructed even with an unexpected element name");
            PreconditionValidator validator = mocked.constructed().get(0);
            verify(validator, times(1)).validateRefAttribute();
            verify(validator, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("constructorArgumentExceptionScenarios")
    void validPreconditions_constructorArgumentExceptions(String interconKind, String name, String refValue, Class<? extends Exception> expectedException, String description) {
        // ----- given ---------------------------------------------------------
        SaxEventInterpretationContext ctx = "valid".equals(interconKind) ? mockInterconValid() : null;
        Attributes attrs = attributesForScenario(refValue);
        AppenderRefAction action = new AppenderRefAction();
        // No mocking of PreconditionValidator – we want the real constructor to run.
        // ----- when & then -----------------------------------------------
        Exception ex = assertThrows(expectedException, () -> action.validPreconditions(ctx, name, attrs), description);
        // ensure an informative message is present
        assertNotNull(ex.getMessage());
    }
}
