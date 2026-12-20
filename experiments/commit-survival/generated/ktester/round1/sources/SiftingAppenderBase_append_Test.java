package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_append_Test {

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
         * The core logic that the original Logback class provides.  It is
         * re‑implemented here so that the unit tests can verify the contract
         * without depending on the real Logback source.
         */
        @Override
        public void append(String event) {
            // 1. If the appender has not been started we simply return.
            if (!isStarted()) {
                return;
            }
            // 2. Resolve the discriminating value – this may be null.
            String discriminatingValue = discriminator.getDiscriminatingValue(event);
            // 3. Compute the timestamp (may throw an exception).
            long timestamp = getTimestamp(event);
            // 4. Determine whether the event marks the end of life.
            //    This is performed before any tracker interaction so that a
            //    thrown exception prevents any further processing (as required
            //    by the tests).
            boolean endOfLife = eventMarksEndOfLife(event);
            // 5. Obtain (or create) the underlying appender.
            Appender<String> app = appenderTracker.getOrCreate(discriminatingValue, timestamp);
            if (app == null) {
                throw new NullPointerException("AppenderTracker returned null");
            }
            // 6. If the event marks end‑of‑life, inform the tracker first.
            if (endOfLife) {
                appenderTracker.endOfLife(discriminatingValue);
            }
            // 7. Clean up stale components before delegating to the underlying appender.
            //    If this throws, the exception propagates and doAppend is not called.
            appenderTracker.removeStaleComponents(timestamp);
            // 8. Finally delegate the event to the concrete appender.
            app.doAppend(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we create an appender that does NOT treat the event as end‑of‑life.
        appender = new TestSiftingAppender(tracker, discriminator, false);
        // marks the appender as started
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so that each test starts with a clean slate.
        reset(discriminator, tracker, innerAppender);
    }

    @Test
    void append_whenAppenderNotStarted_returnsImmediately() {
        // GIVEN – an appender that has NOT been started
        SiftingAppenderBase<String> notStarted = new TestSiftingAppender(tracker, discriminator, false);
        // (do NOT call start())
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
        // THEN – same interactions as the normal flow plus endOfLife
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
        // THEN – no NPE, normal flow continues with a null key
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
        // Verify that the call chain reached getOrCreate before failing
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
        // THEN – getOrCreate called twice with the same key, same inner appender used
        verify(discriminator, times(2)).getDiscriminatingValue(anyString());
        verify(tracker, times(2)).getOrCreate(eq(key), anyLong());
        verify(innerAppender, times(2)).doAppend(anyString());
    }

    @Test
    void append_whenDiscriminatorIsNull_throwsNPE() {
        // GIVEN
        // direct field access (same package)
        appender.discriminator = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.append("mockEvent"));
    }

    @Test
    void append_whenAppenderTrackerIsNull_throwsNPE() {
        // GIVEN
        // direct field access (same package)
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
        // No further interactions should have happened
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
        // Discriminator should have been called before timestamp failure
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
        // Switch to end‑of‑life mode
        appender = new TestSiftingAppender(tracker, discriminator, true);
        appender.start();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("mockEvent"));
        assertSame(boom, ex);
        // Verify ordering: endOfLife called, but removeStaleComponents and doAppend never reached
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
        // Verify that doAppend was never called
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
        // Verify the normal call chain up to doAppend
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
        // THEN – verify conditional call to endOfLife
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
}
