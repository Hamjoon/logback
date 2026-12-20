package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_SBDTest {

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a configurator with a fresh context
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act & Assert: when no safe configuration is stored, the method should return null
        assertNull("Expected null when no safe configuration is present", configurator.recallSafeConfiguration());

        // Arrange: store a mock Model as the safe configuration
        Model mockModel = Mockito.mock(Model.class);
        context.putObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION, mockModel);

        // Act: recall the safe configuration
        Model recalled = configurator.recallSafeConfiguration();

        // Assert: the recalled model should be the same instance that was stored
        assertSame("The recalled model should be the same instance that was stored", mockModel, recalled);
    }
}
