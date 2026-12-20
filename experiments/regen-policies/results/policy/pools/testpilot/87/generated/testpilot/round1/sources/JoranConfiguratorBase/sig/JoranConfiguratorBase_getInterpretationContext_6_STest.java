package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_getInterpretationContext_6_STest {

    @Test
    public void testGetInterpretationContext() {
        // Create a minimal concrete subclass of the abstract JoranConfiguratorBase.
        JoranConfiguratorBase configurator = new JoranConfiguratorBase() {
            @Override
            public void addInstanceRules(RuleStore ruleStore) {
                // No rules needed for this test.
            }

            @Override
            public void addImplicitRules(RuleStore ruleStore) {
                // No implicit rules needed for this test.
            }

            @Override
            public void addInstanceConverterRules(RuleStore ruleStore) {
                // No converter rules needed for this test.
            }
        };

        // The interpretation context should be created during construction.
        SaxEventInterpretationContext ctx = configurator.getInterpretationContext();

        // Verify that the context is not null.
        assertNotNull("InterpretationContext should not be null", ctx);

        // Verify that repeated calls return the same instance (i.e., it's cached).
        assertSame("InterpretationContext should be the same instance on repeated calls",
                ctx, configurator.getInterpretationContext());
    }
}
