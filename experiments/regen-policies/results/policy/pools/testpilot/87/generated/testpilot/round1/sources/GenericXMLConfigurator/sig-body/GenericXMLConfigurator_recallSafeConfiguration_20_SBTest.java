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
        // Arrange: create a real Context and a configurator that uses it
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Store a mock Model under the safe‑configuration key
        Model storedModel = Mockito.mock(Model.class);
        context.putObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION, storedModel);

        // Act & Assert: recall should return the stored model
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model should be the same instance that was stored", storedModel, recalled);

        // Remove the entry and verify that recall now returns null
        context.removeObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION);
        Model afterRemoval = configurator.recallSafeConfiguration();
        assertNull("When no safe configuration is present, recallSafeConfiguration should return null", afterRemoval);
    }
}
