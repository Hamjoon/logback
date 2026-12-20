package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getRuleStore()}.
 *
 * The test verifies two aspects:
 * <ul>
 *   <li>The interpreter provides a non‑null {@code RuleStore} by default.</li>
 *   <li>When a {@code RuleStore} is injected via {@code setRuleStore}, the same instance is returned by {@code getRuleStore}.</li>
 * </ul>
 */
public class SaxEventInterpreter_getRuleStore_14_SBTest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock Context (required by the constructor)
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the interpreter
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // Assert 1: the default RuleStore should be non‑null
        assertNotNull("Default RuleStore should not be null", interpreter.getRuleStore());

        // Arrange 2: create a mock RuleStore and inject it
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        interpreter.setRuleStore(mockRuleStore);

        // Assert 2: getRuleStore must return the exact instance that was set
        assertSame("getRuleStore should return the RuleStore set via setRuleStore",
                mockRuleStore, interpreter.getRuleStore());
    }
}
