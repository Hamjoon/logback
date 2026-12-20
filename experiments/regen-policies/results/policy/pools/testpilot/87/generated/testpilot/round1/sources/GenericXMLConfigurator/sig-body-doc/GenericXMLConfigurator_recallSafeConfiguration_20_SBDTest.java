package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_SBDTest {

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a context and a configurator bound to it
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act & Assert: when nothing has been stored, the method should return null
        assertNull("Expected null when no safe configuration is present",
                configurator.recallSafeConfiguration());

        // Arrange: store a mock Model under the safe‑configuration key
        Model expectedModel = Mockito.mock(Model.class);
        context.putObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION, expectedModel);

        // Act: retrieve the stored model
        Model actualModel = configurator.recallSafeConfiguration();

        // Assert: the retrieved model must be the same instance that was stored
        assertSame("The recalled model should be the same instance that was stored",
                expectedModel, actualModel);
    }
}
