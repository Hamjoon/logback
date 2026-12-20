package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_matchActions_5_STest {

    @Test
    public void testMatchActions() {
        // Create the rule store
        SimpleRuleStore store = new SimpleRuleStore();

        // Build an ElementPath that will be used for the rule
        ElementPath rulePath = new ElementPath();
        rulePath.addElement("configuration");
        rulePath.addElement("appender");

        // Mock an Action that will be associated with the rule
        Action mockAction = Mockito.mock(Action.class);

        // Register the rule in the store
        store.addRule(rulePath, mockAction);

        // Build a matching ElementPath (same sequence of element names)
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");

        // Build a non‑matching ElementPath
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger");

        // ----------- Matching case ----------
        Supplier<Action> matchingSupplier = store.matchActions(matchingPath);
        assertNotNull("Supplier should be returned for a matching path", matchingSupplier);
        Action suppliedAction = matchingSupplier.get();
        assertSame("The supplied Action must be the one registered with the rule", mockAction, suppliedAction);

        // ----------- Non‑matching case ----------
        Supplier<Action> nonMatchingSupplier = store.matchActions(nonMatchingPath);
        assertNull("No Supplier should be returned for a non‑matching path", nonMatchingSupplier);
    }
}
