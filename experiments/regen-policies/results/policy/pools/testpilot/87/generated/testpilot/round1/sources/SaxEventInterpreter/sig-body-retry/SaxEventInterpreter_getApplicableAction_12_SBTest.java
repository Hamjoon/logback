package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_getApplicableAction_12_SBTest {

    @Test
    public void testGetApplicableAction() {
        // -----------------------------------------------------------------
        // Mocks for collaborators
        // -----------------------------------------------------------------
        Context context = mock(Context.class);
        RuleStore ruleStore = mock(RuleStore.class);
        Supplier<Action> implicitSupplier = mock(Supplier.class);
        Supplier<Action> ruleSupplier = mock(Supplier.class);
        Action ruleAction = mock(Action.class);
        Action implicitAction = mock(Action.class);
        ElementPath elementPath = mock(ElementPath.class);
        Attributes attributes = mock(Attributes.class);

        // -----------------------------------------------------------------
        // Stubbing: ruleStore returns a supplier that yields ruleAction
        // -----------------------------------------------------------------
        when(ruleStore.matchActions(elementPath)).thenReturn(ruleSupplier);
        when(ruleSupplier.get()).thenReturn(ruleAction);
        // Stubbing: implicit supplier yields implicitAction
        when(implicitSupplier.get()).thenReturn(implicitAction);

        // -----------------------------------------------------------------
        // Build interpreter and inject dependencies via constructor
        // -----------------------------------------------------------------
        List<SaxEvent> emptyEventList = new ArrayList<>();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);
        // The implicit‑action supplier is set through its dedicated setter (it exists in the current API)
        interpreter.setImplicitActionSupplier(implicitSupplier);

        // -----------------------------------------------------------------
        // First scenario: a matching rule is found
        // -----------------------------------------------------------------
        Action result1 = interpreter.getApplicableAction(elementPath, attributes);
        assertSame("Should return the action supplied by the rule store", ruleAction, result1);
        // The returned action must have its context set
        verify(ruleAction, times(1)).setContext(context);
        // Implicit action must not be touched
        verify(implicitAction, never()).setContext(any());

        // -----------------------------------------------------------------
        // Reset interactions for the second scenario
        // -----------------------------------------------------------------
        reset(ruleAction, implicitAction, ruleSupplier, ruleStore);

        // -----------------------------------------------------------------
        // Stubbing: ruleStore now returns null (no matching rule)
        // -----------------------------------------------------------------
        when(ruleStore.matchActions(elementPath)).thenReturn(null);
        when(implicitSupplier.get()).thenReturn(implicitAction);

        // -----------------------------------------------------------------
        // Second scenario: no matching rule, implicit action is used
        // -----------------------------------------------------------------
        Action result2 = interpreter.getApplicableAction(elementPath, attributes);
        assertSame("Should return the implicit action when no rule matches", implicitAction, result2);
        // The implicit action must have its context set
        verify(implicitAction, times(1)).setContext(context);
        // No interaction with ruleAction (it is not even created)
        verify(ruleAction, never()).setContext(any());
    }
}
