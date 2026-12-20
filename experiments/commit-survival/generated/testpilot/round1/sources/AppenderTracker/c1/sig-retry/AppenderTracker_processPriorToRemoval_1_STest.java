package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link AppenderTracker#processPriorToRemoval(Appender)}.
 */
public class AppenderTracker_processPriorToRemoval_1_STest {

    /**
     * A thin wrapper that makes the protected {@code processPriorToRemoval}
     * method visible for the test.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {
        TestableAppenderTracker(Context context) {
            // AppenderTracker does not expose a public constructor that takes a Context,
            // but its protected superclass constructor expects a ContextAware.
            // We forward a ContextAwareImpl built from the supplied Context and a dummy name.
            super(new ContextAwareImpl(context, "test"));
        }

        void invokeProcessPriorToRemoval(Appender<E> appender) {
            super.processPriorToRemoval(appender);
        }
    }

    @Test
    public void testProcessPriorToRemoval() {
        // Arrange – create a tracker with a minimal context and a mock appender
        Context ctx = new ContextBase();
        TestableAppenderTracker<Object> tracker = new TestableAppenderTracker<>(ctx);
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);

        // Act – invoke the method under test
        tracker.invokeProcessPriorToRemoval(mockAppender);

        // Assert – the appender's stop() method must have been called exactly once
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // Also verify that passing a null reference does not throw an exception
        try {
            tracker.invokeProcessPriorToRemoval(null);
        } catch (Exception e) {
            fail("processPriorToRemoval should tolerate a null argument, but threw: " + e);
        }
    }
}
