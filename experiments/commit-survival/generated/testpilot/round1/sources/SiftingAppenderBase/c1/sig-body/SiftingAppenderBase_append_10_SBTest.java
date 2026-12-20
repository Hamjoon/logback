package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SiftingAppenderBase_append_10_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code append} method for testing
     * and provides deterministic implementations of the abstract helpers.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        // expose the protected method
        void invokeAppend(String event) {
            super.append(event);
        }

        // deterministic timestamp for any event
        @Override
        protected long getTimestamp(String event) {
            return 100L;
        }

        // for this test we never treat an event as end‑of‑life
        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        // the start/stop lifecycle is handled by AppenderBase, we just inherit it
    }

    @Test
    public void testAppend() {
        // --------------------------------------------------------------------
        // 1. Verify that when the appender is NOT started, nothing is delegated.
        // --------------------------------------------------------------------
        // mocks
        @SuppressWarnings("unchecked")
        Discriminator<String> discNotStarted = mock(Discriminator.class);
        @SuppressWarnings("unchecked")
        AppenderTracker<String> trackerNotStarted = mock(AppenderTracker.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderNotStarted = mock(Appender.class);

        // appender under test
        TestSiftingAppender sutNotStarted = new TestSiftingAppender();
        sutNotStarted.discriminator = discNotStarted;
        sutNotStarted.appenderTracker = trackerNotStarted;

        // invoke append while NOT started
        sutNotStarted.invokeAppend("event1");

        // verify that no interaction happened with any collaborator
        verifyZeroInteractions(discNotStarted, trackerNotStarted, appenderNotStarted);

        // --------------------------------------------------------------------
        // 2. Verify the normal flow when the appender IS started.
        // --------------------------------------------------------------------
        // fresh mocks for the started scenario
        @SuppressWarnings("unchecked")
        Discriminator<String> discriminator = mock(Discriminator.class);
        @SuppressWarnings("unchecked")
        AppenderTracker<String> tracker = mock(AppenderTracker.class);
        @SuppressWarnings("unchecked")
        Appender<String> appender = mock(Appender.class);

        // stub behaviour
        when(discriminator.getDiscriminatingValue("event2")).thenReturn("key2");
        when(tracker.getOrCreate("key2", 100L)).thenReturn(appender);

        // appender under test
        TestSiftingAppender sut = new TestSiftingAppender();
        sut.discriminator = discriminator;
        sut.appenderTracker = tracker;

        // start the appender so that isStarted() returns true
        sut.start();

        // invoke the protected append via the public wrapper
        sut.invokeAppend("event2");

        // --------------------------------------------------------------------
        // Verify interactions
        // --------------------------------------------------------------------
        // discriminator must be consulted
        verify(discriminator, times(1)).getDiscriminatingValue("event2");

        // tracker must be asked for (or create) the appropriate appender
        verify(tracker, times(1)).getOrCreate("key2", 100L);

        // the returned appender must receive the event
        verify(appender, times(1)).doAppend("event2");

        // stale components removal must be triggered with the same timestamp
        verify(tracker, times(1)).removeStaleComponents(100L);

        // because eventMarksEndOfLife returns false, endOfLife must NOT be called
        verify(tracker, never()).endOfLife(anyString());

        // no other unexpected interactions
        verifyNoMoreInteractions(discriminator, tracker, appender);
    }
}
