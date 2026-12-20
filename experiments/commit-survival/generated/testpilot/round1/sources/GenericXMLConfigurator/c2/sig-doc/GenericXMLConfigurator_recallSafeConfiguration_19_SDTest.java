package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_SDTest {

    @Test
    public void testRecallSafeConfiguration() {
        // Create the configurator under test
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();

        // 1. When no safe configuration has been set, the method must return null
        assertNull("Safe configuration should be null before it is set", configurator.recallSafeConfiguration());

        // 2. Set a mock Model as the safe configuration
        Model safeModel = Mockito.mock(Model.class);
        configurator.setSafeConfiguration(safeModel);

        // 3. The recalled model must be the exact same instance that was set
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model must be the same instance that was set as safe configuration",
                safeModel, recalled);

        // 4. Subsequent calls must keep returning the same instance
        assertSame("Subsequent recall should return the same safe model instance",
                safeModel, configurator.recallSafeConfiguration());
    }
}
