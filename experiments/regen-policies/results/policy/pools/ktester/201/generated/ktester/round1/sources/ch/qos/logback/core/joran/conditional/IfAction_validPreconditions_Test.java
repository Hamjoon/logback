package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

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

    /**
     * Name of the attribute that holds the condition expression.
     */
    public static final String CONDITION_ATTRIBUTE = "condition";

    //     @BeforeEach
//     void setupBeforeEach() {
//         // Create a fresh instance of the class under test for every test.
//         ifAction = new IfAction();
//         // Mock collaborators that are passed to the method.
//         ctx = mock(SaxEventInterpretationContext.class);
//         attrs = mock(Attributes.class);
//     }

    /**
     * Helper to create an {@link Attributes} mock that returns a given value for
     * the {@code condition} attribute.
     */
//     private static Attributes attrsWithCondition(String value) {
//         Attributes a = mock(Attributes.class);
//         when(a.getValue(CONDITION_ATTRIBUTE)).thenReturn(value);
//         return a;
//     }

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
//     private static Stream<Arguments> preconditionScenarios() {
//         return Stream.of(// condition attribute present and validator returns true
//         Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition("${someProperty} == true"), true, true), // condition attribute missing (null) -> validator returns false
//         Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition(null), false, false), // condition attribute empty string -> validator returns false
//         Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition(""), false, false), // condition attribute whitespace only -> validator returns false
//         Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition("   "), false, false), // condition attribute with invalid expression -> validator returns false
//         Arguments.of(mock(SaxEventInterpretationContext.class), ELEMENT_NAME, attrsWithCondition("${unknownProperty} ==="), false, false));
//     }

//     @Test
//     void validPreconditions_returnsTrue_whenValidatorIsValid() {
//         // Arrange – mock the construction of PreconditionValidator
//         try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(true))) {
//             // Act
//             boolean result = ifAction.validPreconditions(ctx, ELEMENT_NAME, attrs);
//             // Assert
//             assertTrue(result, "Method should return true when the validator reports valid");
//             assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
//             PreconditionValidator validatorMock = mocked.constructed().get(0);
//             verify(validatorMock, times(1)).validateGivenAttribute(CONDITION_ATTRIBUTE);
//             verify(validatorMock, times(1)).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_returnsFalse_whenValidatorIsInvalid() {
//         // Arrange – mock the construction of PreconditionValidator
//         try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(false))) {
//             // Act
//             boolean result = ifAction.validPreconditions(ctx, ELEMENT_NAME, attrs);
//             // Assert
//             assertFalse(result, "Method should return false when the validator reports invalid");
//             assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
//             PreconditionValidator validatorMock = mocked.constructed().get(0);
//             verify(validatorMock, times(1)).validateGivenAttribute(CONDITION_ATTRIBUTE);
//             verify(validatorMock, times(1)).isValid();
//         }
//     }

//     @ParameterizedTest(name = "{index}: validator returns {3} → expected {4}")
//     @MethodSource("preconditionScenarios")
//     void validPreconditions_behaviourBasedOnValidator(SaxEventInterpretationContext interp, String name, Attributes attributes, boolean validatorResult, boolean expectedResult) {
//         // Arrange – mock the construction of PreconditionValidator
//         try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> when(mock.isValid()).thenReturn(validatorResult))) {
//             // Act
//             boolean result = ifAction.validPreconditions(interp, name, attributes);
//             // Assert
//             assertEquals(expectedResult, result, "validPreconditions should return the validator's isValid() value");
//             assertEquals(1, mocked.constructed().size(), "A single PreconditionValidator instance should be constructed");
//             PreconditionValidator validatorMock = mocked.constructed().get(0);
//             verify(validatorMock, times(1)).validateGivenAttribute(CONDITION_ATTRIBUTE);
//             verify(validatorMock, times(1)).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_throwsNPE_whenInterpretationContextIsNull() {
//         // Arrange – a null context and a normal attributes mock.
//         SaxEventInterpretationContext nullCtx = null;
//         Attributes normalAttrs = mock(Attributes.class);
//         when(normalAttrs.getValue(CONDITION_ATTRIBUTE)).thenReturn("${prop} == true");
//         // Mock construction but force the constructor to throw NPE when the context argument is null.
//         try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             // The second argument of the constructor is the SaxEventInterpretationContext.
//             Object passedContext = context.arguments().get(1);
//             if (passedContext == null) {
//                 throw new NullPointerException("SaxEventInterpretationContext is null");
//             }
//             // Normal stubbing (won't be reached in this test).
//             when(mock.isValid()).thenReturn(true);
//         })) {
//             // Act & Assert – the method should propagate the NPE.
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> ifAction.validPreconditions(nullCtx, ELEMENT_NAME, normalAttrs), "validPreconditions should propagate NullPointerException when context is null");
//             assertEquals("SaxEventInterpretationContext is null", npe.getMessage());
//             // Ensure that the constructor was indeed attempted.
//             assertEquals(1, mocked.constructed().size(), "PreconditionValidator constructor should have been invoked even though it threw");
//         }
//     }
}