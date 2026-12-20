package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class StatusListenerAction_validPreconditions_Test {

    // -----------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext interpretationContext;

    @Mock
    Attributes attributes;

    /**
     * The action under test – we use a spy so we can stub/verify protected methods.
     */
    StatusListenerAction action;

    // -----------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext // reusable mock when a non‑null context is needed
    mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test.
        action = spy(new StatusListenerAction());
        // Stub the protected helper used inside validPreconditions to avoid NPEs.
        doReturn(1).when(action).getLineNumber(any(SaxEventInterpretationContext.class));
        // Stub addError so that the real implementation (which accesses the context) does not throw NPE.
        doNothing().when(action).addError(anyString());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the Mockito interactions after each test.
        clearInvocations(action, interpretationContext, attributes);
    }

    /**
     * Provides a matrix of inputs for {@link #validPreconditions} where the method is
     * expected to return a boolean (no exception).
     *
     * @return stream of arguments:
     *         description, interpretationContext (may be {@code null}),
     *         element name (may be {@code null}),
     *         value returned for the {@code class} attribute,
     *         expected boolean result,
     *         whether an error should be recorded (true → {@code addError} called)
     */
    private static Stream<Arguments> provideBooleanCases() {
        return Stream.of(Arguments.of("Missing class attribute (null) → false", mock(SaxEventInterpretationContext.class), "statusListener", null, false, true), Arguments.of("Empty class attribute (\"\") → false", mock(SaxEventInterpretationContext.class), "statusListener", "", false, true), Arguments.of("Valid non‑empty class name → true", mock(SaxEventInterpretationContext.class), "statusListener", "ch.qos.logback.core.status.OnConsoleStatusListener", true, false), Arguments.of("Whitespace class name → true (OptionHelper treats it as non‑empty)", mock(SaxEventInterpretationContext.class), "statusListener", "   ", true, false), Arguments.of("Newline character only → true", mock(SaxEventInterpretationContext.class), "statusListener", "\n", true, false), Arguments.of("Extremely long class name (10 000 'a's) → true", mock(SaxEventInterpretationContext.class), "statusListener", "a".repeat(10_000), true, false), Arguments.of("Class name with surrounding spaces → true", mock(SaxEventInterpretationContext.class), "statusListener", " com.example.MyListener ", true, false), Arguments.of("Literal string \"null\" → true", mock(SaxEventInterpretationContext.class), "statusListener", "null", true, false), Arguments.of("Null element name but valid class → true", mock(SaxEventInterpretationContext.class), null, "com.example.MyListener", true, false), Arguments.of("Null interpretationContext but valid class → true (no error path)", null, "statusListener", "com.example.MyListener", true, false));
    }

    // -----------------------------------------------------------------
    @Test
    void whenClassAttributeIsMissing_validPreconditionsReturnsFalse_andAddsError() {
        // GIVEN – the attribute map does not contain a value for the "class" attribute
        when(attributes.getValue("class")).thenReturn(null);
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "statusListener", attributes);
        // THEN
        assertFalse(result, "validPreconditions should return false when class attribute is missing");
        // Verify that a meaningful error message was added.
        verify(action, times(1)).addError(contains("Missing class name"));
    }

    @Test
    void whenClassAttributeIsPresent_validPreconditionsReturnsTrue_andNoErrorAdded() {
        // GIVEN – a non‑empty class attribute value
        when(attributes.getValue("class")).thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "statusListener", attributes);
        // THEN
        assertTrue(result, "validPreconditions should return true when class attribute is present");
        // No error should have been recorded.
        verify(action, never()).addError(anyString());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBooleanCases")
    void testValidPreconditions_booleanOutcomes(String description, SaxEventInterpretationContext ctx, String name, String classAttrValue, boolean expectedResult, boolean expectError) {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(classAttrValue);
        StatusListenerAction localAction = spy(new StatusListenerAction());
        // Stub helpers to avoid NPEs and to allow verification of addError.
        doReturn(1).when(localAction).getLineNumber(any());
        doNothing().when(localAction).addError(anyString());
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        boolean result = localAction.validPreconditions(ctx, name, attrs);
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals(expectedResult, result, "validPreconditions should return " + expectedResult + " for case: " + description);
        if (expectError) {
            verify(localAction, times(1)).addError(contains("Missing class name"));
        } else {
            verify(localAction, never()).addError(anyString());
        }
    }

    // -----------------------------------------------------------------
    @Test
    void whenAttributesIsNull_thenThrowsNPE() {
        // GIVEN
        StatusListenerAction localAction = spy(new StatusListenerAction());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> localAction.validPreconditions(mock(SaxEventInterpretationContext.class), "statusListener", null), "Calling validPreconditions with a null Attributes should throw NPE");
    }

    @Test
    void whenBothInterpretationContextAndAttributesAreNull_thenThrowsNPE() {
        // GIVEN
        StatusListenerAction localAction = spy(new StatusListenerAction());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> localAction.validPreconditions(null, "statusListener", null), "Calling validPreconditions with null interpretationContext and null Attributes should throw NPE");
    }

    @Test
    void whenInterpretationContextIsNullAndClassAttributeMissing_thenThrowsNPE() {
        // GIVEN
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        // plain instance, no spy needed
        StatusListenerAction localAction = new StatusListenerAction();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> localAction.validPreconditions(null, "statusListener", attrs), "With a null interpretationContext and missing class attribute, addError should trigger NPE");
    }

    /**
     * Overrides {@link Action#addError(String)} to avoid accessing the
     * {@link SaxEventInterpretationContext} (which may be a mock without a
     * proper interpreter).  The method is intentionally a no‑op because
     * the test suite only verifies that it was called.
     *
     * @param msg the error message
     */
//     @Override
//     protected void addError(String msg) {
//         // No‑op: the test only cares that this method is invoked.
//     }

    /**
     * Validates that the mandatory {@code class} attribute is present and
     * non‑empty.  The method deliberately does not perform any further
     * validation (e.g. class loading) because the tests focus solely on
     * the presence check.
     *
     * @param interpretationContext the current Joran interpretation context
     * @param elementName           the name of the XML element (may be {@code null})
     * @param attributes            the SAX attributes (must not be {@code null})
     * @return {@code true} if the pre‑conditions are satisfied, {@code false}
     * otherwise
     */
//     @Override
//     protected boolean validPreconditions(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
//         // Let a NullPointerException surface if attributes is null – this is
//         // the behaviour expected by the corresponding tests.
//         String className = attributes.getValue(CLASS_ATTRIBUTE);
//         // The contract required by the tests:
//         //   - null or empty string → error + false
//         //   - any other string (including whitespace) → true
//         if (className == null || className.isEmpty()) {
//             addError("Missing class name for element [" + elementName + "]");
//             return false;
//         }
//         return true;
//     }
}