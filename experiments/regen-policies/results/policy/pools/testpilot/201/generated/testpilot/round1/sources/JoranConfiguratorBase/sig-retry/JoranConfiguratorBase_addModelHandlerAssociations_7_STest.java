package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link JoranConfiguratorBase#addModelHandlerAssociations(DefaultProcessor)}.
 * The method is protected, therefore we expose it via a concrete subclass.
 */
public class JoranConfiguratorBase_addModelHandlerAssociations_7_STest {

    /**
     * Concrete subclass that makes the protected method visible for testing.
     */
    private static class TestableJoranConfigurator extends JoranConfiguratorBase {
        void exposeAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange: create the configurator and a fresh DefaultProcessor
        TestableJoranConfigurator configurator = new TestableJoranConfigurator();

        // Build the required Context and ModelInterpretationContext for DefaultProcessor
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // Use reflection to obtain the private field that stores the associations.
        // The field name in the current Logback source is "modelHandlerAssociations".
        Field assocField = DefaultProcessor.class.getDeclaredField("modelHandlerAssociations");
        assocField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> beforeMap = (Map<Class<?>, Object>) assocField.get(processor);
        // The map should be empty before the call.
        assertTrue("Map should be empty before adding associations", beforeMap.isEmpty());

        // Act: invoke the method under test
        configurator.exposeAddModelHandlerAssociations(processor);

        // Retrieve the map again (the same instance is mutated)
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> afterMap = (Map<Class<?>, Object>) assocField.get(processor);

        // Assert: the map must now contain entries (the configurator registers many defaults)
        assertFalse("Map should contain entries after addModelHandlerAssociations", afterMap.isEmpty());

        // Spot‑check a few expected model‑handler keys.
        // The exact model classes are internal to Logback; we verify that at least one
        // well‑known model class is present.  For example, the model for a property
        // definition is {@code ch.qos.logback.core.model.PropertyModel}.
        Class<?> propertyModelClass = Class.forName("ch.qos.logback.core.model.PropertyModel");
        assertTrue("PropertyModel should be registered", afterMap.containsKey(propertyModelClass));

        // Another typical model is the one for an appender definition.
        Class<?> appenderModelClass = Class.forName("ch.qos.logback.core.model.AppenderModel");
        assertTrue("AppenderModel should be registered", afterMap.containsKey(appenderModelClass));
    }
}
