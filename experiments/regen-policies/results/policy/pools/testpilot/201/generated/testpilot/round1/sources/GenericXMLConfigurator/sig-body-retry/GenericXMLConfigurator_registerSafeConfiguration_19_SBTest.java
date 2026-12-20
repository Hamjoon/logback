package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranConstants;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 */
public class GenericXMLConfigurator_registerSafeConfiguration_19_SBTest {

    @Test
    public void testRegisterSafeConfiguration() {
        // Arrange: create a concrete instance of the abstract configurator
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // no additional behaviour needed for this test
        };
        ContextBase context = new ContextBase();
        configurator.setContext(context);

        // Create a mock Model instance
        Model mockModel = Mockito.mock(Model.class);

        // Act: register the mock model as a safe configuration
        configurator.registerSafeConfiguration(mockModel);

        // Assert: the model is stored in the context under the expected key
        Object stored = context.getObject(JoranConstants.SAFE_JORAN_CONFIGURATION);
        assertSame(
                "The model stored in the context should be the same instance that was registered",
                mockModel,
                stored);
    }
}
