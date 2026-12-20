package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_SBTest {

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a configurator with a fresh context
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // 1. When no safe configuration has been stored, the method should return null
        assertNull("Expected null when no safe configuration is present",
                configurator.recallSafeConfiguration());

        // 2. Store a mock Model in the context under the expected key
        Model mockModel = Mockito.mock(Model.class);
        context.putObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION, mockModel);

        // Act: retrieve the stored model
        Model recalled = configurator.recallSafeConfiguration();

        // Assert: the recalled model should be the same instance that was stored
        assertSame("The recalled model should be the same instance that was stored",
                mockModel, recalled);
    }
}
