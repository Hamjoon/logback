package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_19_SBTest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange: create a configurator mock that calls real methods
        GenericXMLConfigurator configurator = Mockito.mock(GenericXMLConfigurator.class,
                Mockito.CALLS_REAL_METHODS);
        Context context = new ContextBase();
        configurator.setContext(context);

        // Create a mock Model to be registered
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Retrieve the key used by GenericXMLConfigurator for the safe configuration
        Field keyField = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
        keyField.setAccessible(true);
        String safeKey = (String) keyField.get(null);

        // Assert: the model is stored in the context under the expected key
        Object stored = context.getObject(safeKey);
        assertNotNull("The safe configuration should be stored in the context", stored);
        assertSame("The stored configuration must be the same instance that was registered",
                mockModel, stored);
    }
}
