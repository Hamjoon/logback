package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getRuleStore_11_SBTest {

    @Test
    public void testGetRuleStore() throws Exception {
        // Arrange: create a mock Context and a configurator instance
        Context mockContext = Mockito.mock(Context.class);
        // JoranConfigurator is a concrete subclass of GenericXMLConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(mockContext); // inherited from ContextAwareBase

        // Act: obtain the RuleStore for the first time
        RuleStore firstStore = configurator.getRuleStore();

        // Assert: the store is not null and is a SimpleRuleStore
        assertNotNull("RuleStore should not be null", firstStore);
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                firstStore instanceof SimpleRuleStore);

        // Verify that the SimpleRuleStore was constructed with the same Context
        Field contextField = SimpleRuleStore.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(firstStore);
        assertSame("SimpleRuleStore should hold the same Context instance",
                mockContext, storedContext);

        // Act: obtain the RuleStore a second time
        RuleStore secondStore = configurator.getRuleStore();

        // Assert: the same instance is returned (lazy initialization)
        assertSame("Subsequent calls should return the same RuleStore instance",
                firstStore, secondStore);
    }
}
