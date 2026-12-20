package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#matchActions(ElementPath)}.
 */
public class SimpleRuleStore_matchActions_4_STest {

    @Test
    public void testMatchActions() {
        // Arrange: create a rule store with a dummy context and a mock action
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);
        Action mockAction = Mockito.mock(Action.class);

        // Build the selector that will be used as the rule key: <configuration><appender>
        ElementSelector selector = new ElementSelector("configuration/appender");
        store.addRule(selector, () -> mockAction);

        // Build the element path that matches the selector
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration", 0);
        matchingPath.addElement("appender", 0);

        // Act & Assert: matching path should return a non‑null Supplier that yields the same action
        Supplier<Action> supplier = store.matchActions(matchingPath);
        assertNotNull("Supplier must be non‑null for a matching element path", supplier);
        assertSame("Supplier should return the exact action that was registered",
                mockAction, supplier.get());

        // Build a non‑matching element path
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration", 0);
        nonMatchingPath.addElement("logger", 0);

        // Act & Assert: a non‑matching path must yield null (no rule found)
        assertNull("No Supplier should be returned for a non‑matching element path",
                store.matchActions(nonMatchingPath));
    }
}
