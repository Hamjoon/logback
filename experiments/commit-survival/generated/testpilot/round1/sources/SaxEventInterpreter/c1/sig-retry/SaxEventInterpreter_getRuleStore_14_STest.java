package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // ----- Arrange -------------------------------------------------------
        // Minimal context required by the interpreter
        Context context = new ContextBase();
        ContextAwareImpl ca = new ContextAwareImpl(context, "test-interpreter");

        // Create an empty RuleStore that will be supplied to the interpreter
        RuleStore ruleStore = new RuleStore();

        // SaxEventInterpreter needs a Context, a RuleStore, an ElementPath and a
        // list of SaxEvent objects (the latter can be empty for this test)
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                new ElementPath(),
                Collections.emptyList()
        );

        // ----- Act -----------------------------------------------------------
        // Retrieve the RuleStore from the interpreter
        RuleStore obtainedStore = interpreter.getRuleStore();

        // ----- Assert ---------------------------------------------------------
        // The store must be the same instance we passed in
        assertSame("Interpreter should return the supplied RuleStore", ruleStore, obtainedStore);
        assertNotNull("RuleStore should not be null", obtainedStore);

        // Initially the store must contain no rules
        assertTrue("RuleStore should be empty initially", obtainedStore.getAllRules().isEmpty());

        // Add a rule for the element "testElement"
        Action nop = new NOPAction();
        nop.setContext(context);
        Supplier<Action> supplier = () -> nop;                     // RuleStore expects a Supplier<Action>
        ElementSelector selector = new ElementSelector("testElement");
        obtainedStore.addRule(selector, supplier);

        // Build an ElementPath that matches the selector we just added
        ElementPath path = new ElementPath();
        path.add("testElement");

        // Retrieve the action via the RuleStore
        Action retrieved = obtainedStore.getAction(path);
        assertNotNull("Retrieved action should not be null", retrieved);
        assertThat("Retrieved action should be the same instance that was added",
                retrieved, sameInstance(nop));
    }
}
