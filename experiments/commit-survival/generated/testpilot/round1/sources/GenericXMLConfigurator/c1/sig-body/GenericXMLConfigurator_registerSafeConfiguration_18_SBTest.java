package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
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
        // Arrange: create a configurator with a real Context implementation
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        Context context = new ContextBase();
        configurator.setContext(context);

        // Create a mock Model instance to be stored
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Assert: the model should be stored in the context under the expected key
        Object stored = context.getObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION);
        assertNotNull("The safe configuration should be stored in the context", stored);
        assertSame("The stored configuration must be the same instance that was registered",
                mockModel, stored);
    }
}
