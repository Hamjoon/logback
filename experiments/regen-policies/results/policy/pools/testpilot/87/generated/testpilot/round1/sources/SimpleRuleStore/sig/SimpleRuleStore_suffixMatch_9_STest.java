package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_suffixMatch_9_STest {

    @Test
    public void testSuffixMatch() {
        // Arrange: create a rule store and a mock action
        SimpleRuleStore store = new SimpleRuleStore();
        Action mockAction = Mockito.mock(Action.class);

        // Define a suffix pattern "*appender" (matches any path that ends with "appender")
        ElementPath suffixPattern = new ElementPath("*", "appender");
        store.addRule(suffixPattern, mockAction);

        // Act & Assert: a matching element path should yield a non‑null Supplier returning the mock action
        ElementPath matchingPath = new ElementPath("configuration", "appender");
        Supplier<Action> matchingSupplier = store.suffixMatch(matchingPath);
        assertNotNull("Supplier should be non‑null for a matching suffix", matchingSupplier);
        assertSame("Supplier should return the registered action", mockAction, matchingSupplier.get());

        // Act & Assert: a non‑matching element path should yield null
        ElementPath nonMatchingPath = new ElementPath("configuration", "logger");
        Supplier<Action> nonMatchingSupplier = store.suffixMatch(nonMatchingPath);
        assertNull("Supplier should be null for a non‑matching suffix", nonMatchingSupplier);
    }
}
