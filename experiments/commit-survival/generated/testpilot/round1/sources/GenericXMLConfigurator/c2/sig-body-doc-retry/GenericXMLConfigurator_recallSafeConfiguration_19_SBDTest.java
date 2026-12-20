package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_19_SBDTest {

    /**
     * Retrieves the value of the {@code SAFE_JORAN_CONFIGURATION} constant from {@link GenericXMLConfigurator}
     * using reflection. The constant is package‑private in the original source, therefore it cannot be
     * accessed directly from the test code.
     */
    private static String getSafeConfigKey() throws Exception {
        Field f = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
        f.setAccessible(true);
        return (String) f.get(null);
    }

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // Arrange: create a configurator (mocked abstract class) with a real ContextBase
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = Mockito.mock(GenericXMLConfigurator.class, Mockito.CALLS_REAL_METHODS);
        configurator.setContext(context);

        // Obtain the key used by GenericXMLConfigurator to store the safe configuration
        String safeKey = getSafeConfigKey();

        // Create a mock Model and store it as the safe configuration in the context
        Model safeModel = Mockito.mock(Model.class);
        context.putObject(safeKey, safeModel);

        // Act: recall the safe configuration
        Model recalled = configurator.recallSafeConfiguration();

        // Assert: the recalled model is the same instance we stored
        assertSame("The recalled model should be the one stored in the context", safeModel, recalled);

        // Now remove the safe configuration and verify that recall returns null
        context.removeObject(safeKey);
        Model afterRemoval = configurator.recallSafeConfiguration();
        assertNull("When no safe configuration is stored, recallSafeConfiguration should return null", afterRemoval);
    }
}
