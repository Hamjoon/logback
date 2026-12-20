package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_SBTest {

    /**
     * A minimal concrete subclass of {@link GenericXMLConfigurator} so that we can
     * instantiate it in the test. The only abstract method required by the
     * {@link Configurator} contract is {@code configure(Context)} which is not
     * needed for the behaviour under test, so we provide a no‑op implementation.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        public void configure(Context context) {
            // No‑op – not required for recallSafeConfiguration()
        }
    }

    @Test
    public void testRecallSafeConfiguration() throws Exception {
        // Arrange: create a configurator with a fresh context
        ContextBase context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);

        // 1. When no safe configuration has been stored, the method should return null
        assertNull("Expected null when no safe configuration is present",
                configurator.recallSafeConfiguration());

        // 2. Store a mock Model in the context under the expected key.
        // The key is a private static constant, so we obtain it via reflection.
        Field keyField = GenericXMLConfigurator.class.getDeclaredField("SAFE_JORAN_CONFIGURATION");
        keyField.setAccessible(true);
        String safeKey = (String) keyField.get(null);

        Model mockModel = Mockito.mock(Model.class);
        context.putObject(safeKey, mockModel);

        // Act: retrieve the stored model
        Model recalled = configurator.recallSafeConfiguration();

        // Assert: the recalled model should be the same instance that was stored
        assertSame("The recalled model should be the same instance that was stored",
                mockModel, recalled);
    }
}
