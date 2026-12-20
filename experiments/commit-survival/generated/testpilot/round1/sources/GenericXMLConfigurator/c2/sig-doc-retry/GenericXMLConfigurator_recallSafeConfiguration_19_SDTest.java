package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link GenericXMLConfigurator}
     * that simply exposes the protected {@code setSafeConfiguration} method for the test.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        public void configure(Model model) {
            // No‑op – the test does not need any real configuration logic.
        }

        /** Exposes the protected setter so the test can set a safe configuration. */
        public void setSafeConfigurationPublic(Model model) {
            super.setSafeConfiguration(model);
        }
    }

    @Test
    public void testRecallSafeConfiguration() {
        // 1. Create a concrete configurator instance.
        TestConfigurator configurator = new TestConfigurator();

        // 2. When no safe configuration has been set, the method must return null.
        assertNull("Safe configuration should be null before it is set",
                configurator.recallSafeConfiguration());

        // 3. Set a mock Model as the safe configuration.
        Model safeModel = Mockito.mock(Model.class);
        configurator.setSafeConfigurationPublic(safeModel);

        // 4. The recalled model must be the exact same instance that was set.
        Model recalled = configurator.recallSafeConfiguration();
        assertSame("The recalled model must be the same instance that was set as safe configuration",
                safeModel, recalled);

        // 5. Subsequent calls must keep returning the same instance.
        assertSame("Subsequent recall should return the same safe model instance",
                safeModel, configurator.recallSafeConfiguration());
    }
}
