package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_SBDTest {

    /**
     * A minimal concrete implementation of {@link GenericXMLConfigurator} required for testing.
     * The {@code addInstanceRules} method is overridden with a no‑op implementation because
     * the test does not need any specific rule configuration.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // No rules needed for this test.
        }
    }

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a configurator with a fresh context
        GenericXMLConfigurator configurator = new TestConfigurator();
        ContextBase context = new ContextBase();
        configurator.setContext(context);

        // Act & Assert 1: when no safe configuration has been stored, the method should return null
        assertNull("Expected null when no safe configuration is present",
                configurator.recallSafeConfiguration());

        // Arrange 2: store a mock Model as the safe configuration
        Model safeModel = Mockito.mock(Model.class);
        // The key used by GenericXMLConfigurator to store the safe configuration.
        // It is defined as a static constant inside GenericXMLConfigurator, but it is not public.
        // Using the literal value avoids visibility issues.
        String safeKey = "SAFE_JORAN_CONFIGURATION";
        context.putObject(safeKey, safeModel);

        // Act & Assert 2: the stored model should be returned
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model should be the same instance that was stored",
                safeModel, recalled);
    }
}
