package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_matchActions_5_SBTest {

    @Test
    public void testMatchActions() {
        // Mock a Context required by SimpleRuleStore
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        // Create an ElementPath that we will register a rule for
        // The constructor takes a single string with '/'‑separated elements
        ElementPath exactPath = new ElementPath("configuration/appender");

        // Create the selector that SimpleRuleStore expects for rule registration
        ElementSelector selector = new ElementSelector("configuration/appender");

        // Mock an Action instance
        Action mockAction = Mockito.mock(Action.class);

        // Register the rule using a Supplier that returns the mocked Action
        ruleStore.addRule(selector, () -> mockAction);

        // 1. Verify that matchActions returns a non‑null Supplier for the exact path
        Supplier<Action> supplier = ruleStore.matchActions(exactPath);
        assertNotNull("Supplier should not be null for a registered path", supplier);
        assertSame("Supplier should return the registered Action", mockAction, supplier.get());

        // 2. Verify that a non‑registered path yields null (no fallback rule)
        ElementPath unknownPath = new ElementPath("configuration/unknown");
        Supplier<Action> unknownSupplier = ruleStore.matchActions(unknownPath);
        assertNull("Supplier should be null for an unknown path", unknownSupplier);
    }
}
