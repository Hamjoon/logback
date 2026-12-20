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
     * passed to {@code performCheck}. The abstract methods required by the base class are
     * implemented as no‑ops because they are irrelevant for this test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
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

        // Assert: verify that performCheck was called with the expected checker and model.
        assertNotNull("SanityChecker should have been captured", configurator.capturedChecker);
        assertTrue("Checker should be an instance of AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("The model passed to sanityCheck should be forwarded unchanged",
                mockModel, configurator.capturedModel);
    }
}
