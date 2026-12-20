package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_19_SBDTest {

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a real Context and a configurator bound to it
        ContextBase context = new ContextBase();

        // GenericXMLConfigurator is abstract, so we instantiate an anonymous subclass.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {};
        configurator.setContext(context);

        // Use a mock Model – the actual content is irrelevant for this test
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration point
        configurator.registerSafeConfiguration(mockModel);

        // Assert: the model is stored in the context under the expected key.
        // The key is defined in Logback as "SAFE_JORAN_CONFIGURATION".
        Object stored = context.getObject("SAFE_JORAN_CONFIGURATION");
        assertSame("The model stored in the context should be the one registered",
                mockModel, stored);
    }
}
