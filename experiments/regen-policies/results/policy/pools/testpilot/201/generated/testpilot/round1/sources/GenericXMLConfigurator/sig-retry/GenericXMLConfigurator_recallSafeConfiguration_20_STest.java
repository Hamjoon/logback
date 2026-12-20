package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.model.ConfigurationModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_STest {

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // 1. When no safe configuration has been set, the method should return null.
        ContextBase context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        assertNull("Expected null when safe configuration is absent",
                configurator.recallSafeConfiguration());

        // 2. Create a concrete Model instance that represents a minimal configuration.
        ConfigurationModel configModel = new ConfigurationModel(context);
        // The ConfigurationModel constructor already sets the model name to "configuration".

        // Use reflection to set the private 'safeConfiguration' field.
        Field safeConfigField = GenericXMLConfigurator.class.getDeclaredField("safeConfiguration");
        safeConfigField.setAccessible(true);
        safeConfigField.set(configurator, configModel);

        // 3. Now recallSafeConfiguration should return the Model we injected.
        Model model = configurator.recallSafeConfiguration();
        assertNotNull("Expected a non‑null Model after recalling safe configuration", model);
        // The root model for a Logback configuration is a ConfigurationModel; its simple name ends with "Model".
        assertTrue("Root model should be a Model implementation",
                model.getClass().getSimpleName().endsWith("Model"));
        // The model name for the root element should be "configuration".
        // The Model interface defines getModelName(); it is public, so we can call it directly.
        String modelName = model.getModelName();
        assertEquals("Root model name should match the XML root element",
                "configuration", modelName);
    }
}
