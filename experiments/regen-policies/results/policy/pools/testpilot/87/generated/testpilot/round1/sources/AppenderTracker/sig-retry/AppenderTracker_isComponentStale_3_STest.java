package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderTracker_isComponentStale_3_STest {

    /**
     * A thin subclass that makes the protected {@code isComponentStale} method
     * visible for testing. The superclass {@link AppenderTracker} requires a
     * {@link Context} and an {@link AppenderFactory} in its constructor, so we
     * provide a minimal no‑op factory implementation.
     */
    private static class TestableAppenderTracker extends AppenderTracker<Object> {

        TestableAppenderTracker() {
            super(new ContextBase(), new AppenderFactory<Object>() {
                @Override
                public Appender<Object> buildAppender(Context context, String name) {
                    // The factory is never used in these tests, but we must return a
                    // non‑null Appender to satisfy the contract.
                    NOPAppender<Object> appender = new NOPAppender<>();
                    appender.setContext(context);
                    return appender;
                }
            });
        }

        /** Expose the protected method for the test. */
        public boolean isComponentStalePublic(Appender<Object> appender) {
            return super.isComponentStale(appender);
        }
    }

    @Test
    public void testIsComponentStale() {
        TestableAppenderTracker tracker = new TestableAppenderTracker();

        // 1. A properly started appender with a non‑null context must NOT be stale.
        Context ctx = new ContextBase();
        NOPAppender<Object> goodAppender = new NOPAppender<>();
        goodAppender.setContext(ctx);
        goodAppender.start(); // marks the appender as started
        assertFalse("A started appender with a context should not be stale",
                tracker.isComponentStalePublic(goodAppender));

        // 2. An appender that has never been started is considered stale.
        NOPAppender<Object> neverStarted = new NOPAppender<>();
        neverStarted.setContext(ctx);
        // note: we deliberately do NOT call start()
        assertTrue("An appender that has not been started should be stale",
                tracker.isComponentStalePublic(neverStarted));

        // 3. An appender that has been stopped is stale.
        NOPAppender<Object> stoppedAppender = new NOPAppender<>();
        stoppedAppender.setContext(ctx);
        stoppedAppender.start();
        stoppedAppender.stop(); // now it is no longer started
        assertTrue("A stopped appender should be stale",
                tracker.isComponentStalePublic(stoppedAppender));

        // 4. An appender with a null context is stale even if started.
        NOPAppender<Object> nullContextAppender = new NOPAppender<>();
        // do NOT set a context
        nullContextAppender.start();
        assertTrue("An appender with a null context should be stale",
                tracker.isComponentStalePublic(nullContextAppender));

        // 5. A null reference is considered stale.
        assertTrue("A null appender reference should be stale",
                tracker.isComponentStalePublic(null));
    }
}
