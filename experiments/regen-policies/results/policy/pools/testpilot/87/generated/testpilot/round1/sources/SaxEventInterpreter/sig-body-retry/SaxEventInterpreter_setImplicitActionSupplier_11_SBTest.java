package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setImplicitActionSupplier_11_SBTest {

    @Test
    public void testSetImplicitActionSupplier() {
        // --------------------------------------------------------------------
        // Build the minimal objects required by SaxEventInterpreter's ctor.
        // --------------------------------------------------------------------
        Context context = null; // not needed for this test

        // A very small stub implementation of RuleStore – all methods return
        // defaults because the test only cares about the implicit‑action supplier.
        RuleStore ruleStore = new RuleStore() {
            @Override public void addRule(ElementPath elementPath, Action action) {}
            @Override public void addInstanceRule(ElementPath elementPath, Action action) {}
            @Override public void addImplicitAction(Action a) {}
            @Override public Action getImplicitAction(ElementPath elementPath) { return null; }
            @Override public Action getActionForElementPath(ElementPath elementPath) { return null; }
            @Override public List<Action> getAllImplicitActions() { return Collections.emptyList(); }
        };

        ElementPath elementPath = new ElementPath();               // empty path
        List<SaxEvent> eventList = Collections.emptyList();       // no pre‑recorded events

        // Construct the interpreter with the stubs above.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // --------------------------------------------------------------------
        // Supply an implicit action supplier that always creates a NOPAction.
        // --------------------------------------------------------------------
        Supplier<Action> supplier = NOPAction::new;
        interpreter.setImplicitActionSupplier(supplier);

        // --------------------------------------------------------------------
        // Create a StartEvent for an element that has no explicit rule.
        // --------------------------------------------------------------------
        // The full constructor of StartEvent requires many parameters; we can
        // safely pass null for the optional ones (attributes, locator, etc.).
        StartEvent startEvent = new StartEvent(
                new ElementPath(),          // element path for this event
                "unknown-element",         // element name
                null,                      // namespace URI
                null,                      // qName
                (Attributes) null,         // attributes
                (Locator) null              // locator
        );

        // --------------------------------------------------------------------
        // Interpret the event – the interpreter should use the supplied
        // implicit action and return a NOPAction instance.
        // --------------------------------------------------------------------
        Action action = interpreter.interpret(startEvent);

        // --------------------------------------------------------------------
        // Verify the result.
        // --------------------------------------------------------------------
        assertNotNull("The interpreter should return a non‑null Action", action);
        assertTrue("The returned Action should be an instance of NOPAction",
                action instanceof NOPAction);
    }
}
