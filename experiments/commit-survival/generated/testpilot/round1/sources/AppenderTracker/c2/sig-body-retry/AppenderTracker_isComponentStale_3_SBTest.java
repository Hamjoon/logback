package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderTracker#isComponentStale(Appender)}.
 */
public class AppenderTracker_isComponentStale_3_SBTest {

    /**
     * A thin wrapper that exposes the protected {@code isComponentStale} method for testing.
     * It supplies the required {@link Context} and {@link AppenderFactory} arguments to the
     * {@link AppenderTracker} constructor using Mockito mocks.
     */
    private static class TestableAppenderTracker<E> extends AppenderTracker<E> {

        @SuppressWarnings("unchecked")
        TestableAppenderTracker() {
            super(Mockito.mock(Context.class), Mockito.mock(AppenderFactory.class));
        }

        boolean isComponentStalePublic(Appender<E> appender) {
            return super.isComponentStale(appender);
        }
    }

    @Test
    public void testIsComponentStale() {
        // Create a tracker instance.
        TestableAppenderTracker<Object> tracker = new TestableAppenderTracker<>();

        // Mock an appender that reports it is started.
        @SuppressWarnings("unchecked")
        Appender<Object> startedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(startedAppender.isStarted()).thenReturn(true);

        // Mock an appender that reports it is NOT started.
        @SuppressWarnings("unchecked")
        Appender<Object> stoppedAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(stoppedAppender.isStarted()).thenReturn(false);

        // When the appender is started, it should NOT be considered stale.
        assertThat("Started appender must not be stale",
                tracker.isComponentStalePublic(startedAppender), is(false));

        // When the appender is not started, it should be considered stale.
        assertThat("Stopped appender must be stale",
                tracker.isComponentStalePublic(stoppedAppender), is(true));
    }
}
