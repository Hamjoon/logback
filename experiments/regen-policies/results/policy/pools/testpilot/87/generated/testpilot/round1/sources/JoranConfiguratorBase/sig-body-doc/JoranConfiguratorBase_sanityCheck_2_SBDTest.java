package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_sanityCheck_2_SBDTest {

    /**
     * A thin subclass that overrides {@code performCheck} so we can capture the
     * {@link SanityChecker} instance that {@code sanityCheck} creates.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
        protected void performCheck(SanityChecker checker, Model model) {
            this.capturedChecker = checker;
            this.capturedModel = model;
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create the test configurator and a mock model
        TestConfigurator configurator = new TestConfigurator();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the protected sanityCheck method
        configurator.sanityCheck(mockModel);

        // Assert: verify that performCheck was called with the expected checker
        assertNotNull("performCheck should have been invoked", configurator.capturedChecker);
        assertTrue("Checker should be an instance of AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        // Also ensure the same model instance was passed through
        assertSame("The model passed to performCheck should be the one supplied to sanityCheck",
                mockModel, configurator.capturedModel);
    }
}
