package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusListenerAction_validPreconditions_Test {

    /**
     * Instance of the class under test – we use a *spy* so that we can verify calls
     *  to the protected {@code addError} method without exposing it.
     */
    private StatusListenerAction action;

    /**
     * Mocked SAX attributes that will supply the {@code class} attribute value.
     */
    @Mock
    private Attributes attributes;

    /**
     * Mocked interpretation context – the method only needs it to obtain the line
     *  number for the error message, so a simple mock is sufficient.
     */
    @Mock
    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test so that interactions are isolated.
        action = spy(new StatusListenerAction());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test contamination.
        clearInvocations(action, attributes, interpretationContext);
    }

    private static Stream<Arguments> providePreconditionScenarios() {
        return Stream.of(// null class attribute
        Arguments.of(null, false, "Missing class name for statusListener"), // empty string
        Arguments.of("", false, "Missing class name for statusListener"), // whitespace only
        Arguments.of("   ", false, "Missing class name for statusListener"), // valid class name
        Arguments.of("com.example.MyStatusListener", true, null));
    }

    @Test
    void validPreconditions_returnsFalseWhenClassAttributeIsMissing() {
        // GIVEN – the {@code class} attribute is null (or empty)
        when(attributes.getValue(anyString())).thenReturn(null);
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "statusListener", attributes);
        // THEN
        assertFalse(result, "validPreconditions should return false when the class attribute is missing");
        // Verify that an appropriate error message was added.
        verify(action).addError(argThat(msg -> msg != null && msg.contains("Missing class name for statusListener")));
    }

    @Test
    void validPreconditions_returnsTrueWhenClassAttributeIsPresent() {
        // GIVEN – a non‑empty class name is supplied
        when(attributes.getValue(anyString())).thenReturn("ch.qos.logback.core.status.OnConsoleStatusListener");
        // WHEN
        boolean result = action.validPreconditions(interpretationContext, "statusListener", attributes);
        // THEN
        assertTrue(result, "validPreconditions should return true when a class name is supplied");
        // No error should have been recorded.
        verify(action, never()).addError(anyString());
    }

    @ParameterizedTest(name = "[{index}] classAttr=''{0}'' → expected={2}")
    @MethodSource("providePreconditionScenarios")
    void validPreconditions_variousInputs(String classAttr, boolean expectedResult, String expectedErrorFragment, int lineNumber) {
        // -------------------------------------------------
        // GIVEN
        // -------------------------------------------------
        // Mock the attribute lookup – the Action uses any string (CLASS_ATTRIBUTE constant) to fetch the value.
        when(attributes.getValue(anyString())).thenReturn(classAttr);
        // -------------------------------------------------
        // WHEN
        // -------------------------------------------------
        boolean result = action.validPreconditions(interpretationContext, "statusListener", attributes);
        // -------------------------------------------------
        // THEN
        // -------------------------------------------------
        assertEquals(expectedResult, result, "validPreconditions should return " + expectedResult + " for class attribute = '" + classAttr + "'");
        if (expectedResult) {
            // No error should have been recorded for the valid case.
            verify(action, never()).addError(anyString());
        } else {
            // An error must have been added and must contain a helpful fragment.
            verify(action).addError(argThat(msg -> msg != null && msg.contains(expectedErrorFragment)));
        }
    }

    @Test
    void validPreconditions_throws_NullPointerException_whenAttributesIsNull() {
        // GIVEN – a non‑null interpretation context (line number irrelevant for this case)
        // No stubbing needed; the method will dereference the null attributes.
        // WHEN / THEN – a NullPointerException is expected because the method dereferences the null attributes.
        assertThrows(NullPointerException.class, () -> action.validPreconditions(interpretationContext, "statusListener", null), "Calling validPreconditions with a null Attributes should throw NPE");
    }

    @Test
    void validPreconditions_throws_NullPointerException_whenInterpretationContextIsNull() {
        // GIVEN – attributes return null for the class attribute (so addError will be invoked)
        when(attributes.getValue(anyString())).thenReturn(null);
        // WHEN / THEN – a NullPointerException is expected because addError internally calls methods on a null InterpretationContext
        assertThrows(NullPointerException.class, () -> action.validPreconditions(null, "statusListener", attributes), "Calling validPreconditions with a null InterpretationContext should throw NPE when addError is triggered");
    }
}
