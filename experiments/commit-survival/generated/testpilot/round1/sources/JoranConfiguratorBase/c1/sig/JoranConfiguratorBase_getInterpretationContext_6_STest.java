package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JoranConfiguratorBase#getInterpretationContext()}.
 */
public class JoranConfiguratorBase_getInterpretationContext_6_STest {

    @Test
    public void testGetInterpretationContext() {
        // Create a real‑method mock of the abstract configurator
        JoranConfiguratorBase configurator = Mockito.mock(
                JoranConfiguratorBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Mock a Context – the configurator only needs it to initialise its internal state
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // First call should create and return a non‑null interpretation context
        SaxEventInterpretationContext ic1 = configurator.getInterpretationContext();
        assertNotNull("InterpretationContext should not be null after setContext()", ic1);

        // Subsequent calls must return the same instance (cached)
        SaxEventInterpretationContext ic2 = configurator.getInterpretationContext();
        assertSame("Subsequent calls must return the same InterpretationContext instance", ic1, ic2);
    }
}
