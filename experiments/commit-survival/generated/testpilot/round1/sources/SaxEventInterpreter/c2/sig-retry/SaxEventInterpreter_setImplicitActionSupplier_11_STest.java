package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_STest {

    @Test
    public void testSetImplicitActionSupplier() {
        // ----- arrange -------------------------------------------------------
        // basic Logback context
        Context context = new ContextBase();

        // collaborators required by the SaxEventInterpreter constructor
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        // the interpreter maintains its own element path – we can give it an empty one
        ElementPath elementPath = new ElementPath();
        // a mutable list that will receive the events (not used by the test logic)
        List<SaxEvent> eventList = new ArrayList<>();

        // create the interpreter with the full‑argument constructor
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // mock the implicit‑action supplier and the action it will produce
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = Mockito.mock(Supplier.class);
        Action implicitAction = Mockito.mock(Action.class);
        Mockito.when(supplier.get()).thenReturn(implicitAction);

        // tell the rule store that it has no rule for any element path
        Mockito.when(ruleStore.match(Mockito.any(ElementPath.class))).thenReturn(null);

        // install the supplier
        interpreter.setImplicitActionSupplier(supplier);

        // mock a StartEvent that represents an unknown element
        StartEvent unknownStart = Mockito.mock(StartEvent.class);
        // the interpreter will query the element path from the event; we can return a fresh path
        Mockito.when(unknownStart.getElementPath()).thenReturn(new ElementPath());

        // ----- act -----------------------------------------------------------
        interpreter.add(unknownStart);

        // ----- assert ---------------------------------------------------------
        // the supplier must have been consulted exactly once
        Mockito.verify(supplier, Mockito.times(1)).get();

        // the interpreter should have injected the current Context into the created Action
        Mockito.verify(implicitAction, Mockito.times(1)).setContext(context);
    }
}
