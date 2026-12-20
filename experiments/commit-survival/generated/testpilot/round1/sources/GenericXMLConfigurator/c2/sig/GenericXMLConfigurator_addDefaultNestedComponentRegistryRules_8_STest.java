package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_STest {

    /**
     * Verify that {@link GenericXMLConfigurator#addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)}
     * registers the expected default component classes (e.g. for {@code configuration} and {@code appender}).
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules() throws Exception {
        // Arrange – create a fresh registry and a configurator that can expose the protected method.
        final DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // expose the protected method for the test
            void exposeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry r) {
                addDefaultNestedComponentRegistryRules(r);
            }
        };

        // Act – add the default rules.
        configurator.exposeAddDefaultNestedComponentRegistryRules(registry);

        // Assert – the registry must contain mappings for well‑known element paths.
        // 1. configuration
        ElementPath configurationPath = new ElementPath();
        configurationPath.add("configuration");
        Class<?> configurationClass = registry.getComponentClass(configurationPath);
        assertNotNull("configuration path should be registered", configurationClass);
        assertTrue("registered class for configuration must be a Model subclass",
                Model.class.isAssignableFrom(configurationClass));

        // 2. appender
        ElementPath appenderPath = new ElementPath();
        appenderPath.add("appender");
        Class<?> appenderClass = registry.getComponentClass(appenderPath);
        assertNotNull("appender path should be registered", appenderClass);
        assertTrue("registered class for appender must be a Model subclass",
                Model.class.isAssignableFrom(appenderClass));

        // 3. a path that is not registered should return null
        ElementPath unknownPath = new ElementPath();
        unknownPath.add("nonexistent");
        assertNull("unknown path must not be registered", registry.getComponentClass(unknownPath));
    }
}
