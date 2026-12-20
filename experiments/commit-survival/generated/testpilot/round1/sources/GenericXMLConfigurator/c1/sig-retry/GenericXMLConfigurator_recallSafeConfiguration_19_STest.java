package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When a safe configuration model is stored in the {@link Context}
 *       under the key {@link CoreConstants#SAFE_JORAN_CONFIGURATION},
 *       {@code recallSafeConfiguration()} returns that exact model.</li>
 *   <li>When no safe configuration is present, the method returns {@code null}.</li>
 * </ul>
 */
public class GenericXMLConfigurator_recallSafeConfiguration_19_STest {

    @Test
    public void testRecallSafeConfiguration() {
        // -----------------------------------------------------------------
        // 1. Positive case – a safe configuration is present in the context.
        // -----------------------------------------------------------------
        // Create a mock Model that will act as the saved safe configuration.
        Model safeModel = Mockito.mock(Model.class);

        // Use a real Context implementation so we can store objects.
        Context contextWithSafe = new ContextBase();
        // Store the mock model under the well‑known key.
        contextWithSafe.putObject(CoreConstants.SAFE_JORAN_CONFIGURATION, safeModel);

        // Initialise the configurator with this context.
        // GenericXMLConfigurator is abstract, so we instantiate an anonymous subclass.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {};
        configurator.setContext(contextWithSafe);

        // The method should return the exact model we stored.
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model should be the same instance that was stored",
                safeModel, recalled);

        // -----------------------------------------------------------------
        // 2. Negative case – no safe configuration is stored.
        // -----------------------------------------------------------------
        // Create a fresh context that does NOT contain the safe configuration.
        Context contextWithoutSafe = new ContextBase();

        // Re‑use the same configurator instance (the context can be swapped).
        configurator.setContext(contextWithoutSafe);

        // The method should now return null.
        Model recalledWhenAbsent = configurator.recallSafeConfiguration();
        assertNull("When no safe configuration is present, recallSafeConfiguration should return null",
                recalledWhenAbsent);
    }
}
