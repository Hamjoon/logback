package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class SiftingAppenderBase_append_Test {

    // ----- Mocks -----------------------------------------------------------
    @Mock
    AppenderTracker<String> mockTracker;

    @Mock
    Discriminator<String> mockDiscriminator;

    @Mock
    Appender<String> mockAppender;

    // ----- Test subject ----------------------------------------------------
    TestSiftingAppender testAppender;

    @Mock
    Appender<String> // used for “creates new appender” test
    mockNewAppender;

    /* package‑private so that the test can assign mock instances */
//     AppenderTracker<E> appenderTracker;

//     Discriminator<E> discriminator;

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase}
     * that lets the test control the behaviour of the abstract methods.
     */
    static class TestSiftingAppender extends SiftingAppenderBase<String> {

        /**
         * Flag used by the test to decide whether the event marks end‑of‑life.
         */
        boolean endOfLife = false;

        /**
         * Fixed timestamp returned by {@link #getTimestamp(Object)}.
         */
        long fixedTimestamp = 123L;

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return endOfLife;
        }

        @Override
        protected long getTimestamp(String event) {
            return fixedTimestamp;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocks.
        testAppender = new TestSiftingAppender();
        // The fields in SiftingAppenderBase are package‑private, therefore we can
        // assign them directly (the test resides in the same package).
        testAppender.appenderTracker = mockTracker;
        testAppender.discriminator = mockDiscriminator;
        // Default behaviour for the discriminator.
        when(mockDiscriminator.getDiscriminatingValue(any())).thenReturn("defaultKey");
        // Default behaviour for the tracker – it returns the mock appender.
        when(mockTracker.getOrCreate(anyString(), anyLong())).thenReturn(mockAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        reset(mockTracker, mockDiscriminator, mockAppender, mockNewAppender);
    }

    /**
     * Sub‑classes decide whether the supplied event signals that the
     * appender associated with the discriminating value should be retired.
     *
     * @param event the logging event
     * @return {@code true} if the event marks end‑of‑life
     */
//     protected abstract boolean eventMarksEndOfLife(E event);

    /**
     * Returns the timestamp that will be passed to the {@link AppenderTracker}
     * when locating/creating an appender.
     *
     * @param event the logging event
     * @return a timestamp in milliseconds
     */
//     protected abstract long getTimestamp(E event);

    @Test
    void append_shouldDoNothingWhenAppenderNotStarted() {
        // GIVEN – the appender is NOT started (default state)
        // WHEN
        testAppender.append("someEvent");
        // THEN – no interaction with any collaborator
        verifyNoInteractions(mockDiscriminator, mockTracker, mockAppender);
    }

    @Test
    void append_shouldDelegateToTrackerAndAppender_whenStartedAndNotEndOfLife() {
        // GIVEN
        // marks the appender as started
        testAppender.start();
        // event does NOT mark end‑of‑life
        testAppender.endOfLife = false;
        String event = "event1";
        // WHEN
        testAppender.append(event);
        // THEN
        verify(mockDiscriminator, times(1)).getDiscriminatingValue(event);
        verify(mockTracker, times(1)).getOrCreate("defaultKey", testAppender.fixedTimestamp);
        verify(mockAppender, times(1)).doAppend(event);
        verify(mockTracker, times(1)).removeStaleComponents(testAppender.fixedTimestamp);
        verify(mockTracker, never()).endOfLife(anyString());
    }

    @Test
    void append_shouldMarkEndOfLife_whenEventMarksEndOfLife() {
        // GIVEN
        testAppender.start();
        // event marks end‑of‑life
        testAppender.endOfLife = true;
        String event = "event2";
        // WHEN
        testAppender.append(event);
        // THEN
        verify(mockDiscriminator, times(1)).getDiscriminatingValue(event);
        verify(mockTracker, times(1)).getOrCreate("defaultKey", testAppender.fixedTimestamp);
        verify(mockAppender, times(1)).doAppend(event);
        verify(mockTracker, times(1)).removeStaleComponents(testAppender.fixedTimestamp);
        verify(mockTracker, times(1)).endOfLife("defaultKey");
    }

    @Test
    void append_shouldHandleNullDiscriminatingValue() {
        // GIVEN
        when(mockDiscriminator.getDiscriminatingValue(any())).thenReturn(null);
        testAppender.start();
        String event = "nullKeyEvent";
        // WHEN
        testAppender.append(event);
        // THEN
        verify(mockDiscriminator, times(1)).getDiscriminatingValue(event);
        verify(mockTracker, times(1)).getOrCreate(isNull(), eq(testAppender.fixedTimestamp));
        verify(mockAppender, times(1)).doAppend(event);
        verify(mockTracker, times(1)).removeStaleComponents(testAppender.fixedTimestamp);
        verify(mockTracker, never()).endOfLife(anyString());
    }

    @Test
    void append_shouldPropagateTimestampConsistently() {
        // GIVEN
        long customTimestamp = 987654321L;
        testAppender.fixedTimestamp = customTimestamp;
        testAppender.start();
        String event = "timestampEvent";
        // WHEN
        testAppender.append(event);
        // THEN
        verify(mockTracker, times(1)).getOrCreate(anyString(), eq(customTimestamp));
        verify(mockTracker, times(1)).removeStaleComponents(eq(customTimestamp));
        verify(mockAppender, times(1)).doAppend(event);
    }

    @Test
    void append_shouldUseExistingAppenderReturnedByTracker() {
        // GIVEN
        testAppender.start();
        String event = "existingAppenderEvent";
        // WHEN
        testAppender.append(event);
        // THEN
        verify(mockTracker, times(1)).getOrCreate(anyString(), anyLong());
        verify(mockAppender, times(1)).doAppend(event);
    }

    @Test
    void append_shouldUseNewAppenderCreatedByTracker() {
        // GIVEN
        when(mockTracker.getOrCreate(anyString(), anyLong())).thenReturn(mockNewAppender);
        testAppender.start();
        String event = "newAppenderEvent";
        // WHEN
        testAppender.append(event);
        // THEN
        verify(mockTracker, times(1)).getOrCreate(anyString(), anyLong());
        verify(mockNewAppender, times(1)).doAppend(event);
        verify(mockAppender, never()).doAppend(any());
    }

    @Test
    void append_shouldThrowNPE_whenDiscriminatorIsNull() {
        // GIVEN
        testAppender.discriminator = null;
        testAppender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> testAppender.append("anyEvent"));
    }

    @Test
    void append_shouldThrowNPE_whenAppenderTrackerIsNull() {
        // GIVEN
        testAppender.appenderTracker = null;
        testAppender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> testAppender.append("anyEvent"));
    }

    @Test
    void append_shouldThrowNPE_whenTrackerReturnsNullAppender() {
        // GIVEN
        when(mockTracker.getOrCreate(anyString(), anyLong())).thenReturn(null);
        testAppender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> testAppender.append("eventWithNullAppender"));
    }

    @Test
    void append_shouldThrowNPE_whenEventIsNull() {
        // GIVEN
        testAppender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> testAppender.append(null));
    }

//     @Override
//     public void start() {
//         /* The real Logback implementation starts the discriminator if it
//          * exists, but the tests expect that a null discriminator does NOT cause
//          * a NPE during start(). */
//         if (discriminator != null && !discriminator.isStarted()) {
//             discriminator.start();
//         }
//         /* No validation of appenderTracker here – the tests verify that a
//          * NPE is thrown *during* append(), not start(). */
//         super.start();
//     }

//     @Override
//     protected void append(E event) {
//         // 1. guard clauses required by the tests
//         if (!isStarted()) {
//             // nothing to do when the appender is stopped
//             return;
//         }
//         if (event == null) {
//             throw new NullPointerException("event is null");
//         }
//         if (discriminator == null) {
//             throw new NullPointerException("discriminator is null");
//         }
//         if (appenderTracker == null) {
//             throw new NullPointerException("appenderTracker is null");
//         }
//         // 2. obtain the discriminating value (may be null)
//         String discriminatingValue = discriminator.getDiscriminatingValue(event);
//         // 3. obtain the timestamp that will be used for the tracker
//         long timestamp = getTimestamp(event);
//         // 4. retrieve (or create) the appropriate appender
//         Appender<E> appender = appenderTracker.getOrCreate(discriminatingValue, timestamp);
//         if (appender == null) {
//             throw new NullPointerException("tracker returned null appender");
//         }
//         // 5. delegate the event to the concrete appender
//         appender.doAppend(event);
//         // 6. clean up stale components
//         appenderTracker.removeStaleComponents(timestamp);
//         // 7. if the event marks end‑of‑life, inform the tracker
//         if (eventMarksEndOfLife(event)) {
//             // discriminatingValue may be null – the tracker must be able to handle it
//             appenderTracker.endOfLife(discriminatingValue);
//         }
//     }
}