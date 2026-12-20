package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

public class ShutdownHookAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Spy the action to be able to verify protected addError calls
        ShutdownHookAction action = spy(new ShutdownHookAction());

        /* -------------------------------------------------
         * 1. Valid pre‑conditions: empty context & correct name
         * ------------------------------------------------- */
        SaxEventInterpretationContext emptyCtx = mock(SaxEventInterpretationContext.class);
        when(emptyCtx.isEmpty()).thenReturn(true);

        boolean ok = action.validPreconditions(emptyCtx, "shutdownHook", mock(Attributes.class));
        assertTrue("Expected valid pre‑conditions to return true", ok);
        // No error should have been logged
        verify(action, never()).addError(anyString());

        /* -------------------------------------------------
         * 2. Invalid because the context is not empty
         * ------------------------------------------------- */
        SaxEventInterpretationContext nonEmptyCtx = mock(SaxEventInterpretationContext.class);
        when(nonEmptyCtx.isEmpty()).thenReturn(false);

        boolean notOk1 = action.validPreconditions(nonEmptyCtx, "shutdownHook", mock(Attributes.class));
        assertFalse("Expected pre‑conditions to fail when context is not empty", notOk1);
        verify(action).addError(contains("root element"));

        // Reset interactions before the next scenario
        reset(action);

        /* -------------------------------------------------
         * 3. Invalid because the element name is wrong
         * ------------------------------------------------- */
        SaxEventInterpretationContext emptyCtx2 = mock(SaxEventInterpretationContext.class);
        when(emptyCtx2.isEmpty()).thenReturn(true);

        boolean notOk2 = action.validPreconditions(emptyCtx2, "foo", mock(Attributes.class));
        assertFalse("Expected pre‑conditions to fail when element name is not 'shutdownHook'", notOk2);
        verify(action).addError(contains("Expected <shutdownHook>"));
    }
}
