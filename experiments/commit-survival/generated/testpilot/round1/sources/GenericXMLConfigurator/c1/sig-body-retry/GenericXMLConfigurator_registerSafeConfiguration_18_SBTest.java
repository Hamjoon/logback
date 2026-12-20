package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 *
 * The original test failed because {@code GenericXMLConfigurator} is abstract and the
 * constant {@code SAFE_JORAN_CONFIGURATION} is not public.  This version creates a
 * Mockito mock of the abstract class (with real‑method calls) and accesses the
 * constant via reflection.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SBTest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange: create a configurator mock that calls real methods
        GenericXMLConfigurator configurator = Mockito.mock(
                GenericXMLConfigurator.class,
                Mockito.CALLS_REAL_METHODS);

        // Provide a real Context implementation
        Context context = new ContextBase();
        configurator.setContext(context);

        // Create a mock Model instance to be stored
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Retrieve the key used by GenericXMLConfigurator via reflection
        Field keyField = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
        keyField.setAccessible(true);
        String safeConfigKey = (String) keyField.get(null);

        // Assert: the model should be stored in the context under the expected key
        Object stored = context.getObject(safeConfigKey);
        assertNotNull("The safe configuration should be stored in the context", stored);
        assertSame("The stored configuration must be the same instance that was registered",
                mockModel, stored);
    }
}
