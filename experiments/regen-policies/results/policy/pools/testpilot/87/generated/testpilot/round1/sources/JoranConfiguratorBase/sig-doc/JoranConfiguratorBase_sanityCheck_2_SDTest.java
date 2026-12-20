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

    @Test
    public void testSanityCheck() {
        // Arrange: a mock model and a mock sanity checker
        Model mockModel = Mockito.mock(Model.class);
        SanityChecker mockChecker = Mockito.mock(SanityChecker.class);

        // Create a configurator that returns our mock checker via getSanityCheckers()
        class TestConfigurator extends JoranConfiguratorBase {
            private final List<SanityChecker> checkers;

            TestConfigurator(List<SanityChecker> checkers) {
                this.checkers = checkers;
            }

            @Override
            protected List<SanityChecker> getSanityCheckers() {
                return checkers;
            }

            // Expose the protected method for the test
            void invokeSanityCheck(Model model) {
                sanityCheck(model);
            }
        }

        TestConfigurator configurator = new TestConfigurator(Collections.singletonList(mockChecker));

        // Act: invoke the sanity check
        configurator.invokeSanityCheck(mockModel);

        // Assert: the mock checker should have been called exactly once with the model
        Mockito.verify(mockChecker, Mockito.times(1)).check(mockModel);
    }
}
