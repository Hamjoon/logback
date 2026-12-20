package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_sanityCheck_2_SBDTest {

    /**
     * A thin subclass that exposes the protected {@code sanityCheck} method and
     * intercepts the call to {@code performCheck}. This allows us to verify that
     * {@code sanityCheck} creates an {@link AppenderWithinAppenderSanityChecker}
     * and forwards the supplied {@link Model} to {@code performCheck}.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase {

        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
        protected void performCheck(SanityChecker checker, Model topModel) {
            // Capture the arguments for later assertions instead of executing the real check.
            this.capturedChecker = checker;
            this.capturedModel = topModel;
        }

        /** Expose the protected method for the test. */
        void invokeSanityCheck(Model model) {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create the test configurator and a mock model.
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the protected sanityCheck method.
        configurator.invokeSanityCheck(mockModel);

        // Assert: performCheck must have been called with the correct checker type
        // and the exact model instance we supplied.
        assertNotNull("performCheck should have been called", configurator.capturedChecker);
        assertTrue("Checker should be an instance of AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("The model passed to performCheck must be the one supplied to sanityCheck",
                mockModel, configurator.capturedModel);
    }
}
