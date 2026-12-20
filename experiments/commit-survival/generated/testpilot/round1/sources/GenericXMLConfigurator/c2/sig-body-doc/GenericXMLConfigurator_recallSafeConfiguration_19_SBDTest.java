package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_19_SBDTest {

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a configurator with a real ContextBase
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Create a mock Model and store it as the safe configuration
        Model safeModel = Mockito.mock(Model.class);
        context.putObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION, safeModel);

        // Act: recall the safe configuration
        Model recalled = configurator.recallSafeConfiguration();

        // Assert: the recalled model is the same instance we stored
        assertSame("The recalled model should be the one stored in the context", safeModel, recalled);

        // Now remove the safe configuration and verify that recall returns null
        context.removeObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION);
        Model afterRemoval = configurator.recallSafeConfiguration();
        assertNull("When no safe configuration is stored, recallSafeConfiguration should return null", afterRemoval);
    }
}
