package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;

public class GenericXMLConfigurator_getRuleStore_11_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a concrete configurator instance (JoranConfigurator)
        JoranConfigurator configurator = new JoranConfigurator();

        // Act: retrieve the RuleStore twice
        RuleStore firstCall = configurator.getRuleStore();
        RuleStore secondCall = configurator.getRuleStore();

        // Assert: the RuleStore is not null
        assertNotNull("getRuleStore() should return a non‑null RuleStore", firstCall);
        // Assert: the returned instance is of the expected concrete type
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                firstCall instanceof SimpleRuleStore);
        // Assert: subsequent calls return the same instance (cached)
        assertSame("Multiple calls to getRuleStore() should return the same instance",
                firstCall, secondCall);
    }
}
