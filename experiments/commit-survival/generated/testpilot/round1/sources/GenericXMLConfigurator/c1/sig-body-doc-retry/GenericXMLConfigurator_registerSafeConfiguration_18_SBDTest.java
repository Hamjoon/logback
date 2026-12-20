package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SBDTest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // Arrange: create a configurator with a real Context and a mock Model
        ContextBase context = new ContextBase();

        // GenericXMLConfigurator is abstract – use a mock that calls real methods
        GenericXMLConfigurator configurator = Mockito.mock(GenericXMLConfigurator.class, Mockito.CALLS_REAL_METHODS);
        configurator.setContext(context);

        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Retrieve the key used by GenericXMLConfigurator to store the safe configuration.
        // The field is package‑private, so we obtain it via reflection.
        Field keyField = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
        keyField.setAccessible(true);
        String safeConfigKey = (String) keyField.get(null);

        // Assert: the model is stored in the context under the expected key
        Object stored = context.getObject(safeConfigKey);
        assertSame(
                "The model stored in the context should be the same instance that was registered",
                mockModel,
                stored
        );
    }
}
