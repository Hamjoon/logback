package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code performCheck(SanityChecker, Model)} method of
 * {@link JoranConfiguratorBase}. The test uses a concrete subclass that exposes the
 * method as {@code public} and verifies that the supplied {@link SanityChecker}
 * receives exactly one {@code check(...)} call with the provided {@link Model}.
 */
public class JoranConfiguratorBase_performCheck_3_STest {

    /**
     * Simple concrete subclass that makes {@code performCheck} accessible for testing.
     */
    private static class TestableJoranConfigurator extends JoranConfiguratorBase {
        // expose the protected method
        public void callPerformCheck(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }
    }

    @Test
    public void testPerformCheck() {
        // Arrange: create mocks for SanityChecker and Model
        SanityChecker mockChecker = mock(SanityChecker.class);
        Model mockModel = mock(Model.class);

        TestableJoranConfigurator configurator = new TestableJoranConfigurator();

        // Act: invoke the method under test
        configurator.callPerformCheck(mockChecker, mockModel);

        // Assert: verify that the checker was called exactly once with the model
        verify(mockChecker, times(1)).check(mockModel);
        verifyNoMoreInteractions(mockChecker);
    }
}
