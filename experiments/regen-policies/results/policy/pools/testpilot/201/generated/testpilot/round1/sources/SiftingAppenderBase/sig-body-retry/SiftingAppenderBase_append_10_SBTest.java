package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.AppenderTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link SiftingAppenderBase}.
 */
public class SiftingAppenderBase_append_10_SBTest {

    @Test
    public void testAppend() {
        /* -------------------------------------------------
         * 1) When the appender is NOT started it must return
         *    without touching any collaborators.
         * ------------------------------------------------- */
        TestSiftingAppender notStarted = new TestSiftingAppender(null, null, 0L, false);
        String eventWhenStopped = "stopped-event";
        notStarted.append(eventWhenStopped);               // should be a no‑op
        // No exception means the early‑return path works (no mocks to verify).

        /* -------------------------------------------------
         * 2) When the appender IS started it must:
         *    - obtain the discriminating value,
         *    - fetch/create the appropriate delegate appender,
         *    - optionally mark end‑of‑life,
         *    - purge stale components,
         *    - finally delegate the event.
         * ------------------------------------------------- */
        // Mocks for the collaborating objects
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = Mockito.mock(Discriminator.class);
        @SuppressWarnings("unchecked")
        AppenderTracker<String> tracker = Mockito.mock(AppenderTracker.class);
        @SuppressWarnings("unchecked")
        Appender<String> delegate = Mockito.mock(Appender.class);

        final String discriminatingKey = "myKey";
        final long fixedTimestamp = 123456789L;
        final String liveEvent = "live-event";

        // Stubbing behaviour
        Mockito.when(discriminator.isStarted()).thenReturn(true); // <-- needed for append to proceed
        Mockito.when(discriminator.getDiscriminatingValue(liveEvent)).thenReturn(discriminatingKey);
        Mockito.when(tracker.getOrCreate(discriminatingKey, fixedTimestamp)).thenReturn(delegate);

        // The concrete test appender – it will report that the event marks end‑of‑life
        TestSiftingAppender started = new TestSiftingAppender(discriminator, tracker, fixedTimestamp, true);
        started.start();                                   // marks the appender as started

        // Invoke the method under test
        started.append(liveEvent);

        // Verify the expected interactions
        Mockito.verify(discriminator).getDiscriminatingValue(liveEvent);
        Mockito.verify(tracker).getOrCreate(discriminatingKey, fixedTimestamp);
        Mockito.verify(tracker).endOfLife(discriminatingKey);
        Mockito.verify(tracker).removeStaleComponents(fixedTimestamp);
        Mockito.verify(delegate).doAppend(liveEvent);
    }

    /**
     * Minimal concrete subclass that exposes the protected members of
     * {@link SiftingAppenderBase} and allows us to inject mocks.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {
        private final long fixedTimestamp;
        private final boolean markEndOfLife;

        TestSiftingAppender(Discriminator<String> discriminator,
                            AppenderTracker<String> tracker,
                            long fixedTimestamp,
                            boolean markEndOfLife) {
            this.fixedTimestamp = fixedTimestamp;
            this.markEndOfLife = markEndOfLife;
            // The fields are protected in the superclass, so we can assign them directly.
            if (discriminator != null) {
                this.discriminator = discriminator;
            }
            if (tracker != null) {
                this.appenderTracker = tracker;
            }
        }

        @Override
        protected long getTimestamp(String event) {
            return fixedTimestamp;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return markEndOfLife;
        }
    }
}
