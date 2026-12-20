package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorHint_15_SBTest {

    @Test
    public void testGetConfiguratorHint() {
        // Arrange – create the minimal collaborators required by the constructor
        Context context = Mockito.mock(Context.class);
        Model model = Mockito.mock(Model.class);
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        BeanDescriptionCache cache = new BeanDescriptionCache();

        // Act – instantiate the class under test
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model, registry, cache);

        // Assert – the default configurator hint should be null
        assertNull("Configurator hint should be null before it is set", mic.getConfiguratorHint());

        // Arrange – set a known hint value
        String expectedHint = "testHint";

        // The class provides a setter for the hint (public void setConfiguratorHint(Object))
        mic.setConfiguratorHint(expectedHint);

        // Assert – the getter must return the value that was set
        assertEquals("Configurator hint should return the value that was set", expectedHint, mic.getConfiguratorHint());
    }
}
