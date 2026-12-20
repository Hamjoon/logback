package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_matchActions_5_SBTest {

    @Test
    public void testMatchActions() {
        // Create the rule store
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        // Create an element path that we will register a rule for
        ElementPath exactPath = new ElementPath("configuration", "appender");

        // Mock an Action instance
        Action mockAction = Mockito.mock(Action.class);

        // Register the rule
        ruleStore.addRule(exactPath, mockAction);

        // 1. Verify that matchActions returns a non‑null Supplier for the exact path
        Supplier<Action> supplier = ruleStore.matchActions(exactPath);
        assertNotNull("Supplier should not be null for a registered path", supplier);
        assertSame("Supplier should return the registered Action", mockAction, supplier.get());

        // 2. Verify that a non‑registered path yields null (no fallback rule)
        ElementPath unknownPath = new ElementPath("configuration", "unknown");
        Supplier<Action> unknownSupplier = ruleStore.matchActions(unknownPath);
        assertNull("Supplier should be null for an unknown path", unknownSupplier);
    }
}
