package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_SBDTest {

    // The constant name used by GenericXMLConfigurator to store the safe configuration.
    // Using the literal value avoids a direct dependency on the (non‑public) field.
    private static final String SAFE_JORAN_CONFIGURATION = "SAFE_JORAN_CONFIGURATION";

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a configurator with a fresh context.
        ContextBase context = new ContextBase();

        // GenericXMLConfigurator is abstract in this version of Logback.
        // Use a Mockito mock that calls real methods for non‑abstract behaviour.
        GenericXMLConfigurator configurator =
                Mockito.mock(GenericXMLConfigurator.class, Mockito.CALLS_REAL_METHODS);
        configurator.setContext(context);

        // Act & Assert: when no safe configuration is stored, the method should return null.
        assertNull("Expected null when no safe configuration is present",
                configurator.recallSafeConfiguration());

        // Arrange: store a mock Model as the safe configuration.
        Model mockModel = Mockito.mock(Model.class);
        context.putObject(SAFE_JORAN_CONFIGURATION, mockModel);

        // Act: recall the safe configuration.
        Model recalled = configurator.recallSafeConfiguration();

        // Assert: the recalled model should be the same instance that was stored.
        assertSame("The recalled model should be the same instance that was stored",
                mockModel, recalled);
    }
}
