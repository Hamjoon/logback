package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_8_STest {

    /**
     * Verify that {@link GenericXMLConfigurator#addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry)}
     * registers the expected default component rules (e.g. {@code appender} and {@code appender-ref}).
     */
    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange – a fresh registry and a configurator that can expose the protected method.
        final DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // expose the protected method for the test
            void exposeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry r) {
                addDefaultNestedComponentRegistryRules(r);
            }
        };

        // Act – add the default rules.
        configurator.exposeAddDefaultNestedComponentRegistryRules(registry);

        // Assert – the registry must contain entries for the two standard elements.
        Class<?> appenderClass = registry.getComponentClass(new ElementPath(CoreConstants.APPENDER_ELEMENT));
        assertNotNull("The 'appender' element should be registered in the registry", appenderClass);
        assertTrue("The registered class for 'appender' should be a Model subclass",
                Model.class.isAssignableFrom(appenderClass));

        Class<?> appenderRefClass = registry.getComponentClass(
                new ElementPath(CoreConstants.APPENDER_REF_ELEMENT));
        assertNotNull("The 'appender-ref' element should be registered in the registry", appenderRefClass);
        assertTrue("The registered class for 'appender-ref' should be a Model subclass",
                Model.class.isAssignableFrom(appenderRefClass));
    }
}
