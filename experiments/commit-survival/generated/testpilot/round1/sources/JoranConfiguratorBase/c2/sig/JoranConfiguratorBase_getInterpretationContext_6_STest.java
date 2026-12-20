package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class JoranConfiguratorBase_getInterpretationContext_6_STest {

    /**
     * Minimal concrete implementation of {@link JoranConfiguratorBase} so that we can
     * instantiate it and invoke {@code getInterpretationContext()}.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // No rules needed for this test
        }

        @Override
        protected void addModelRules(RuleStore ruleStore) {
            // No model rules needed for this test
        }
    }

    @Test
    public void testGetInterpretationContext() {
        // Arrange: create a concrete configurator
        JoranConfiguratorBase configurator = new TestConfigurator();

        // Act: obtain the interpretation context twice
        SaxEventInterpretationContext ctx1 = configurator.getInterpretationContext();
        SaxEventInterpretationContext ctx2 = configurator.getInterpretationContext();

        // Assert: the context is never null
        assertNotNull("InterpretationContext should not be null", ctx1);
        // Assert: subsequent calls return the same instance (cached)
        assertSame("Subsequent calls should return the same SaxEventInterpretationContext instance", ctx1, ctx2);
    }
}
