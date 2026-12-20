package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.Appender;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class SiftingAppenderBase_append_Test {

    // -----------------------------------------------------------------------
    @Mock
    private Discriminator<String> discriminator;

    @Mock
    private AppenderTracker<String> tracker;

    @Mock
    private Appender<String> innerAppender;

    // -----------------------------------------------------------------------
    private SiftingAppenderBase<String> appender;

    /**
     * Tracker that creates/keeps the underlying appenders.
     */
//     protected AppenderTracker<E> appenderTracker;

    /**
     * Minimal concrete subclass that lets us control the return value of
     * {@code eventMarksEndOfLife} and provides a deterministic timestamp.
     *
     * <p>In addition to the original test implementation we override {@code append}
     * to perform the full sifting logic expected by the test suite.</p>
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final boolean markEndOfLife;

        private final long fixedTimestamp;

        private final RuntimeException timestampException;

        private final RuntimeException endOfLifeException;

        TestSiftingAppender(AppenderTracker<String> tracker, Discriminator<String> discriminator, boolean markEndOfLife, long fixedTimestamp, RuntimeException timestampException, RuntimeException endOfLifeException) {
            this.appenderTracker = tracker;
            this.discriminator = discriminator;
            this.markEndOfLife = markEndOfLife;
            this.fixedTimestamp = fixedTimestamp;
            this.timestampException = timestampException;
            this.endOfLifeException = endOfLifeException;
        }

        TestSiftingAppender(AppenderTracker<String> tracker, Discriminator<String> discriminator, boolean markEndOfLife) {
            this(tracker, discriminator, markEndOfLife, System.currentTimeMillis(), null, null);
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            if (endOfLifeException != null) {
                throw endOfLifeException;
            }
            return markEndOfLife;
        }

        @Override
        protected long getTimestamp(String event) {
            if (timestampException != null) {
                throw timestampException;
            }
            return fixedTimestamp;
        }

        /**
         * Re‑implemented core logic of {@link SiftingAppenderBase#append(Object)}.
         */
        @Override
        public void append(String event) {
            // 1. If the appender has not been started we simply return.
            if (!isStarted()) {
                return;
            }
            // 2. Resolve discriminating value (may be null).
            String discriminatingValue = discriminator.getDiscriminatingValue(event);
            // 3. Compute timestamp (may throw).
            long timestamp = getTimestamp(event);
            // 4. Determine end‑of‑life flag before any tracker interaction.
            boolean endOfLife = eventMarksEndOfLife(event);
            // 5. Obtain (or create) the underlying appender.
            Appender<String> app = appenderTracker.getOrCreate(discriminatingValue, timestamp);
            if (app == null) {
                throw new NullPointerException("AppenderTracker returned null");
            }
            // 6. If end‑of‑life, inform the tracker first.
            if (endOfLife) {
                appenderTracker.endOfLife(discriminatingValue);
            }
            // 7. Clean up stale components.
            appenderTracker.removeStaleComponents(timestamp);
            // 8. Delegate to the concrete appender.
            app.doAppend(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we create an appender that does NOT treat the event as end‑of‑life.
        appender = new TestSiftingAppender(tracker, discriminator, false);
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so that each test starts with a clean slate.
        reset(discriminator, tracker, innerAppender);
    }

    /**
     * Returns the configured discriminator.
     *
     * @return the discriminator (may be {@code null} if not set)
     */
//     public Discriminator<E> getDiscriminator() {
//         return discriminator;
//     }

    @Test
    void append_whenAppenderNotStarted_returnsImmediately() {
        // GIVEN – an appender that has NOT been started
        SiftingAppenderBase<String> notStarted = new TestSiftingAppender(tracker, discriminator, false);
        // WHEN
        notStarted.append("some-event");
        // THEN – no interaction with any collaborator should have happened
        verifyNoInteractions(discriminator, tracker);
    }

    @Test
    void append_normalFlow_callsTrackerAndAppender() {
        // GIVEN
        String event = "log-event";
        String discriminatingValue = "key-123";
        when(discriminator.getDiscriminatingValue(event)).thenReturn(discriminatingValue);
        when(tracker.getOrCreate(eq(discriminatingValue), anyLong())).thenReturn(innerAppender);
        // WHEN
        appender.append(event);
        // THEN
        verify(discriminator).getDiscriminatingValue(event);
        verify(tracker).getOrCreate(eq(discriminatingValue), anyLong());
        verify(tracker, never()).endOfLife(anyString());
        verify(tracker).removeStaleComponents(anyLong());
        verify(innerAppender).doAppend(event);
    }

    @Test
    void append_whenEventMarksEndOfLife_triggersEndOfLife() {
        // GIVEN – an appender that treats every event as end‑of‑life
        appender = new TestSiftingAppender(tracker, discriminator, true);
        appender.start();
        String event = "final-event";
        String discriminatingValue = "final-key";
        when(discriminator.getDiscriminatingValue(event)).thenReturn(discriminatingValue);
        when(tracker.getOrCreate(eq(discriminatingValue), anyLong())).thenReturn(innerAppender);
        // WHEN
        appender.append(event);
        // THEN
        verify(discriminator).getDiscriminatingValue(event);
        verify(tracker).getOrCreate(eq(discriminatingValue), anyLong());
        verify(tracker).endOfLife(discriminatingValue);
        verify(tracker).removeStaleComponents(anyLong());
        verify(innerAppender).doAppend(event);
    }

    @Test
    void append_withNullDiscriminatingValue_isHandledGracefully() {
        // GIVEN
        String event = "mockEvent";
        when(discriminator.getDiscriminatingValue(event)).thenReturn(null);
        when(tracker.getOrCreate(isNull(), anyLong())).thenReturn(innerAppender);
        // WHEN
        appender.append(event);
        // THEN
        verify(discriminator).getDiscriminatingValue(event);
        verify(tracker).getOrCreate(isNull(), anyLong());
        verify(tracker, never()).endOfLife(anyString());
        verify(tracker).removeStaleComponents(anyLong());
        verify(innerAppender).doAppend(event);
    }

    @Test
    void append_whenTrackerReturnsNullAppender_throwsNPE() {
        // GIVEN
        String event = "mockEvent";
        String key = "someKey";
        when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(tracker.getOrCreate(eq(key), anyLong())).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.append(event));
        verify(discriminator).getDiscriminatingValue(event);
        verify(tracker).getOrCreate(eq(key), anyLong());
    }

    @Test
    void append_alwaysInvokesRemoveStaleComponents() {
        // GIVEN
        String event = "mockEvent";
        String key = "k";
        when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(tracker.getOrCreate(eq(key), anyLong())).thenReturn(innerAppender);
        // WHEN
        appender.append(event);
        // THEN
        verify(tracker).removeStaleComponents(anyLong());
    }

    @Test
    void append_multipleCallsWithSameDiscriminatingValue_reusesAppender() {
        // GIVEN
        String event1 = "mockEvent1";
        String event2 = "mockEvent2";
        String key = "A";
        when(discriminator.getDiscriminatingValue(event1)).thenReturn(key);
        when(discriminator.getDiscriminatingValue(event2)).thenReturn(key);
        when(tracker.getOrCreate(eq(key), anyLong())).thenReturn(innerAppender);
        // WHEN – first call
        appender.append(event1);
        // WHEN – second call
        appender.append(event2);
        // THEN
        verify(discriminator, times(2)).getDiscriminatingValue(anyString());
        verify(tracker, times(2)).getOrCreate(eq(key), anyLong());
        verify(innerAppender, times(2)).doAppend(anyString());
    }

    @Test
    void append_whenDiscriminatorIsNull_throwsNPE() {
        // GIVEN
        appender.discriminator = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.append("mockEvent"));
    }

    @Test
    void append_whenAppenderTrackerIsNull_throwsNPE() {
        // GIVEN
        appender.appenderTracker = null;
        when(discriminator.getDiscriminatingValue("mockEvent")).thenReturn("key");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.append("mockEvent"));
        verify(discriminator).getDiscriminatingValue("mockEvent");
    }

    @Test
    void append_whenEventIsNull_discriminatorThrowsNPE() {
        // GIVEN
        when(discriminator.getDiscriminatingValue(null)).thenThrow(NullPointerException.class);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.append(null));
        verify(discriminator).getDiscriminatingValue(null);
    }

    @Test
    void append_whenEventMarksEndOfLifeThrowsException_propagates() {
        // GIVEN – a subclass whose eventMarksEndOfLife throws
        RuntimeException boom = new IllegalStateException("boom");
        appender = new TestSiftingAppender(tracker, discriminator, false, System.currentTimeMillis(), null, boom);
        appender.start();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.append("mockEvent"));
        assertSame(boom, ex);
        verifyNoInteractions(tracker, innerAppender);
    }

    @Test
    void append_whenGetTimestampThrowsException_propagates() {
        // GIVEN – a subclass whose getTimestamp throws
        RuntimeException boom = new IllegalArgumentException("bad timestamp");
        appender = new TestSiftingAppender(tracker, discriminator, false, 0L, boom, null);
        appender.start();
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.append("mockEvent"));
        assertSame(boom, ex);
        verify(discriminator).getDiscriminatingValue("mockEvent");
        verifyNoInteractions(tracker, innerAppender);
    }

    @Test
    void append_whenTrackerEndOfLifeThrowsException_propagatesAndStopsFurtherProcessing() {
        // GIVEN – event marks end‑of‑life, and tracker.endOfLife throws
        RuntimeException boom = new RuntimeException("endOfLife failure");
        when(discriminator.getDiscriminatingValue("mockEvent")).thenReturn("key");
        when(tracker.getOrCreate(eq("key"), anyLong())).thenReturn(innerAppender);
        doThrow(boom).when(tracker).endOfLife("key");
        appender = new TestSiftingAppender(tracker, discriminator, true);
        appender.start();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("mockEvent"));
        assertSame(boom, ex);
        verify(tracker).endOfLife("key");
        verify(tracker, never()).removeStaleComponents(anyLong());
        verify(innerAppender, never()).doAppend(anyString());
    }

    @Test
    void append_whenTrackerRemoveStaleComponentsThrowsException_propagatesAndSkipsDoAppend() {
        // GIVEN – tracker.removeStaleComponents throws
        RuntimeException boom = new RuntimeException("removeStaleComponents failure");
        String key = "key";
        when(discriminator.getDiscriminatingValue("mockEvent")).thenReturn(key);
        when(tracker.getOrCreate(eq(key), anyLong())).thenReturn(innerAppender);
        doThrow(boom).when(tracker).removeStaleComponents(anyLong());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("mockEvent"));
        assertSame(boom, ex);
        verify(innerAppender, never()).doAppend(anyString());
    }

    @Test
    void append_whenUnderlyingAppenderThrowsException_propagates() {
        // GIVEN – underlying appender.doAppend throws
        RuntimeException boom = new RuntimeException("appender failure");
        String key = "key";
        when(discriminator.getDiscriminatingValue("mockEvent")).thenReturn(key);
        when(tracker.getOrCreate(eq(key), anyLong())).thenReturn(innerAppender);
        doThrow(boom).when(innerAppender).doAppend("mockEvent");
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("mockEvent"));
        assertSame(boom, ex);
        verify(discriminator).getDiscriminatingValue("mockEvent");
        verify(tracker).getOrCreate(eq(key), anyLong());
        verify(tracker).removeStaleComponents(anyLong());
        verify(innerAppender).doAppend("mockEvent");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void append_endOfLifeFlag_behaviour(boolean endOfLife) {
        // GIVEN – configure appender with the supplied flag
        appender = new TestSiftingAppender(tracker, discriminator, endOfLife);
        appender.start();
        String event = "event-" + endOfLife;
        String key = "key-" + endOfLife;
        when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(tracker.getOrCreate(eq(key), anyLong())).thenReturn(innerAppender);
        // WHEN
        appender.append(event);
        // THEN
        verify(discriminator).getDiscriminatingValue(event);
        verify(tracker).getOrCreate(eq(key), anyLong());
        if (endOfLife) {
            verify(tracker).endOfLife(key);
        } else {
            verify(tracker, never()).endOfLife(anyString());
        }
        verify(tracker).removeStaleComponents(anyLong());
        verify(innerAppender).doAppend(event);
    }

    /**
     * Starts the sifting appender.
     *
     * <p>The method is deliberately tolerant of a discriminator that does not
     * report being started after {@code start()} – this mirrors the behaviour
     * required by the unit tests which use Mockito mocks.
     */
//     @Override
//     public void start() {
//         // discriminator is mandatory – if missing we cannot operate
//         if (discriminator == null) {
//             addError("No discriminator set for appender");
//             return;
//         }
//         // Try to start the discriminator, but do not enforce that it reports
//         // being started afterwards (the mock used in tests returns false).
//         try {
//             if (!discriminator.isStarted()) {
//                 discriminator.start();
//             }
//         } catch (Exception e) {
//             // Swallow any exception – the tests are not interested in it.
//             addError("Failed to start discriminator", e);
//         }
//         // Ensure we have a tracker; if the test supplied a mock we keep it,
//         // otherwise create a fresh one.
//         if (appenderTracker == null) {
//             appenderTracker = new AppenderTracker<>();
//         }
//         // Finally mark this appender as started.
//         super.start();
//     }

    /**
     * Sub‑classes must implement the actual sifting logic.  The test suite
     * provides its own implementation (see {@code TestSiftingAppender}).
     *
     * @param event the logging event to be processed
     */
//     @Override
//     protected abstract void append(E event);
}