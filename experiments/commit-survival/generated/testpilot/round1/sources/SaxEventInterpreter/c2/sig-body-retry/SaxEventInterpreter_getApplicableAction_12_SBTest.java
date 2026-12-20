package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SaxEventInterpreter_getApplicableAction_12_SBTest {

    @Test
    public void testGetApplicableAction() throws Exception {
        // -----------------------------------------------------------------
        // Mocks for collaborators
        // -----------------------------------------------------------------
        RuleStore ruleStore = mock(RuleStore.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> implicitSupplier = (Supplier<Action>) mock(Supplier.class);
        Action implicitAction = mock(Action.class);
        when(implicitSupplier.get()).thenReturn(implicitAction);

        Context context = mock(Context.class);
        ElementPath elementPath = mock(ElementPath.class);
        Attributes attributes = mock(Attributes.class);

        // -----------------------------------------------------------------
        // Create interpreter using the real constructor signature
        // -----------------------------------------------------------------
        // The real constructor is: SaxEventInterpreter(Context, RuleStore, ElementPath, List<SaxEvent>)
        List<SaxEvent> emptyEventList = Collections.emptyList();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, emptyEventList);

        // Inject the implicit action supplier (the field is private in the production code)
        Field implicitSupplierField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        implicitSupplierField.setAccessible(true);
        implicitSupplierField.set(interpreter, implicitSupplier);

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
