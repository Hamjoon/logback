package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_getRuleStore_11_SBTest {

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator} required for the test.
     * The abstract methods are implemented as no‑ops because the behaviour under test
     * (the lazy creation and caching of the {@link RuleStore}) does not depend on them.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // no‑op for test
        }

        @Override
        protected void addInstanceConverterRules(RuleStore rs) {
            // no‑op for test
        }
    }

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock Context and configure the GenericXMLConfigurator
        Context mockContext = Mockito.mock(Context.class);
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(mockContext);

        // Act: invoke getRuleStore for the first time
        RuleStore firstCall = configurator.getRuleStore();

        // Assert: a non‑null SimpleRuleStore is returned and it holds the supplied Context
        assertNotNull("RuleStore should not be null", firstCall);
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                firstCall instanceof SimpleRuleStore);

        SimpleRuleStore simpleStore = (SimpleRuleStore) firstCall;
        // SimpleRuleStore inherits getContext() from ContextAwareBase
        assertSame("The SimpleRuleStore must retain the Context supplied to the configurator",
                mockContext, ((ContextAwareBase) simpleStore).getContext());

        // Act: invoke getRuleStore a second time
        RuleStore secondCall = configurator.getRuleStore();

        // Assert: the same instance is returned (caching behavior)
        assertSame("Subsequent calls must return the same RuleStore instance", firstCall, secondCall);
    }
}
