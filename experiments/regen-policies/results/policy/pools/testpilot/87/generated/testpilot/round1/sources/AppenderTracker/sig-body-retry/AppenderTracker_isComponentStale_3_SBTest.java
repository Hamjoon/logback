package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class AppenderTracker_isComponentStale_3_SBTest {

    /**
     * Verifies that {@link AppenderTracker#isComponentStale(Appender)} returns {@code true}
     * when the supplied appender is not started and {@code false} when it is started.
     */
    @Test
    public void testIsComponentStale() {
        // -------------------------------------------------
        // Set up a tracker with a minimal ContextAwareImpl.
        // -------------------------------------------------
        Context context = new ContextBase();
        // ContextAwareImpl requires a second argument (the origin); we can pass the test instance.
        ContextAwareImpl contextAware = new ContextAwareImpl(context, this);

        // Provide a dummy AppenderFactory – it will never be used in this test.
        AppenderFactory<String> dummyFactory = new AppenderFactory<String>() {
            @Override
            public Appender<String> buildAppender(Context ctx, String discriminant) {
                return null;
            }
        };

        // Sub‑class the tracker to expose the protected method for testing.
        AppenderTracker<String> tracker = new AppenderTracker<String>(context, dummyFactory) {
            public boolean callIsComponentStale(Appender<String> appender) {
                return super.isComponentStale(appender);
            }
        };

        // -------------------------------------------------
        // Case 1: appender reports started → not stale.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<String> startedAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(startedAppender.isStarted()).thenReturn(true);
        assertFalse("Appender that is started should not be considered stale",
                tracker.callIsComponentStale(startedAppender));

        // -------------------------------------------------
        // Case 2: appender reports not started → stale.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<String> notStartedAppender = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(notStartedAppender.isStarted()).thenReturn(false);
        assertTrue("Appender that is not started should be considered stale",
                tracker.callIsComponentStale(notStartedAppender));

        // -------------------------------------------------
        // Additional sanity check using a real NOPAppender.
        // -------------------------------------------------
        NOPAppender<String> nopAppender = new NOPAppender<>();
        // By default NOPAppender is not started → stale.
        assertTrue("A freshly created NOPAppender (not started) should be stale",
                tracker.callIsComponentStale(nopAppender));
        // After starting it, it should no longer be stale.
        nopAppender.start();
        assertFalse("A started NOPAppender should not be stale",
                tracker.callIsComponentStale(nopAppender));
    }
}
