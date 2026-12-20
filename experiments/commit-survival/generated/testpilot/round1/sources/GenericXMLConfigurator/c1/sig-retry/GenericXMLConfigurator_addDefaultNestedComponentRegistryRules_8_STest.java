package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.model.ConfigurationModel;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_STest {

    /**
     * Subclass that makes the protected method {@code addDefaultNestedComponentRegistryRules}
     * visible for the test and provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op: the test does not need any implicit rule handling.
        }

        void invokeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() throws Exception {
        // Arrange: create a fresh registry and a configurator that can call the protected method
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        TestableConfigurator configurator = new TestableConfigurator();

        // Act: invoke the method under test
        configurator.invokeAddDefaultNestedComponentRegistryRules(registry);

        // Use reflection to obtain the internal map that stores the element‑to‑model mappings
        Field mapField = DefaultNestedComponentRegistry.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> componentMap = (Map<String, Class<?>>) mapField.get(registry);

        // Assert: the map must contain the expected default entries
        assertNotNull("Component map should not be null", componentMap);
        assertEquals("Appender entry", AppenderModel.class, componentMap.get("appender"));
        assertEquals("Appender‑ref entry", AppenderRefModel.class, componentMap.get("appender-ref"));
        assertEquals("Property entry", PropertyModel.class, componentMap.get("property"));
        assertEquals("Timestamp entry", TimestampModel.class, componentMap.get("timestamp"));
        assertEquals("Include entry", IncludeModel.class, componentMap.get("include"));
        assertEquals("Configuration entry", ConfigurationModel.class, componentMap.get("configuration"));
    }
}
