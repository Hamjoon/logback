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
public class GenericXMLConfigurator_recallSafeConfiguration_20_SBDTest {

    /**
     * Retrieves the value of the {@code SAFE_JORAN_CONFIGURATION} field from {@link GenericXMLConfigurator}
     * using reflection. The field is package‑private in the current version, therefore it cannot be
     * accessed directly from the test.
     *
     * @return the key used by {@code GenericXMLConfigurator} to store a safe configuration in the context
     * @throws RuntimeException if the field cannot be accessed
     */
    private static String getSafeJoranConfigurationKey() {
        try {
            Field field = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
            field.setAccessible(true);
            return (String) field.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access SAFE_JORAN_CONFIGURATION field", e);
        }
    }

    @Test
    public void testRecallSafeConfiguration() {
        // ------------------------------------------------------------
        // Arrange: create a context and a (real‑method) configurator bound to it
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // GenericXMLConfigurator is abstract in this code base, therefore we use a
        // Mockito mock that delegates to real methods (CALLS_REAL_METHODS). This
        // gives us a usable instance without having to implement the abstract
        // methods ourselves.
        GenericXMLConfigurator configurator = Mockito.mock(
                GenericXMLConfigurator.class,
                Mockito.CALLS_REAL_METHODS);

        configurator.setContext(context);

        // ------------------------------------------------------------
        // Act & Assert: when nothing has been stored, the method should return null
        // ------------------------------------------------------------
        assertNull("Expected null when no safe configuration is present",
                configurator.recallSafeConfiguration());

        // ------------------------------------------------------------
        // Arrange: store a mock Model under the safe‑configuration key
        // ------------------------------------------------------------
        Model expectedModel = Mockito.mock(Model.class);
        String safeKey = getSafeJoranConfigurationKey();
        context.putObject(safeKey, expectedModel);

        // ------------------------------------------------------------
        // Act: retrieve the stored model
        // ------------------------------------------------------------
        Model actualModel = configurator.recallSafeConfiguration();

        // ------------------------------------------------------------
        // Assert: the retrieved model must be the same instance that was stored
        // ------------------------------------------------------------
        assertSame("The recalled model should be the same instance that was stored",
                expectedModel, actualModel);
    }
}
