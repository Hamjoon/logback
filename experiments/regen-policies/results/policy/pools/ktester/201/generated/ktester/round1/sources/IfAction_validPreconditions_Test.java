package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class IfAction_validPreconditions_Test {

    // class under test
    private IfAction ifAction;

    // dummy context
    private SaxEventInterpretationContext ctx;

    // dummy attributes
    private Attributes attrs;

    private String elementName = "if";

    private static final String ELEMENT_NAME = "if";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test for every test.
        ifAction = new IfAction();
        // Mock collaborators that are passed to the method.
        ctx = mock(SaxEventInterpretationContext.class);
        attrs = mock(Attributes.class);
    }

    /**
     * Provides test data extracted from the JSON description.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the {@link SaxEventInterpretationContext} (mock or null)</li>
     *   <li>the element name (always "if" in our cases)</li>
     *   <li>the {@link Attributes} mock configured for the scenario</li>
     *   <li>the boolean value that the mocked {@link PreconditionValidator}
     *       should return from {@code isValid()}</li>
     *   <li>the expected result of {@code validPreconditions}</li>
     * </ul>
     */
    private static Stream<Arguments> preconditionScenarios() {
        // Helper to create an Attributes mock that returns a given value for "condition".
        java.util.function.Function<String, Attributes> attrsWithCondition = value -> {
            Attributes a = mock(Attributes.class);
            when(a.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(value);
            return a;
        };
        return Stream.of(// Condition attribute present and valid -> validator returns true
        Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition.apply("${someProperty} == true"), true, true), // Condition attribute missing -> validator returns false
        Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition.apply(null), false, false), // Condition attribute empty string -> validator returns false
        Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition.apply(""), false, false), // Condition attribute whitespace only -> validator returns false
        Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition.apply("   "), false, false), // Condition attribute with invalid expression -> validator returns false
        Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition.apply("${unknownProperty} ==="), false, false));
    }

    @Test
    void validPreconditions_returnsTrue_whenValidatorIsValid() {
        // Arrange – mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // Stub the behaviour we care about:
            when(mock.isValid()).thenReturn(true);
            // No need to stub validateGivenAttribute – we just let the mock
            // return its default value.
        })) {
            // Act
            boolean result = ifAction.validPreconditions(ctx, elementName, attrs);
            // Assert
            assertTrue(result, "Method should return true when the validator reports valid");
            // Verify that exactly one PreconditionValidator was created.
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
            // Verify that the validator was asked to validate the correct attribute.
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock, times(1)).validateGivenAttribute(IfAction.CONDITION_ATTRIBUTE);
            verify(validatorMock, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
        // Arrange – mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(false);
        })) {
            // Act
            boolean result = ifAction.validPreconditions(ctx, elementName, attrs);
            // Assert
            assertFalse(result, "Method should return false when the validator reports invalid");
            // Verify construction and interaction as in the positive test.
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock, times(1)).validateGivenAttribute(IfAction.CONDITION_ATTRIBUTE);
            verify(validatorMock, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("preconditionScenarios")
    void validPreconditions_behaviourBasedOnValidator(SaxEventInterpretationContext interp, String name, Attributes attributes, boolean validatorResult, boolean expectedResult) {
        // Arrange – mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(validatorResult);
        })) {
            // Act
            boolean result = ifAction.validPreconditions(interp, name, attributes);
            // Assert the boolean outcome matches what the mocked validator reported.
            assertEquals(expectedResult, result, "validPreconditions should return the validator's isValid() value");
            // Verify that exactly one PreconditionValidator was instantiated.
            assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
            // Verify interaction with the mock validator.
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock, times(1)).validateGivenAttribute(IfAction.CONDITION_ATTRIBUTE);
            verify(validatorMock, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_throwsNPE_whenInterpretationContextIsNull() {
        // Arrange – a null context and a normal attributes mock.
        SaxEventInterpretationContext nullCtx = null;
        Attributes normalAttrs = mock(Attributes.class);
        when(normalAttrs.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn("${prop} == true");
        // Mock construction but force the constructor to throw NPE when the second argument is null.
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The second argument of the constructor is the SaxEventInterpretationContext.
            Object passedContext = context.arguments().get(1);
            if (passedContext == null) {
                throw new NullPointerException("SaxEventInterpretationContext is null");
            }
            // Normal stubbing (won't be reached in this test).
            when(mock.isValid()).thenReturn(true);
        })) {
            // Act & Assert – the method should propagate the NPE.
            assertThrows(NullPointerException.class, () -> ifAction.validPreconditions(nullCtx, ELEMENT_NAME, normalAttrs), "validPreconditions should propagate NullPointerException when context is null");
            // Ensure that the constructor was indeed attempted.
            assertEquals(1, mocked.constructed().size(), "PreconditionValidator constructor should have been invoked even though it threw");
        }
    }
}
