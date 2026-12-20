package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getRuleStore()}.
 */
public class SaxEventInterpreter_getRuleStore_14_SBTest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock Context and the interpreter under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // The interpreter should provide a non‑null default RuleStore after construction
        RuleStore defaultStore = interpreter.getRuleStore();
        assertNotNull("Default RuleStore should not be null", defaultStore);

        // Act: replace the RuleStore with a mock
        RuleStore mockStore = Mockito.mock(RuleStore.class);
        interpreter.setRuleStore(mockStore);

        // Assert: getRuleStore must return the mock that was set
        RuleStore retrievedStore = interpreter.getRuleStore();
        assertSame("getRuleStore should return the RuleStore that was set", mockStore, retrievedStore);
    }
}
