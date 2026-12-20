package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_sanityCheck_2_SBTest {

    /**
     * Concrete subclass of {@link JoranConfiguratorBase} that overrides the
     * {@code performSanityCheck} method so we can capture the arguments passed by
     * {@code sanityCheck}.  The abstract methods required by the base class are
     * implemented as no‑ops because they are irrelevant for this test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
        protected void performSanityCheck(SanityChecker checker, Model topModel) {
            this.capturedChecker = checker;
            this.capturedModel = topModel;
        }

        @Override
        protected void addInstanceRules(RuleStore rs) {
            // no‑op for test
        }

        @Override
        protected void addImplicitRules(RuleStore rs) {
            // no‑op for test
        }

        /** Exposes the protected {@code sanityCheck} method for the test. */
        void invokeSanityCheck(Model model) {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a configurator and a mock model
        TestConfigurator configurator = new TestConfigurator();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the protected sanityCheck method via the public wrapper
        configurator.invokeSanityCheck(mockModel);

        // Assert: the overridden performSanityCheck should have been called with the
        // correct sanity checker instance and the exact model we supplied.
        assertNotNull("performSanityCheck should have been called", configurator.capturedChecker);
        assertTrue("Checker should be an AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("Model passed to performSanityCheck should be the same as the one supplied",
                mockModel, configurator.capturedModel);
    }
}
