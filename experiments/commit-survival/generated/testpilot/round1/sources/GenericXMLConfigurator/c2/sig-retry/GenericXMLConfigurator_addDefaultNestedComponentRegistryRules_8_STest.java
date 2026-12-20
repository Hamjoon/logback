package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Test that {@link GenericXMLConfigurator#addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)}
 * registers the expected default component classes (e.g. for {@code configuration} and {@code appender}).
 */
public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_STest {

    /**
     * Concrete subclass that makes the protected method {@code addDefaultNestedComponentRegistryRules}
     * accessible for the test and satisfies the abstract contract of {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        /** No‑op implementation – the test does not need any implicit rule handling. */
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter implicitRuleSupplier) {
            // intentionally left blank
        }

        /** Exposes the protected method for the unit test. */
        public void exposeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    @Test
    public void testAddDefaultNestedComponentRegistryRules() throws Exception {
        // Arrange – a fresh registry and a configurator that can expose the protected method.
        final DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        final TestConfigurator configurator = new TestConfigurator();

        // Act – add the default rules.
        configurator.exposeAddDefaultNestedComponentRegistryRules(registry);

        // Assert – the registry must contain mappings for well‑known element paths.

        // 1. configuration
        ElementPath configurationPath = new ElementPath("configuration");
        Class<?> configurationClass = registry.getComponentClass(configurationPath);
        assertNotNull("configuration path should be registered", configurationClass);
        assertTrue("registered class for configuration must be a Model subclass",
                Model.class.isAssignableFrom(configurationClass));

        // 2. appender
        ElementPath appenderPath = new ElementPath("appender");
        Class<?> appenderClass = registry.getComponentClass(appenderPath);
        assertNotNull("appender path should be registered", appenderClass);
        assertTrue("registered class for appender must be a Model subclass",
                Model.class.isAssignableFrom(appenderClass));

        // 3. a path that is not registered should return null
        ElementPath unknownPath = new ElementPath("nonexistent");
        assertNull("unknown path must not be registered", registry.getComponentClass(unknownPath));
    }
}
