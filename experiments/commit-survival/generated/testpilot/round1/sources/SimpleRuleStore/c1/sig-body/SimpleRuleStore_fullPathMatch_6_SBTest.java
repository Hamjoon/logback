package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_fullPathMatch_6_SBTest {

    @Test
    public void testFullPathMatch() {
        // Arrange – create a rule store and register a rule with a known selector
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        // mock Action to be returned by the supplier
        Action mockAction = Mockito.mock(Action.class);
        Supplier<Action> actionSupplier = () -> mockAction;

        // selector that expects the full path "a/b"
        ElementSelector selector = new ElementSelector("a/b");
        ruleStore.addRule(selector, actionSupplier);

        // Act – matching path
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("a");
        matchingPath.addElement("b");

        Supplier<Action> matchedSupplier = ruleStore.fullPathMatch(matchingPath);

        // Assert – the supplier is found and returns the mock action
        assertNotNull("A matching supplier should be returned", matchedSupplier);
        assertSame("The returned supplier should be the one that was registered", actionSupplier, matchedSupplier);
        assertSame("The supplier should produce the mock Action", mockAction, matchedSupplier.get());

        // Act – non‑matching path
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("a");
        nonMatchingPath.addElement("c");

        Supplier<Action> nonMatchedSupplier = ruleStore.fullPathMatch(nonMatchingPath);

        // Assert – no supplier should be found for a non‑matching path
        assertNull("No supplier should be returned for a non‑matching path", nonMatchedSupplier);
    }
}
