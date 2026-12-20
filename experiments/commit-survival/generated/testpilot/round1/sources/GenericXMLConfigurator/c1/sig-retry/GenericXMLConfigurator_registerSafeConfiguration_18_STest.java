package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranConstants;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_registerSafeConfiguration_18_STest {

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a real Context and a concrete configurator instance
        Context context = new ContextBase();
        // GenericXMLConfigurator is abstract; use its concrete subclass JoranConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Create a simple Model instance (the concrete class has a public no‑arg ctor)
        Model model = new Model();

        // Act: register the model as a safe configuration
        configurator.registerSafeConfiguration(model);

        // Assert: the model must be stored in the context under the safe‑configuration key
        Object stored = context.getObject(JoranConstants.SAFE_JORAN_CONFIGURATION_KEY);
        assertSame(
                "The model stored in the context should be the same instance that was registered",
                model,
                stored
        );

        // Also verify that no error status was added during the registration
        assertEquals("No error should have been reported", 0, context.getStatusManager().getCount());
    }
}
