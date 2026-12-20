package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getRuleStore()}.
 */
public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock Context (the interpreter only needs a non‑null reference)
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the interpreter and inspect its rule store
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // The interpreter should provide a non‑null default RuleStore
        RuleStore defaultStore = interpreter.getRuleStore();
        assertNotNull("Default RuleStore should not be null", defaultStore);

        // Replace the default store with a known instance
        SimpleRuleStore customStore = new SimpleRuleStore();
        interpreter.setRuleStore(customStore);

        // Assert: getRuleStore now returns the custom store we set
        RuleStore retrievedStore = interpreter.getRuleStore();
        assertSame("getRuleStore should return the store that was set via setRuleStore",
                customStore, retrievedStore);
    }
}
