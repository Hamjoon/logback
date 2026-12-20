package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_getApplicableAction_12_SBDTest {

    @Test
    public void testGetApplicableAction() {
        // ----- common test fixtures -------------------------------------------------
        // a dummy context
        Context context = new ContextBase();

        // mock collaborators
        RuleStore ruleStore = mock(RuleStore.class);

        // interpreter under test – use the constructor required by the current API
        ElementPath rootPath = new ElementPath();               // dummy root path
        List<SaxEvent> dummyEvents = new ArrayList<>();        // no events needed for this test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, rootPath, dummyEvents);

        // mock element paths and attributes (they are not inspected by the logic we test)
        ElementPath elementPath1 = mock(ElementPath.class);
        ElementPath elementPath2 = mock(ElementPath.class);
        Attributes attributes = mock(Attributes.class);

        // ----- first scenario: ruleStore supplies an explicit action -----------------
        Action explicitAction = mock(Action.class);
        Supplier<Action> explicitSupplier = () -> explicitAction;

        // ruleStore returns a non‑null supplier for elementPath1
        when(ruleStore.matchActions(elementPath1)).thenReturn(explicitSupplier);

        // implicit action supplier (should NOT be used in this branch)
        Action implicitAction = mock(Action.class);
        Supplier<Action> implicitSupplier = () -> implicitAction;
        interpreter.setImplicitActionSupplier(implicitSupplier);

        // invoke the method
        Action result1 = interpreter.getApplicableAction(elementPath1, attributes);

        // verify that the explicit action is returned and its context is set
        assertSame("Should return the action supplied by the rule store", explicitAction, result1);
        verify(explicitAction, times(1)).setContext(context);
        // implicit action must not be touched
        verify(implicitAction, never()).setContext(any());

        // ----- second scenario: ruleStore returns null, implicit action is used -------
        // ruleStore returns null for elementPath2
        when(ruleStore.matchActions(elementPath2)).thenReturn(null);

        // invoke the method again
        Action result2 = interpreter.getApplicableAction(elementPath2, attributes);

        // verify that the implicit action is returned and its context is set
        assertSame("Should return the implicit action when rule store yields null", implicitAction, result2);
        verify(implicitAction, times(1)).setContext(context);
        // explicit action must not be called again
        verifyNoMoreInteractions(explicitAction);
    }
}
