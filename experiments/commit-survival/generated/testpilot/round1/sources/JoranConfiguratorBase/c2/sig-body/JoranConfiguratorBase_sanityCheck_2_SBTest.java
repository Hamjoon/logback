package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test uses a concrete subclass that overrides {@code performCheck} to capture the
 * {@link SanityChecker} instance and the {@link Model} passed to it.
 */
public class JoranConfiguratorBase_sanityCheck_2_SBTest {

    /**
     * Concrete subclass exposing {@code sanityCheck} and intercepting {@code performCheck}.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
        protected void performCheck(SanityChecker checker, Model model) {
            // Capture arguments for verification
            this.capturedChecker = checker;
            this.capturedModel = model;
        }

        /** Expose the protected method for the test. */
        void invokeSanityCheck(Model model) {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a mock Model and the test configurator
        Model mockModel = Mockito.mock(Model.class);
        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the protected sanityCheck method
        configurator.invokeSanityCheck(mockModel);

        // Assert: performCheck should have been called exactly once
        assertNotNull("performCheck should have been invoked", configurator.capturedChecker);
        assertNotNull("performCheck should have received the model", configurator.capturedModel);

        // The checker must be an instance of AppenderWithinAppenderSanityChecker
        assertTrue("Checker should be an AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);

        // The model passed to performCheck must be the same instance we supplied
        assertSame("Model passed to performCheck must be the original model", mockModel, configurator.capturedModel);
    }
}
