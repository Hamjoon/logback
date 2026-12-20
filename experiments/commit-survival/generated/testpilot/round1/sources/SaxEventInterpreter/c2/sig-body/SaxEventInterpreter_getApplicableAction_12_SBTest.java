package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_getApplicableAction_12_SBTest {

    @Test
    public void testGetApplicableAction() {
        // Mocks for collaborators
        RuleStore ruleStore = mock(RuleStore.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> implicitSupplier = (Supplier<Action>) mock(Supplier.class);
        Action implicitAction = mock(Action.class);
        when(implicitSupplier.get()).thenReturn(implicitAction);

        Context context = mock(Context.class);

        // Instance under test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ruleStore, implicitSupplier, context);

        // Common arguments
        ElementPath elementPath = mock(ElementPath.class);
        Attributes attributes = mock(Attributes.class);

        // -----------------------------------------------------------------
        // Case 1: ruleStore returns a non‑null Supplier (explicit action)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Supplier<Action> explicitSupplier = (Supplier<Action>) mock(Supplier.class);
        Action explicitAction = mock(Action.class);
        when(ruleStore.matchActions(elementPath)).thenReturn(explicitSupplier);
        when(explicitSupplier.get()).thenReturn(explicitAction);

        Action resultExplicit = interpreter.getApplicableAction(elementPath, attributes);

        // Verify that the explicit action is returned and its context is set
        assertSame("Should return the explicit action supplied by ruleStore", explicitAction, resultExplicit);
        verify(explicitAction, times(1)).setContext(context);
        // Implicit supplier must not be invoked in this branch
        verify(implicitSupplier, never()).get();

        // -----------------------------------------------------------------
        // Case 2: ruleStore returns null (fallback to implicit action)
        // -----------------------------------------------------------------
        // Reset the ruleStore mock to return null for this call
        reset(ruleStore);
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        // Ensure implicit supplier still returns the same implicitAction
        when(implicitSupplier.get()).thenReturn(implicitAction);

        Action resultImplicit = interpreter.getApplicableAction(elementPath, attributes);

        // Verify that the implicit action is returned and its context is set
        assertSame("Should return the implicit action when ruleStore yields null", implicitAction, resultImplicit);
        verify(implicitAction, times(1)).setContext(context);
        // Implicit supplier must have been invoked exactly once in this branch
        verify(implicitSupplier, times(1)).get();
    }
}
