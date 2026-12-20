package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SBTest {

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a configurator mock that calls real methods
        GenericXMLConfigurator configurator = Mockito.mock(GenericXMLConfigurator.class,
                Mockito.CALLS_REAL_METHODS);
        ContextBase context = new ContextBase();
        configurator.setContext(context);

        // Create a mock Model instance
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Assert: the model should be stored in the context under the expected key
        // The key used by GenericXMLConfigurator is "SAFE_JORAN_CONFIGURATION"
        Object stored = context.getObject("SAFE_JORAN_CONFIGURATION");
        assertNotNull("The safe configuration should be stored in the context", stored);
        assertSame("The stored configuration must be the same instance that was registered",
                mockModel, stored);
    }
}
