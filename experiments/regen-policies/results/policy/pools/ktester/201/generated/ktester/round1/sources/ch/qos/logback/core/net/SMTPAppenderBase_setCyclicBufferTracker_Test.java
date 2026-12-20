package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setCyclicBufferTracker_Test {

    private TestSMTPAppender appender;

    @Mock
    private CyclicBufferTracker<String> mockTracker;

    /**
     * A minimal concrete implementation of the abstract {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
        // The appender does not need to be started for the setter/getter test,
        // but we initialise it to keep the lifecycle consistent.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that any background threads are
        // cleaned up (the base class supports asynchronous sending).
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setCyclicBufferTracker_assignsTracker() {
        // GIVEN – a mock CyclicBufferTracker (already injected by Mockito)
        // WHEN
        appender.setCyclicBufferTracker(mockTracker);
        // THEN
        assertSame(mockTracker, appender.getCyclicBufferTracker(), "The cyclic buffer tracker set via setCyclicBufferTracker should be returned by getCyclicBufferTracker");
    }

    @Test
    void setCyclicBufferTracker_overwritesPreviousTracker() {
        // GIVEN
        CyclicBufferTracker<String> firstTracker = mock(CyclicBufferTracker.class);
        CyclicBufferTracker<String> secondTracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(firstTracker);
        assertSame(firstTracker, appender.getCyclicBufferTracker(), "Initial tracker should be stored correctly");
        // WHEN
        appender.setCyclicBufferTracker(secondTracker);
        // THEN
        assertSame(secondTracker, appender.getCyclicBufferTracker(), "A subsequent call to setCyclicBufferTracker should replace the previous tracker");
    }

    @Test
    void setCyclicBufferTracker_acceptsNull() {
        // GIVEN – a previously set non‑null tracker
        appender.setCyclicBufferTracker(mockTracker);
        assertNotNull(appender.getCyclicBufferTracker(), "Pre‑condition: tracker should be non‑null before setting null");
        // WHEN
        appender.setCyclicBufferTracker(null);
        // THEN
        assertNull(appender.getCyclicBufferTracker(), "Setting a null tracker should result in a null value being returned");
    }

    @Test
    void setCyclicBufferTracker_multipleGetsReturnSameReference() {
        // GIVEN
        CyclicBufferTracker<String> tracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(tracker);
        // WHEN / THEN – multiple calls to the getter must return the exact same object
        assertSame(tracker, appender.getCyclicBufferTracker(), "First getter call should return the tracker that was set");
        assertSame(tracker, appender.getCyclicBufferTracker(), "Second getter call should return the same tracker instance");
    }

    @Test
    void setCyclicBufferTracker_sameInstanceTwiceKeepsReferenceUnchanged() {
        // GIVEN
        CyclicBufferTracker<String> tracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "Pre‑condition: tracker stored correctly");
        // WHEN – set the *same* instance again
        appender.setCyclicBufferTracker(tracker);
        // THEN – the internal reference must still point to the original object
        assertSame(tracker, appender.getCyclicBufferTracker(), "Setting the identical instance again must not change the stored reference");
    }

    @Test
    void setCyclicBufferTracker_nullAfterNonNullClearsReference() {
        // GIVEN
        CyclicBufferTracker<String> tracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(tracker);
        assertNotNull(appender.getCyclicBufferTracker(), "Pre‑condition: tracker should be non‑null");
        // WHEN – clear it with a null argument
        appender.setCyclicBufferTracker(null);
        // THEN
        assertNull(appender.getCyclicBufferTracker(), "After setting null, the internal tracker reference must be null");
    }

    @Test
    void setCyclicBufferTracker_unchangedByOtherSetters() {
        // GIVEN – set a tracker first
        CyclicBufferTracker<String> tracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "Pre‑condition: tracker stored correctly");
        // WHEN – invoke unrelated configuration setters
        appender.setSubject("Test Subject");
        appender.setFrom("sender@example.com");
        // THEN – the tracker reference must remain unchanged
        assertSame(tracker, appender.getCyclicBufferTracker(), "Unrelated setters must not modify the stored CyclicBufferTracker");
    }

    @Test
    void setCyclicBufferTracker_survivesStartAndStopLifecycle() {
        // GIVEN – set a tracker after the appender has already been started
        CyclicBufferTracker<String> tracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "Pre‑condition: tracker stored correctly");
        // WHEN – stop the appender (which also invokes stop internally)
        appender.stop();
        // THEN – the tracker should still be present
        assertSame(tracker, appender.getCyclicBufferTracker(), "Lifecycle stop() must not nullify or replace the tracker");
    }

    @Test
    void setCyclicBufferTracker_unchangedWhenAsynchronousFlagChanges() {
        // GIVEN – a tracker is set
        CyclicBufferTracker<String> tracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "Pre‑condition: tracker stored correctly");
        // WHEN – toggle the asynchronousSending flag
        appender.setAsynchronousSending(false);
        // toggle back to original value as well
        appender.setAsynchronousSending(true);
        // THEN – the tracker reference must stay the same
        assertSame(tracker, appender.getCyclicBufferTracker(), "Changing asynchronousSending must not affect the stored tracker");
    }
}
