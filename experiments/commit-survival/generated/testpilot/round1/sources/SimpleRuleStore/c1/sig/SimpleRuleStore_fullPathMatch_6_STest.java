package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_fullPathMatch_6_STest {

    @Test
    public void testFullPathMatch() {
        // Arrange: create a rule store and register a rule for the path "a/b/c"
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        Action mockAction = Mockito.mock(Action.class);
        ruleStore.addRule("a/b/c", mockAction);

        // Act & Assert: matching path should return a non‑null supplier that yields the registered action
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("a");
        matchingPath.addElement("b");
        matchingPath.addElement("c");

        Supplier<Action> matchingSupplier = ruleStore.fullPathMatch(matchingPath);
        assertNotNull("Supplier should be non‑null for a matching element path", matchingSupplier);
        assertSame("Supplier must return the action that was registered for the pattern", mockAction, matchingSupplier.get());

        // Act & Assert: non‑matching path should result in a null supplier
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("a");
        nonMatchingPath.addElement("b");
        nonMatchingPath.addElement("d");

        Supplier<Action> nonMatchingSupplier = ruleStore.fullPathMatch(nonMatchingPath);
        assertNull("Supplier should be null when the element path does not match any rule", nonMatchingSupplier);
    }
}
