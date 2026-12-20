package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SBDTest {

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a configurator with a fresh context
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Create a mock Model instance to register
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Assert: the model is stored in the context under the expected key
        Object stored = context.getObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION);
        assertSame("The stored model should be the same instance that was registered",
                mockModel, stored);
    }
}
