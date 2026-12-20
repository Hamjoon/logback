package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link JoranConfiguratorBase}.
 * The test installs a mock {@link SanityChecker} and verifies that it is invoked exactly
 * once with the supplied model.
 */
public class JoranConfiguratorBase_sanityCheck_2_SDTest {

    /**
     * A thin concrete subclass that exposes the protected {@code sanityCheck} method
     * as a public method for testing purposes.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // expose the protected method
        public void callSanityCheck(Model model) {
            super.sanityCheck(model);
        }

        // expose the protected addSanityChecker method (it is already public in the real class,
        // but we keep a delegating method for clarity)
        public void registerSanityChecker(SanityChecker checker) {
            super.addSanityChecker(checker);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange ------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();

        // Create a mock sanity checker that will record its invocation
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);
        configurator.registerSanityChecker(mockChecker);

        // Use a minimal concrete Model instance – an anonymous subclass is sufficient
        Model dummyModel = new Model() {
            // No additional behaviour required for this test
        };

        // Act ----------------------------------------------------------------
        configurator.callSanityCheck(dummyModel);

        // Assert -------------------------------------------------------------
        // Verify that the mock sanity checker was called exactly once with the same model
        Mockito.verify(mockChecker, Mockito.times(1)).check(Mockito.same(dummyModel));

        // Also verify that no other interactions occurred
        Mockito.verifyNoMoreInteractions(mockChecker);
    }
}
