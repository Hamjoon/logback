package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_getRuleStore_11_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a concrete configurator (JoranConfigurator) and assign a context
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(new ContextBase());

        // Act: obtain the rule store twice
        RuleStore firstCall = configurator.getRuleStore();
        RuleStore secondCall = configurator.getRuleStore();

        // Assert: the rule store is non‑null
        assertNotNull("RuleStore should not be null", firstCall);
        // Assert: the concrete type is SimpleRuleStore (the default implementation)
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                firstCall instanceof SimpleRuleStore);
        // Assert: subsequent calls return the same instance (cached)
        assertSame("Subsequent calls must return the same RuleStore instance",
                firstCall, secondCall);
    }
}
