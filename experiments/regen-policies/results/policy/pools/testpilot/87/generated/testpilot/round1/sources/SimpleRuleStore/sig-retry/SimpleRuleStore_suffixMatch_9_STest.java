package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_suffixMatch_9_STest {

    @Test
    public void testSuffixMatch() {
        // Arrange: create a rule store with a dummy Context and a mock Action
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);
        Action mockAction = Mockito.mock(Action.class);

        // Build the suffix pattern "* appender"
        ElementPath suffixPattern = new ElementPath();
        suffixPattern.addElement("*");
        suffixPattern.addElement("appender");

        // Register the rule using an ElementSelector and a Supplier that returns the mock Action
        store.addRule(new ElementSelector(suffixPattern), () -> mockAction);

        // ---- Matching case -------------------------------------------------
        // Build a path that should match the suffix pattern
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");

        // The store should return a non‑null Supplier for a matching suffix
        Supplier<Action> matchingSupplier = store.suffixMatch(matchingPath);
        assertNotNull("Supplier should be non‑null for a matching suffix", matchingSupplier);
        assertSame("Supplier should return the registered action", mockAction, matchingSupplier.get());

        // ---- Non‑matching case ---------------------------------------------
        // Build a path that does NOT match the suffix pattern
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.addElement("configuration");
        nonMatchingPath.addElement("logger");

        // The store should return null for a non‑matching suffix
        Supplier<Action> nonMatchingSupplier = store.suffixMatch(nonMatchingPath);
        assertNull("Supplier should be null for a non‑matching suffix", nonMatchingSupplier);
    }
}
