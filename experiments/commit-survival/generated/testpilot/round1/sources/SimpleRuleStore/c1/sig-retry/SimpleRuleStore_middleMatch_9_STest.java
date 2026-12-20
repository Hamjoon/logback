package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_middleMatch_9_STest {

    @Test
    public void testMiddleMatch() {
        // Arrange – create a rule store and a mock action
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        Action mockAction = Mockito.mock(Action.class);
        // rule that matches the path "configuration/appender"
        ElementSelector ruleSelector = new ElementSelector("configuration/appender");
        store.addRule(ruleSelector, () -> mockAction);

        // Act – query a path that contains the rule as a middle segment
        ElementPath testPath = new ElementPath("configuration/appender/encoder");
        Supplier<Action> middleSupplier = store.middleMatch(testPath);

        // Assert – the supplier should be found and return the mock action
        assertNotNull("middleMatch should return a non‑null supplier for a matching middle path", middleSupplier);
        assertSame("The supplier should provide the action that was registered", mockAction, middleSupplier.get());

        // Act – query a path that does NOT match any rule
        ElementPath nonMatchingPath = new ElementPath("configuration/root/logger");
        Supplier<Action> nonMatchingSupplier = store.middleMatch(nonMatchingPath);

        // Assert – no supplier should be found
        assertNull("middleMatch should return null when no middle rule matches", nonMatchingSupplier);
    }
}
