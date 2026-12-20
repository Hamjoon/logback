package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ModelInterpretationContext#setConfiguratorHint(Object)}.
 */
public class ModelInterpretationContext_setConfiguratorHint_16_STest {

    @Test
    public void testSetConfiguratorHint() {
        // Arrange: create a minimal, functional ModelInterpretationContext instance
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act & Assert: set a non‑null hint and verify it is stored correctly
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame("Configurator hint should be the same instance that was set",
                hint, mic.getConfiguratorHint());

        // Act & Assert: set a null hint and verify it clears the stored value
        mic.setConfiguratorHint(null);
        assertNull("Configurator hint should be null after being cleared",
                mic.getConfiguratorHint());
    }
}
