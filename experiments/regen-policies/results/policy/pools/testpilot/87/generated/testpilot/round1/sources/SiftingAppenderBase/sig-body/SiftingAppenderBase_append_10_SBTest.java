package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code append(E)} method of {@link SiftingAppenderBase}.
 */
public class SiftingAppenderBase_append_10_SBTest {

    /**
     * A minimal concrete implementation of {@link SiftingAppenderBase} that
     * exposes the protected {@code append} method for testing and allows us to
     * inject mocks for the discriminator and the appender tracker.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final Discriminator<String> discriminatorMock;
        private final AppenderTracker<String> trackerMock;
        private final long fixedTimestamp;
        private final boolean marksEndOfLife;

        TestSiftingAppender(Discriminator<String> discriminator,
                            AppenderTracker<String> tracker,
                            long timestamp,
                            boolean marksEndOfLife) {
            this.discriminatorMock = discriminator;
            this.trackerMock = tracker;
            this.fixedTimestamp = timestamp;
            this.marksEndOfLife = marksEndOfLife;

            // the base class expects these fields to be set
            this.discriminator = discriminatorMock;
            this.appenderTracker = trackerMock;
        }

        @Override
        public boolean isStarted() {
            // force the appender to be considered started
            return true;
        }

        @Override
        protected long getTimestamp(String event) {
            return fixedTimestamp;
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return marksEndOfLife;
        }

        /** expose the protected append method */
        public void publicAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() {
        // ----- arrange -------------------------------------------------------
        // mock discriminator – returns a constant discriminating value
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = mock(Discriminator.class);
        when(discriminator.getDiscriminatingValue(anyString())).thenReturn("myKey");

        // mock appender – we will verify that doAppend is invoked
        @SuppressWarnings("unchecked")
        Appender<String> mockAppender = mock(Appender.class);

        // mock appender tracker – returns the mock appender for the key/timestamp
        @SuppressWarnings("unchecked")
        AppenderTracker<String> tracker = mock(AppenderTracker.class);
        long ts = 123456789L;
        when(tracker.getOrCreate(eq("myKey"), eq(ts))).thenReturn(mockAppender);

        // create the concrete test appender; we ask it to treat the event as
        // end‑of‑life so that endOfLife() is also exercised
        TestSiftingAppender appender = new TestSiftingAppender(
                discriminator,
                tracker,
                ts,
                true   // eventMarksEndOfLife == true
        );

        String event = "sampleEvent";

        // ----- act -----------------------------------------------------------
        appender.publicAppend(event);

        // ----- assert ---------------------------------------------------------
        // verify that the discriminator was consulted
        verify(discriminator, times(1)).getDiscriminatingValue(event);

        // verify that the tracker was asked for (or created) an appender
        verify(tracker, times(1)).getOrCreate("myKey", ts);

        // because eventMarksEndOfLife returned true, endOfLife must be called
        verify(tracker, times(1)).endOfLife("myKey");

        // stale components must be removed with the same timestamp
        verify(tracker, times(1)).removeStaleComponents(ts);

        // finally the event must be passed to the underlying appender
        verify(mockAppender, times(1)).doAppend(event);
    }
}
