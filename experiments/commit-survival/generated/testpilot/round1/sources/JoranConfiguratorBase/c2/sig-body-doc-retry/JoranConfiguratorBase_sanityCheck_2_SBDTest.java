package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_sanityCheck_2_SBDTest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that records the arguments
     * passed to the sanity‑check hook method.  The hook method name differs between Logback
     * versions (it is {@code performCheck} in older releases and {@code performSanityCheck}
     * in newer ones).  To stay compatible with both, we implement *both* signatures – the
     * one that matches the abstract method in the current version will satisfy the compiler,
     * while the other is simply ignored.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        SanityChecker capturedChecker;
        Model capturedModel;

        // Newer Logback versions use this name.
        protected void performSanityCheck(SanityChecker checker, Model model) {
            this.capturedChecker = checker;
            this.capturedModel = model;
        }

        // Older Logback versions use this name.
        protected void performCheck(SanityChecker checker, Model model) {
            this.capturedChecker = checker;
            this.capturedModel = model;
        }

        // Abstract methods required by JoranConfiguratorBase – not needed for this test.
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void addImplicitRules(RuleStore rs) {
            // no‑op
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create the test configurator and a mock model.
        TestConfigurator configurator = new TestConfigurator();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the protected sanityCheck method.
        configurator.sanityCheck(mockModel);

        // Assert: verify that the hook method was called with the expected checker and model.
        assertNotNull("SanityChecker should have been captured", configurator.capturedChecker);
        assertTrue("Checker should be an instance of AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("The model passed to sanityCheck should be forwarded unchanged",
                mockModel, configurator.capturedModel);
    }
}
