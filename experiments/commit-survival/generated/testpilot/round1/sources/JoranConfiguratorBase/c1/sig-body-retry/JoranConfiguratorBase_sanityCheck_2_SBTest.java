package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_sanityCheck_2_SBTest {

    /**
     * A concrete subclass of {@link JoranConfiguratorBase} that overrides {@code performCheck}
     * so we can capture the arguments passed by {@code sanityCheck}.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase {
        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
        protected void performCheck(SanityChecker checker, Model model) {
            this.capturedChecker = checker;
            this.capturedModel = model;
        }

        // The following methods are abstract in JoranConfiguratorBase.
        // For the purpose of this test they can be no‑ops.
        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // no‑op
        }

        @Override
        protected void addInstanceRule(ElementSelector selector, Action action) {
            // no‑op
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a mock Model and the test configurator.
        Model mockModel = Mockito.mock(Model.class);
        TestJoranConfigurator configurator = new TestJoranConfigurator();

        // Act: invoke the protected sanityCheck method (package‑private access is allowed).
        configurator.sanityCheck(mockModel);

        // Assert: the configurator should have called performCheck with the expected checker
        // and the exact model instance we supplied.
        assertNotNull("performCheck should have been called", configurator.capturedChecker);
        assertTrue("Checker should be an instance of AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("Model passed to performCheck should be the same as the one supplied",
                mockModel, configurator.capturedModel);
    }
}
