package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.ModelProcessor;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test verifies that the method delegates to {@code performCheck} with an
 * {@link AppenderWithinAppenderSanityChecker} instance and the supplied model.
 */
public class JoranConfiguratorBase_sanityCheck_2_SBTest {

    /**
     * Concrete subclass that exposes {@code sanityCheck} and captures the arguments
     * passed to {@code performCheck}.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        private SanityChecker capturedChecker;
        private Model capturedModel;

        /** Expose the protected method for the test. */
        void invokeSanityCheck(Model model) {
            super.sanityCheck(model);
        }

        /** Capture the arguments instead of performing the real check. */
        @Override
        protected void performCheck(SanityChecker checker, Model model) {
            this.capturedChecker = checker;
            this.capturedModel = model;
        }

        /** Required abstract method – provide a processor with the required constructor arguments. */
        @Override
        protected ModelProcessor getModelProcessor(Context context, ModelInterpretationContext mic) {
            return new DefaultProcessor(context, mic);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a mock model and the test configurator.
        Model mockModel = Mockito.mock(Model.class);
        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the protected sanityCheck method.
        configurator.invokeSanityCheck(mockModel);

        // Assert: performCheck was called with the correct checker and model.
        assertNotNull("Checker should have been captured", configurator.capturedChecker);
        assertThat("Checker should be an AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker, instanceOf(AppenderWithinAppenderSanityChecker.class));
        assertSame("Model passed to performCheck should be the same as the one supplied",
                mockModel, configurator.capturedModel);
    }
}
