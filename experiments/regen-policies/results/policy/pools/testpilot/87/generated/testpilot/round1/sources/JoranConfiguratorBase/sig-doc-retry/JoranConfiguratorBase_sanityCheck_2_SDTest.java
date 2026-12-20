package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Test that {@link JoranConfiguratorBase#sanityCheck(Model)} correctly delegates
 * to the {@link SanityChecker}s returned by {@code getSanityCheckers()}.
 */
public class JoranConfiguratorBase_sanityCheck_2_SDTest {

    /**
     * A minimal concrete subclass of {@link JoranConfiguratorBase} that simply
     * exposes the protected {@code sanityCheck(Model)} method for the test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void invokeSanityCheck(Model model) {
            // call the protected method defined in the superclass
            sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: a mock model and a mock sanity checker
        Model mockModel = Mockito.mock(Model.class);
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);

        // Create a configurator instance and spy on it so we can stub
        // the getSanityCheckers() method to return our mock checker.
        TestConfigurator realConfigurator = new TestConfigurator();
        TestConfigurator configurator = Mockito.spy(realConfigurator);

        // Stub the protected method to return a list containing the mock checker
        Mockito.doReturn(Collections.singletonList(mockChecker))
               .when(configurator)
               .getSanityCheckers();

        // Act: invoke the sanity check
        configurator.invokeSanityCheck(mockModel);

        // Assert: the mock checker should have been called exactly once with the model
        Mockito.verify(mockChecker, Mockito.times(1)).check(mockModel);
    }
}
