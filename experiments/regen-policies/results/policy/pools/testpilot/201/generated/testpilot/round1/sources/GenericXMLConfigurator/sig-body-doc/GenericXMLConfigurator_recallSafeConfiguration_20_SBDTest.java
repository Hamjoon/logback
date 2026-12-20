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
        // Arrange: create a configurator with a fresh context
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        ContextBase context = new ContextBase();
        configurator.setContext(context);

        // Act & Assert 1: when no safe configuration has been stored, the method should return null
        assertNull("Expected null when no safe configuration is present",
                configurator.recallSafeConfiguration());

        // Arrange 2: store a mock Model as the safe configuration
        Model safeModel = Mockito.mock(Model.class);
        // The key is defined in GenericXMLConfigurator as SAFE_JORAN_CONFIGURATION
        context.putObject(GenericXMLConfigurator.SAFE_JORAN_CONFIGURATION, safeModel);

        // Act & Assert 2: the stored model should be returned
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model should be the same instance that was stored",
                safeModel, recalled);
    }
}
