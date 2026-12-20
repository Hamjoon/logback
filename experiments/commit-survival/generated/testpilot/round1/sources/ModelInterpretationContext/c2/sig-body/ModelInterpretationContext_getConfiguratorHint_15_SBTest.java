package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorHint_15_SBTest {

    @Test
    public void testGetConfiguratorHint() throws Exception {
        // Mock all constructor dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> mockAppenderAttachable = Mockito.mock(AppenderAttachable.class);
        BeanDescriptionCache mockBeanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockNestedComponentRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Create the instance under test
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockAppenderAttachable,
                mockBeanDescriptionCache,
                mockNestedComponentRegistry
        );

        // Prepare a hint object
        Object expectedHint = "myConfiguratorHint";

        // Set the private field via reflection (covers both cases: with/without a public setter)
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        hintField.set(mic, expectedHint);

        // Verify that getConfiguratorHint returns the same object
        Object actualHint = mic.getConfiguratorHint();
        assertSame("The configurator hint returned should be the same instance that was set",
                expectedHint, actualHint);
    }
}
