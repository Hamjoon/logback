package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_registerSafeConfiguration_18_STest {

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a real Context and a simple Model instance
        Context context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        Model model = new Model(); // empty model is sufficient for this test

        // Act: register the model as a safe configuration
        configurator.registerSafeConfiguration(model);

        // Assert: the model should be stored in the context under the SAFE_CONFIGURATION key
        Object stored = context.getObject(CoreConstants.SAFE_CONFIGURATION);
        assertNotNull("Safe configuration should be stored in the context", stored);
        assertSame("Stored safe configuration must be the same instance that was registered",
                model, stored);
    }
}
