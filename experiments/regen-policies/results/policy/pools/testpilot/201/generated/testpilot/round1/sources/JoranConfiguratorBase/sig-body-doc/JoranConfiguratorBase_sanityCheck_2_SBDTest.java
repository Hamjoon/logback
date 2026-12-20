package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test verifies that the method delegates to {@code performCheck} with an
 * {@link AppenderWithinAppenderSanityChecker} instance and the supplied model.
 */
public class JoranConfiguratorBase_sanityCheck_2_SBDTest {

    /**
     * A concrete subclass that records the arguments passed to {@code performCheck}.
     */
    private static class TestableJoranConfigurator extends JoranConfiguratorBase {
        SanityChecker receivedChecker;
        Model receivedModel;

        @Override
        protected void performCheck(SanityChecker checker, Model model) {
            this.receivedChecker = checker;
            this.receivedModel = model;
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a testable configurator and a mock model
        TestableJoranConfigurator configurator = new TestableJoranConfigurator();
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the protected sanityCheck method (package‑private access is allowed)
        configurator.sanityCheck(mockModel);

        // Assert: performCheck must have been called with the correct checker and model
        assertNotNull("performCheck should have been called", configurator.receivedChecker);
        assertTrue("Checker should be an AppenderWithinAppenderSanityChecker",
                configurator.receivedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("Model passed to performCheck should be the one supplied to sanityCheck",
                mockModel, configurator.receivedModel);
    }
}
