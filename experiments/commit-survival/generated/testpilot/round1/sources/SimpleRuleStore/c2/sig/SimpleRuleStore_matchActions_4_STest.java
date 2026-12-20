package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#matchActions(ElementPath)}.
 */
public class SimpleRuleStore_matchActions_4_STest {

    @Test
    public void testMatchActions() {
        // Arrange: create a rule store and a mock action
        SimpleRuleStore store = new SimpleRuleStore();
        Action mockAction = Mockito.mock(Action.class);

        // Build the element path that will be used as the rule key: <configuration><appender>
        ElementPath rulePath = new ElementPath();
        rulePath.addElement("configuration");
        rulePath.addElement("appender");
        store.addRule(rulePath, mockAction);

        // Act & Assert: matching path should return a non‑null Supplier that yields the same action
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");
        Supplier<Action> supplier = store.matchActions(matchingPath);
        assertNotNull("Supplier must be non‑null for a matching element path", supplier);
        assertSame("Supplier should return the exact action that was registered", mockAction, supplier.get());

        // Act & Assert: a non‑matching path must yield null (no rule found)
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger");
        assertNull("No Supplier should be returned for a non‑matching element path",
                store.matchActions(nonMatchingPath));
    }
}
