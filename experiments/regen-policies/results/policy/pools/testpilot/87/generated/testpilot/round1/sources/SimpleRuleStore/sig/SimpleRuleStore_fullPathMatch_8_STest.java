package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_fullPathMatch_8_STest {

    @Test
    public void testFullPathMatch() {
        // Arrange – create a rule store and register a rule for a concrete element path
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        ElementPath registeredPath = new ElementPath();
        registeredPath.addElement("configuration");
        registeredPath.addElement("appender");

        Action mockAction = Mockito.mock(Action.class);
        ruleStore.addRule(registeredPath, () -> mockAction);

        // Act – query with an identical path (should match)
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");
        Supplier<Action> matchingSupplier = ruleStore.fullPathMatch(matchingPath);

        // Assert – a supplier is returned and it yields the registered action
        assertNotNull("fullPathMatch should return a non‑null Supplier for an exact match", matchingSupplier);
        assertSame("Supplier should provide the exact Action that was registered", mockAction, matchingSupplier.get());

        // Act – query with a non‑matching path (should not match)
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger"); // different leaf element
        Supplier<Action> nonMatchingSupplier = ruleStore.fullPathMatch(nonMatchingPath);

        // Assert – no supplier is returned for a non‑matching path
        assertNull("fullPathMatch should return null when the element path does not match any rule", nonMatchingSupplier);
    }
}
