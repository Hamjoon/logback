package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests the protected {@code performCheck(SanityChecker, Model)} method of
 * {@link JoranConfiguratorBase}. The test uses a concrete subclass that exposes the
 * method as {@code public} and verifies that the supplied {@link SanityChecker}
 * receives exactly one {@code check(...)} call with the provided {@link Model}.
 */
public class JoranConfiguratorBase_performCheck_3_STest {

    /**
     * Concrete subclass exposing the protected {@code performCheck} method.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        /**
         * Delegates to the protected {@code performCheck} method of the superclass.
         *
         * @param sc    the sanity checker
         * @param model the model to be checked
         */
        public void performCheckPublic(SanityChecker sc, Model model) {
            // The protected method may throw a JoranException; we let it propagate as a RuntimeException
            // for the purpose of this simple unit test.
            super.performCheck(sc, model);
        }
    }

    @Test
    public void testPerformCheck() throws Exception {
        // Arrange: create a configurator, a mock sanity checker and a mock model.
        TestConfigurator configurator = new TestConfigurator();
        SanityChecker sanityChecker = Mockito.mock(SanityChecker.class);
        Model model = Mockito.mock(Model.class);

        // Act: invoke the exposed performCheck method.
        configurator.performCheckPublic(sanityChecker, model);

        // Assert: verify that the sanity checker was asked to check the model exactly once.
        verify(sanityChecker, times(1)).check(model);
    }
}
