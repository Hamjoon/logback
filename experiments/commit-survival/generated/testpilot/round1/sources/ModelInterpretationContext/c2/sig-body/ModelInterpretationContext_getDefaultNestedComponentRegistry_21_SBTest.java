package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDefaultNestedComponentRegistry_21_SBTest {

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        // Arrange: create a mock Context (the actual Context implementation is not needed for this test)
        Context mockContext = Mockito.mock(Context.class);

        // ModelInterpretationContext expects a Context and a Model; we can pass null for the Model
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, (Model) null);

        // Act: retrieve the DefaultNestedComponentRegistry
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();

        // Assert: the registry is non‑null
        assertNotNull("DefaultNestedComponentRegistry should not be null", registry);

        // Additionally verify that the registry knows the standard 'appender' component
        // (DefaultNestedComponentRegistry registers "appender" → ch.qos.logback.core.Appender)
        Class<?> componentClass = registry.getComponentClass("appender");
        assertEquals("Registry should map 'appender' to Appender class", Appender.class, componentClass);
    }
}
