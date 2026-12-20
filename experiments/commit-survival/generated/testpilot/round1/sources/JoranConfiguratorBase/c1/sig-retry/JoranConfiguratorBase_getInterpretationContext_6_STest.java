package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JoranConfiguratorBase#getInterpretationContext()}.
 */
public class JoranConfiguratorBase_getInterpretationContext_6_STest {

    /**
     * Minimal concrete implementation of {@link JoranConfiguratorBase}
     * required for the test. All abstract methods are stubbed out.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        protected void addInstanceConverter(Class<? extends Converter> converterClass) {
            // No‑op for test – we do not need any converters.
        }
    }

    @Test
    public void testGetInterpretationContext() {
        // Use the concrete test configurator instead of a mock.
        TestConfigurator configurator = new TestConfigurator();

        // Mock a Context – the configurator only needs it to initialise its internal state.
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // Initialise the internal SaxEventInterpreter (creates the InterpretationContext).
        configurator.start();

        // First call should create and return a non‑null interpretation context.
        SaxEventInterpretationContext ic1 = configurator.getInterpretationContext();
        assertNotNull("InterpretationContext should not be null after start()", ic1);

        // Subsequent calls must return the same instance (cached).
        SaxEventInterpretationContext ic2 = configurator.getInterpretationContext();
        assertSame("Subsequent calls must return the same InterpretationContext instance", ic1, ic2);
    }
}
