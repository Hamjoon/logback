package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_fullPathMatch_6_STest {

    @Test
    public void testFullPathMatch() {
        // Arrange: create a rule store with a Context and register a rule for the path "a/b/c"
        Context context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);

        Action mockAction = Mockito.mock(Action.class);
        ElementSelector selector = new ElementSelector("a/b/c");
        Supplier<Action> actionSupplier = () -> mockAction;
        ruleStore.addRule(selector, actionSupplier);

        // Act & Assert: matching path should return a non‑null supplier that yields the registered action
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("a", 0);
        matchingPath.addElement("b", 0);
        matchingPath.addElement("c", 0);

        Supplier<Action> matchingSupplier = ruleStore.fullPathMatch(matchingPath);
        assertNotNull("Supplier should be non‑null for a matching element path", matchingSupplier);
        assertSame("Supplier must return the action that was registered for the pattern",
                mockAction, matchingSupplier.get());

        // Act & Assert: non‑matching path should result in a null supplier
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("a", 0);
        nonMatchingPath.addElement("b", 0);
        nonMatchingPath.addElement("d", 0);

        Supplier<Action> nonMatchingSupplier = ruleStore.fullPathMatch(nonMatchingPath);
        assertNull("Supplier should be null when the element path does not match any rule",
                nonMatchingSupplier);
    }
}
