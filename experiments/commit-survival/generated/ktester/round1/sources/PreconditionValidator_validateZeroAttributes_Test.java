package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateZeroAttributes_Test {

    @Mock
    ContextAware // mock for the ContextAware origin
    origin;

    @Mock
    Context // mock for the Context returned by origin
    context;

    @Mock
    SaxEventInterpretationContext // mock for the interpretation context
    intercon;

    @Mock
    Attributes // mock for the XML attributes
    attributes;

    /**
     * Common stubbing that is required for every test:
     * - origin.getContext() must return a Context instance because the
     *   PreconditionValidator constructor stores it.
     */
    @BeforeEach
    void setupBeforeEach() {
        when(origin.getContext()).thenReturn(context);
    }

    @Test
    void whenAttributesIsNull_thenValidatorRemainsValidAndNoErrorLogged() {
        // GIVEN
        PreconditionValidator validator = new PreconditionValidator(origin, intercon, "someTag", null);
        // WHEN
        validator.validateZeroAttributes();
        // THEN
        assertTrue(validator.isValid(), "Validator should stay valid when attributes are null");
        // No interaction with addError – we verify that the protected method was never called.
        PreconditionValidator spy = spy(validator);
        // calling the method again on the spy to be able to verify protected call count
        spy.validateZeroAttributes();
        verify(spy, never()).addError(anyString());
    }

    @Test
    void whenAttributesLengthIsZero_thenValidatorRemainsValidAndNoErrorLogged() {
        // GIVEN
        when(attributes.getLength()).thenReturn(0);
        PreconditionValidator validator = new PreconditionValidator(origin, intercon, "emptyTag", attributes);
        // WHEN
        validator.validateZeroAttributes();
        // THEN
        assertTrue(validator.isValid(), "Validator should stay valid when there are no attributes");
        // Verify that addError was not invoked.
        PreconditionValidator spy = spy(validator);
        spy.validateZeroAttributes();
        verify(spy, never()).addError(anyString());
    }

    @Test
    void whenAttributesLengthIsNonZero_thenValidatorBecomesInvalidAndErrorIsLogged() {
        // GIVEN
        when(attributes.getLength()).thenReturn(3);
        // Mock the static method Action.getLineNumber(intercon) to return a deterministic line number.
        try (MockedStatic<Action> mockedAction = Mockito.mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(42);
            PreconditionValidator validator = new PreconditionValidator(origin, intercon, "badTag", attributes);
            // spy to capture protected addError call
            PreconditionValidator spy = spy(validator);
            // WHEN
            spy.validateZeroAttributes();
            // THEN
            assertFalse(spy.isValid(), "Validator should be marked as invalid when attributes are present");
            // Verify that addError was called exactly once with a message containing the tag and line number.
            verify(spy, times(1)).addError(contains("Element [badTag] should have no attributes, near line 42"));
        }
    }

    /* -------------------------------------------------------------
     *  4. null tag handling
     * ------------------------------------------------------------- */
    @Test
    void whenTagIsNull_andAttributesNonZero_thenErrorContainsLiteralNull() {
        // GIVEN
        when(attributes.getLength()).thenReturn(2);
        try (MockedStatic<Action> mockedAction = Mockito.mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(7);
            PreconditionValidator validator = new PreconditionValidator(origin, intercon, null, attributes);
            PreconditionValidator spy = spy(validator);
            // WHEN
            spy.validateZeroAttributes();
            // THEN
            assertFalse(spy.isValid(), "Validator must be invalid even if tag is null");
            verify(spy, times(1)).addError(contains("Element [null] should have no attributes, near line 7"));
        }
    }

    /* -------------------------------------------------------------
     *  5. null interpretation context handling
     * ------------------------------------------------------------- */
    @Test
    void whenInterpretationContextIsNull_andAttributesNonZero_thenNpePropagates() {
        // GIVEN
        when(attributes.getLength()).thenReturn(1);
        // Mock static Action to throw NPE when called with a null context
        try (MockedStatic<Action> mockedAction = Mockito.mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(null)).thenThrow(new NullPointerException("intercon is null"));
            PreconditionValidator validator = new PreconditionValidator(origin, null, "tag", attributes);
            // No spy needed – we want the real exception to surface
            // WHEN / THEN
            assertThrows(NullPointerException.class, validator::validateZeroAttributes, "Calling validateZeroAttributes with a null interpretation context should propagate NPE");
        }
    }

    /* -------------------------------------------------------------
     *  6. idempotent after first invalid call
     * ------------------------------------------------------------- */
    @Test
    void whenAlreadyInvalid_subsequentZeroLengthCallDoesNotResetValidOrLogError() {
        // GIVEN – first call makes the validator invalid
        when(attributes.getLength()).thenReturn(4);
        try (MockedStatic<Action> mockedAction = Mockito.mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(99);
            PreconditionValidator validator = new PreconditionValidator(origin, intercon, "tag", attributes);
            PreconditionValidator spy = spy(validator);
            // first (invalid) call
            spy.validateZeroAttributes();
            // Reset mock interactions to focus on the second call
            clearInvocations(spy);
            // Change attributes to length 0 for the second call
            when(attributes.getLength()).thenReturn(0);
            // WHEN
            // second call with zero attributes
            spy.validateZeroAttributes();
            // THEN
            assertFalse(spy.isValid(), "Validator must stay invalid after a previous failure");
            verify(spy, never()).addError(anyString());
        }
    }

    /* -------------------------------------------------------------
     *  7. multiple invalid calls – each logs its own error
     * ------------------------------------------------------------- */
    @Test
    void whenCalledTwiceWithNonZeroAttributes_eachCallLogsErrorAndvalidRemainsFalse() {
        // GIVEN
        when(attributes.getLength()).thenReturn(2);
        try (MockedStatic<Action> mockedAction = Mockito.mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(55);
            PreconditionValidator validator = new PreconditionValidator(origin, intercon, "multiTag", attributes);
            PreconditionValidator spy = spy(validator);
            // WHEN – first call
            spy.validateZeroAttributes();
            // WHEN – second call
            spy.validateZeroAttributes();
            // THEN
            assertFalse(spy.isValid(), "Validator stays invalid after repeated failures");
            verify(spy, times(2)).addError(contains("Element [multiTag] should have no attributes, near line 55"));
        }
    }

    /* -------------------------------------------------------------
     *  8. method‑chaining behaviour
     * ------------------------------------------------------------- */
    @Test
    void validateZeroAttributes_isChainable_andBehavesConsistentlyAcrossChain() {
        // GIVEN
        when(attributes.getLength()).thenReturn(1);
        try (MockedStatic<Action> mockedAction = Mockito.mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(intercon)).thenReturn(13);
            PreconditionValidator validator = new PreconditionValidator(origin, intercon, "chainTag", attributes);
            PreconditionValidator spy = spy(validator);
            // WHEN – chain two invocations
            PreconditionValidator returned = spy.validateZeroAttributes().validateZeroAttributes();
            // THEN – the returned object must be the same instance
            assertSame(spy, returned, "Method must return 'this' to allow chaining");
            assertFalse(spy.isValid(), "Validator must be invalid after the first failing call");
            verify(spy, times(2)).addError(contains("Element [chainTag] should have no attributes, near line 13"));
        }
    }

    /* -------------------------------------------------------------
     *  9. attributes.getLength() throws unchecked exception
     * ------------------------------------------------------------- */
    @Test
    void whenAttributesGetLengthThrowsRuntimeException_thenExceptionPropagates() {
        // GIVEN
        when(attributes.getLength()).thenThrow(new RuntimeException("boom"));
        PreconditionValidator validator = new PreconditionValidator(origin, intercon, "tag", attributes);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, validator::validateZeroAttributes, "RuntimeException from Attributes#getLength() must propagate");
        assertEquals("boom", ex.getMessage());
    }
}
