package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#setConfiguratorHint(Object)}.
 */
public class ModelInterpretationContext_setConfiguratorHint_16_STest {

    @Test
    public void testSetConfiguratorHint() {
        // Create a fresh context with a real Logback Context implementation
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Initially the hint should be null
        assertNull("Configurator hint should be null before any call", mic.getConfiguratorHint());

        // Set a simple String hint and verify it is stored correctly
        String stringHint = "simpleHint";
        mic.setConfiguratorHint(stringHint);
        assertSame("The stored hint must be the same instance that was set", stringHint, mic.getConfiguratorHint());

        // Set a mock configurator as hint and verify
        GenericXMLConfigurator mockConfigurator = Mockito.mock(GenericXMLConfigurator.class);
        mic.setConfiguratorHint(mockConfigurator);
        assertSame("The stored hint must be the mock configurator instance", mockConfigurator, mic.getConfiguratorHint());

        // Finally, set the hint to null and verify that it clears the stored value
        mic.setConfiguratorHint(null);
        assertNull("Configurator hint should be null after being cleared", mic.getConfiguratorHint());
    }
}
