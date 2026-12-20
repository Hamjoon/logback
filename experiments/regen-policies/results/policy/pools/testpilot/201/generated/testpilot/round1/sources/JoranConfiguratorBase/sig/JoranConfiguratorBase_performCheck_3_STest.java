package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JoranConfiguratorBase_performCheck_3_STest {

    /**
     * A thin concrete subclass that exposes the protected {@code performCheck}
     * method as {@code publicPerformCheck} so that it can be invoked from the test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        void publicPerformCheck(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }
    }

    @Test
    public void testPerformCheck() {
        // Arrange: create mocks for SanityChecker and Model
        SanityChecker mockChecker = mock(SanityChecker.class);
        Model mockModel = mock(Model.class);

        // Create an instance of the test configurator
        TestConfigurator configurator = new TestConfigurator();

        // Act: invoke the method under test
        configurator.publicPerformCheck(mockChecker, mockModel);

        // Assert: verify that the sanity checker was asked to check the model exactly once
        verify(mockChecker, times(1)).check(mockModel);
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockChecker);
    }
}
