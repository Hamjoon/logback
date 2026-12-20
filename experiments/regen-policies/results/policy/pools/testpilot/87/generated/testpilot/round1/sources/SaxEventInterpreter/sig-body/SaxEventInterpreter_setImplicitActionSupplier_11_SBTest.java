package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_SBTest {

    @Test
    public void testSetImplicitActionSupplier() {
        // Create the interpreter and a dummy context (required for some internal checks)
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext((Context) null); // context is not used in this test

        // Supplier that always returns a new NOPAction instance
        Supplier<Action> supplier = NOPAction::new;

        // Set the implicit action supplier
        interpreter.setImplicitActionSupplier(supplier);

        // Create a start event for an element that has no explicit rule.
        // The interpreter should fall back to the implicit action supplied above.
        StartEvent startEvent = new StartEvent("unknown-element", null);

        // Interpret the event – the returned Action should be the one supplied.
        Action action = interpreter.interpret(startEvent);

        // Verify that the interpreter used the supplied implicit action.
        assertNotNull("The interpreter should return a non‑null Action", action);
        assertTrue("The returned Action should be an instance of NOPAction",
                action instanceof NOPAction);
    }
}
