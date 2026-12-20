package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#setConfiguratorHint(Object)}.
 */
public class ModelInterpretationContext_setConfiguratorHint_16_STest {

    @Test
    public void testSetConfiguratorHint() {
        // Arrange: create a minimal, functional ModelInterpretationContext instance
        Context context = new ContextBase();
        Model model = Mockito.mock(Model.class);
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);
        BeanDescriptionCache beanDescriptionCache = new BeanDescriptionCache();
        DefaultNestedComponentRegistry nestedComponentRegistry = new DefaultNestedComponentRegistry();

        ModelInterpretationContext mic = new ModelInterpretationContext(
                context,
                model,
                propertyContainer,
                beanDescriptionCache,
                nestedComponentRegistry
        );

        // Act & Assert: set a non‑null hint and verify it is stored correctly
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        assertSame("Configurator hint should be the same instance that was set", hint, mic.getConfiguratorHint());

        // Act & Assert: set a null hint and verify it clears the stored value
        mic.setConfiguratorHint(null);
        assertNull("Configurator hint should be null after being cleared", mic.getConfiguratorHint());
    }
}
