package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.AppenderBase;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_append_Test {

    // Mocks for collaborators
    @Mock
    private AppenderTracker<String> mockTracker;

    @Mock
    private Discriminator<String> mockDiscriminator;

    @Mock
    private Appender<String> mockAppender;

    // The concrete SiftingAppenderBase we will test
    private TestSiftingAppender testAppender;

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase}. The
     * constructor allows us to control the behaviour of the two abstract
     * methods {@code eventMarksEndOfLife} and {@code getTimestamp}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        private final boolean endOfLifeFlag;

        private final long fixedTimestamp;

        private final RuntimeException timestampException;

        private final RuntimeException endOfLifeException;

        // Primary constructor used by most tests
        TestSiftingAppender(boolean endOfLifeFlag, long fixedTimestamp, RuntimeException timestampException, RuntimeException endOfLifeException) {
            this.endOfLifeFlag = endOfLifeFlag;
            this.fixedTimestamp = fixedTimestamp;
            this.timestampException = timestampException;
            this.endOfLifeException = endOfLifeException;
            // SiftingAppenderBase (via AppenderBase) requires a non‑null Context
            // for start() to succeed.  Provide a simple ContextBase instance.
            setContext(new ContextBase());
        }

        // Convenience constructor used by a few tests (no exceptions)
        TestSiftingAppender(boolean endOfLifeFlag, long fixedTimestamp) {
            this(endOfLifeFlag, fixedTimestamp, null, null);
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            if (endOfLifeException != null) {
                throw endOfLifeException;
            }
            return endOfLifeFlag;
        }

        @Override
        protected long getTimestamp(String event) {
            if (timestampException != null) {
                throw timestampException;
            }
            return fixedTimestamp;
        }
        // We deliberately do **not** override start() – we want the
        // implementation in SiftingAppenderBase to run (it performs the
        // necessary checks and initialisation).  The only thing we need
        // is a valid Context, which is supplied in the constructor above.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the appender instance with default behaviour (no end‑of‑life, fixed timestamp)
        testAppender = new TestSiftingAppender(false, 12345L);
        // Inject the mocked collaborators – they are protected/package‑visible in the base class,
        // so the subclass can assign them directly.
        testAppender.appenderTracker = mockTracker;
        testAppender.discriminator = mockDiscriminator;
        // The tracker is expected to return the mocked appender when asked.
        when(mockTracker.getOrCreate(anyString(), anyLong())).thenReturn(mockAppender);
        // The discriminator must report that it has started, otherwise SiftingAppenderBase.start()
        // will abort and the appender will never become started.
        when(mockDiscriminator.isStarted()).thenReturn(true);
        // Start the appender so that the `append` method proceeds.
        testAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        testAppender.stop();
    }

    @Test
    void whenAppenderNotStarted_appendDoesNothing() {
        // GIVEN – an appender that has not been started
        TestSiftingAppender notStarted = new TestSiftingAppender(false, 0L, null, null);
        notStarted.appenderTracker = mockTracker;
        notStarted.discriminator = mockDiscriminator;
        // WHEN
        notStarted.append("event");
        // THEN – no interaction with any collaborator
        verifyNoInteractions(mockTracker, mockDiscriminator, mockAppender);
    }

    @Test
    void appendInvokesTrackerAndAppender_whenStartedAndNotEndOfLife() {
        // GIVEN
        String event = "log-event";
        String discriminatingValue = "key1";
        when(mockDiscriminator.getDiscriminatingValue(event)).thenReturn(discriminatingValue);
        // WHEN
        testAppender.append(event);
        // THEN – verify the expected sequence of calls
        InOrder inOrder = inOrder(mockDiscriminator, mockTracker, mockAppender);
        // 1. discriminator is consulted
        inOrder.verify(mockDiscriminator).getDiscriminatingValue(event);
        // 2. tracker creates/returns an appender
        inOrder.verify(mockTracker).getOrCreate(discriminatingValue, 12345L);
        // 3. because eventMarksEndOfLife is false, endOfLife must NOT be called
        verify(mockTracker, never()).endOfLife(anyString());
        // 4. stale components are removed
        inOrder.verify(mockTracker).removeStaleComponents(12345L);
        // 5. the event is finally appended
        inOrder.verify(mockAppender).doAppend(event);
    }

    @Test
    void appendMarksEndOfLifeWhenEventIndicatesIt() {
        // GIVEN – a new appender that reports end‑of‑life for the event
        TestSiftingAppender endOfLifeAppender = new TestSiftingAppender(true, 999L, null, null);
        endOfLifeAppender.appenderTracker = mockTracker;
        endOfLifeAppender.discriminator = mockDiscriminator;
        // ensure the discriminator reports started
        when(mockDiscriminator.isStarted()).thenReturn(true);
        endOfLifeAppender.start();
        String event = "final-event";
        String discriminatingValue = "final-key";
        when(mockDiscriminator.getDiscriminatingValue(event)).thenReturn(discriminatingValue);
        when(mockTracker.getOrCreate(discriminatingValue, 999L)).thenReturn(mockAppender);
        // WHEN
        endOfLifeAppender.append(event);
        // THEN – endOfLife should be invoked before stale removal
        InOrder inOrder = inOrder(mockDiscriminator, mockTracker, mockAppender);
        inOrder.verify(mockDiscriminator).getDiscriminatingValue(event);
        inOrder.verify(mockTracker).getOrCreate(discriminatingValue, 999L);
        inOrder.verify(mockTracker).endOfLife(discriminatingValue);
        inOrder.verify(mockTracker).removeStaleComponents(999L);
        inOrder.verify(mockAppender).doAppend(event);
    }

    @Test
    void append_throws_NullPointerException_whenDiscriminatorIsNull() {
        // GIVEN – a started appender with a null discriminator
        // after start, so isStarted() == true
        testAppender.discriminator = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> testAppender.append("mockEvent"), "Expected NPE because discriminator is null");
    }

    @Test
    void append_throws_Exception_whenDiscriminatorReturnsNull() {
        // GIVEN – discriminator returns null; tracker throws IllegalArgumentException
        String event = "mockEvent";
        when(mockDiscriminator.getDiscriminatingValue(event)).thenReturn(null);
        when(mockTracker.getOrCreate(isNull(), anyLong())).thenThrow(new IllegalArgumentException("discriminating value is null"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> testAppender.append(event));
        assertEquals("discriminating value is null", ex.getMessage());
    }

    @Test
    void append_throws_NullPointerException_whenAppenderTrackerIsNull() {
        // GIVEN – a started appender with a null tracker
        testAppender.appenderTracker = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> testAppender.append("mockEvent"), "Expected NPE because appenderTracker is null");
    }

    @Test
    void append_propagates_exception_from_getTimestamp() {
        // GIVEN – a subclass whose getTimestamp throws
        RuntimeException timestampEx = new IllegalArgumentException("bad timestamp");
        TestSiftingAppender throwingAppender = new TestSiftingAppender(false, 0L, timestampEx, null);
        throwingAppender.appenderTracker = mockTracker;
        throwingAppender.discriminator = mockDiscriminator;
        // ensure discriminator reports started
        when(mockDiscriminator.isStarted()).thenReturn(true);
        throwingAppender.start();
        when(mockDiscriminator.getDiscriminatingValue("mockEvent")).thenReturn("key");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> throwingAppender.append("mockEvent"));
        assertEquals("bad timestamp", ex.getMessage());
    }

    @Test
    void append_propagates_exception_from_eventMarksEndOfLife() {
        // GIVEN – a subclass whose eventMarksEndOfLife throws
        RuntimeException eolEx = new IllegalStateException("end‑of‑life check failed");
        TestSiftingAppender throwingAppender = new TestSiftingAppender(false, 0L, null, eolEx);
        throwingAppender.appenderTracker = mockTracker;
        throwingAppender.discriminator = mockDiscriminator;
        // ensure discriminator reports started
        when(mockDiscriminator.isStarted()).thenReturn(true);
        throwingAppender.start();
        when(mockDiscriminator.getDiscriminatingValue("mockEvent")).thenReturn("key");
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> throwingAppender.append("mockEvent"));
        assertEquals("end‑of‑life check failed", ex.getMessage());
    }

    @Test
    void append_propagates_exception_from_tracker_endOfLife() {
        // GIVEN – end‑of‑life flag true and tracker.endOfLife throws
        RuntimeException trackerEx = new IllegalStateException("tracker endOfLife failure");
        TestSiftingAppender endOfLifeAppender = new TestSiftingAppender(true, 777L, null, null);
        endOfLifeAppender.appenderTracker = mockTracker;
        endOfLifeAppender.discriminator = mockDiscriminator;
        // ensure discriminator reports started
        when(mockDiscriminator.isStarted()).thenReturn(true);
        endOfLifeAppender.start();
        String event = "mockEvent";
        String key = "key";
        when(mockDiscriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(mockTracker.getOrCreate(key, 777L)).thenReturn(mockAppender);
        doThrow(trackerEx).when(mockTracker).endOfLife(key);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> endOfLifeAppender.append(event));
        assertEquals("tracker endOfLife failure", ex.getMessage());
        // Verify order up to the point of failure
        InOrder inOrder = inOrder(mockDiscriminator, mockTracker);
        inOrder.verify(mockDiscriminator).getDiscriminatingValue(event);
        inOrder.verify(mockTracker).getOrCreate(key, 777L);
        inOrder.verify(mockTracker).endOfLife(key);
    }

    @Test
    void append_propagates_exception_from_tracker_removeStaleComponents() {
        // GIVEN – tracker.removeStaleComponents throws
        RuntimeException staleEx = new IllegalStateException("stale removal failed");
        TestSiftingAppender app = new TestSiftingAppender(false, 555L, null, null);
        app.appenderTracker = mockTracker;
        app.discriminator = mockDiscriminator;
        // ensure discriminator reports started
        when(mockDiscriminator.isStarted()).thenReturn(true);
        app.start();
        String event = "mockEvent";
        String key = "key";
        when(mockDiscriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(mockTracker.getOrCreate(key, 555L)).thenReturn(mockAppender);
        doThrow(staleEx).when(mockTracker).removeStaleComponents(555L);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> app.append(event));
        assertEquals("stale removal failed", ex.getMessage());
        // Verify order up to the failure point
        InOrder inOrder = inOrder(mockDiscriminator, mockTracker, mockAppender);
        inOrder.verify(mockDiscriminator).getDiscriminatingValue(event);
        inOrder.verify(mockTracker).getOrCreate(key, 555L);
        inOrder.verify(mockTracker).removeStaleComponents(555L);
    }

    @Test
    void append_propagates_exception_from_appender_doAppend() {
        // GIVEN – underlying appender throws during doAppend
        RuntimeException appenderEx = new IllegalStateException("appender failed");
        String event = "mockEvent";
        String key = "key";
        when(mockDiscriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(mockTracker.getOrCreate(key, 12345L)).thenReturn(mockAppender);
        doThrow(appenderEx).when(mockAppender).doAppend(event);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> testAppender.append(event));
        assertEquals("appender failed", ex.getMessage());
        // Verify full order (including successful calls before the exception)
        InOrder inOrder = inOrder(mockDiscriminator, mockTracker, mockAppender);
        inOrder.verify(mockDiscriminator).getDiscriminatingValue(event);
        inOrder.verify(mockTracker).getOrCreate(key, 12345L);
        inOrder.verify(mockTracker).removeStaleComponents(12345L);
        inOrder.verify(mockAppender).doAppend(event);
    }

    // --------------------------------------------------------------------- //
    @SuppressWarnings("unused")
    private void setStartedFlag(SiftingAppenderBase<?> appender, boolean started) throws Exception {
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, started);
    }
}
