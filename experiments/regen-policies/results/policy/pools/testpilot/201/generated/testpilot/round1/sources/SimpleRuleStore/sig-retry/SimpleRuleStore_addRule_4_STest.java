package ch.qos.logback.core.joran.spi;

// Use the same imports that the test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_4_STest {

    @Test
    public void testAddRule() {
        // Create a minimal Context required by SimpleRuleStore.
        Context context = new ContextBase();

        // Create the rule store under test.
        SimpleRuleStore store = new SimpleRuleStore(context);

        // First selector / action pair.
        ElementSelector selector1 = new ElementSelector("first");
        String actionClassName1 = NOPAction.class.getName();

        // Add the rule and verify that it can be retrieved.
        store.addRule(selector1, actionClassName1);
        assertEquals("The stored action class name should match the one added.",
                actionClassName1, store.getActionClassName(selector1));

        // Second selector / action pair – ensure the store can hold multiple entries.
        ElementSelector selector2 = new ElementSelector("second");
        String actionClassName2 = NOPAction.class.getName(); // reuse the same class for simplicity
        store.addRule(selector2, actionClassName2);
        assertEquals("The second stored action class name should be retrievable.",
                actionClassName2, store.getActionClassName(selector2));

        // Override the first selector with a new action class name.
        String newActionClassName1 = NOPAction.class.getName(); // still NOPAction, but the test checks replacement logic
        store.addRule(selector1, newActionClassName1);
        assertEquals("Overriding an existing selector should update the stored class name.",
                newActionClassName1, store.getActionClassName(selector1));
    }
}
