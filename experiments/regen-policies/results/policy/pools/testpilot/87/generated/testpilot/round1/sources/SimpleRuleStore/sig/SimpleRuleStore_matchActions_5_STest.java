package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;

public class SimpleRuleStore_matchActions_5_STest {

    @Test
    public void testMatchActions() {
        // Arrange – create a rule store and a mock action
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        Action mockAction = mock(Action.class);
        // add a rule that matches the element path "configuration/appender"
        ruleStore.addRule("configuration/appender", mockAction);

        // Act – create a matching ElementPath
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");
        Supplier<Action> matchingSupplier = ruleStore.matchActions(matchingPath);

        // Assert – the supplier should be non‑null and return the mock action
        assertNotNull("Supplier for a matching path must not be null", matchingSupplier);
        Action returnedAction = matchingSupplier.get();
        assertSame("Returned action must be the one registered for the pattern", mockAction, returnedAction);

        // Act – create a non‑matching ElementPath
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger");
        Supplier<Action> nonMatchingSupplier = ruleStore.matchActions(nonMatchingPath);

        // Assert – the supplier should be null for a path that does not match any rule
        assertNull("Supplier for a non‑matching path must be null", nonMatchingSupplier);
    }
}
