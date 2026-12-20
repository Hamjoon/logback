package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.JoranConfigurator;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_registerSafeConfiguration_18_STest {

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a real Context and a simple Model instance
        Context context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass
        configurator.setContext(context);

        Model model = new Model(); // empty model is sufficient for this test

        // Act: register the model as a safe configuration
        configurator.registerSafeConfiguration(model);

        // Assert: the model should be stored in the context under the SAFE_CONFIGURATION key
        // The constant is not present in CoreConstants, so we use the literal key.
        Object stored = context.getObject("SAFE_CONFIGURATION");
        assertNotNull("Safe configuration should be stored in the context", stored);
        assertSame("Stored safe configuration must be the same instance that was registered",
                model, stored);
    }
}
