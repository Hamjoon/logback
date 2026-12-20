package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_middleMatch_11_STest {

    @Test
    public void testMiddleMatch() {
        // Arrange – create a SimpleRuleStore with a Context and register a rule that contains a wildcard in the middle
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // The rule pattern uses a wildcard (*) for the third element
        ElementSelector selector = new ElementSelector("configuration/appender/*/encoder", context);
        Action mockAction = Mockito.mock(Action.class);
        store.addRule(selector, mockAction);

        // Act – ask the store for a middle‑match on a concrete path that should match the wildcard rule
        ElementPath concretePath = new ElementPath("configuration", "appender", "FILE", "encoder");
        Supplier<Action> supplier = store.middleMatch(concretePath);

        // Assert – a supplier must be returned and it must supply the same Action instance
        assertNotNull("middleMatch should return a non‑null Supplier for a matching path", supplier);
        assertSame("Supplier should return the Action that was registered for the rule",
                mockAction, supplier.get());

        // Also verify that a non‑matching path yields null
        ElementPath nonMatchingPath = new ElementPath("configuration", "appender", "FILE", "layout");
        assertNull("middleMatch should return null for a non‑matching path",
                store.middleMatch(nonMatchingPath));
    }
}
