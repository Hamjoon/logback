package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 *
 * The original test failed because {@code GenericXMLConfigurator} is abstract and the
 * {@code SAFE_JORAN_CONFIGURATION} constant is private.  This fixed version
 * <ul>
 *   <li>creates a mock of the abstract class that calls real methods (so the
 *       implementation of {@code recallSafeConfiguration()} is exercised),</li>
 *   <li>uses reflection to obtain the private constant key, and</li>
 *   <li>stores/removes the model via the {@code Context} using that key.</li>
 * </ul>
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_SBTest {

    /**
     * Retrieves the value of the private static constant {@code SAFE_JORAN_CONFIGURATION}
     * from {@link GenericXMLConfigurator} using reflection.
     */
    private static String getSafeJoranConfigurationKey() throws Exception {
        Field field = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
        field.setAccessible(true);
        return (String) field.get(null);
    }

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // Arrange ------------------------------------------------------------
        // a real Context instance
        ContextBase context = new ContextBase();

        // a mock of the abstract configurator that delegates to real methods
        GenericXMLConfigurator configurator = Mockito.mock(GenericXMLConfigurator.class,
                                                            Mockito.CALLS_REAL_METHODS);
        configurator.setContext(context);

        // obtain the private key used by GenericXMLConfigurator
        String safeKey = getSafeJoranConfigurationKey();

        // store a mock Model under that key
        Model storedModel = Mockito.mock(Model.class);
        context.putObject(safeKey, storedModel);

        // Act & Assert --------------------------------------------------------
        // recall should return the same instance that was stored
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model should be the same instance that was stored",
                   storedModel, recalled);

        // remove the entry and verify that recall now returns null
        context.removeObject(safeKey);
        Model afterRemoval = configurator.recallSafeConfiguration();
        assertNull("When no safe configuration is present, recallSafeConfiguration should return null",
                   afterRemoval);
    }
}
