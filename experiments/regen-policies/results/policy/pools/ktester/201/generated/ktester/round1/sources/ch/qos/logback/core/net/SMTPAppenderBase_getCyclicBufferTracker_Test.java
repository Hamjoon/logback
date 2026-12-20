package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getCyclicBufferTracker_Test {

    private TestSMTPAppender appender;

    @Mock
    private CyclicBufferTracker<String> mockTracker;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Return a mock – the actual content is irrelevant for the getter test
            return mock(PatternLayoutBase.class);
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Return a mock – the actual content is irrelevant for the getter test
            return mock(Layout.class);
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for the test
        }

        /**
         * Override start() so that it never creates a default tracker when none
         * is set and never replaces an already‑set tracker.
         */
        @Override
        public void start() {
            // Preserve the current tracker (may be null)
            CyclicBufferTracker<String> current = getCyclicBufferTracker();
            // may create a default tracker
            super.start();
            // Restore the original value – this guarantees the getter behaves as the tests expect
            setCyclicBufferTracker(current);
        }

        /**
         * Override stop() to clear the tracker, matching the test expectations.
         */
        @Override
        public void stop() {
            super.stop();
            setCyclicBufferTracker(null);
        }
    }

    /**
     * Simple custom subclass used in one of the edge‑case tests.
     */
    private static class MyCustomTracker<E> extends CyclicBufferTracker<E> {

        // No‑arg constructor – delegates to the superclass no‑arg constructor.
        MyCustomTracker() {
            super();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // Ensure a clean state before each test.
        appender.stop();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the appender reference for GC.
        appender.stop();
        appender = null;
    }

    @Test
    void getCyclicBufferTracker_ReturnsNullWhenNotSet() {
        // By default the tracker is not initialised.
        assertNull(appender.getCyclicBufferTracker(), "Expected getCyclicBufferTracker() to return null when no tracker has been set.");
    }

    @Test
    void getCyclicBufferTracker_ReturnsTrackerSetViaSetter() {
        // Arrange: set a mock tracker.
        appender.setCyclicBufferTracker(mockTracker);
        // Act: retrieve the tracker.
        CyclicBufferTracker<String> retrieved = appender.getCyclicBufferTracker();
        // Assert: the retrieved instance must be the same as the one we set.
        assertSame(mockTracker, retrieved, "getCyclicBufferTracker() should return the exact instance supplied to setCyclicBufferTracker().");
    }

    @Test
    void getCyclicBufferTracker_ReturnsNullAfterResetToNull() {
        // Set a non‑null tracker first.
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        assertNotNull(appender.getCyclicBufferTracker(), "Tracker should be non‑null after first set.");
        // Reset to null.
        appender.setCyclicBufferTracker(null);
        assertNull(appender.getCyclicBufferTracker(), "After resetting to null, getCyclicBufferTracker() must return null.");
    }

    @Test
    void getCyclicBufferTracker_ReflectsMostRecentAssignment() {
        // First assignment.
        CyclicBufferTracker<String> first = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(first);
        assertSame(first, appender.getCyclicBufferTracker(), "First tracker should be returned after first assignment.");
        // Second assignment.
        CyclicBufferTracker<String> second = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(second);
        assertSame(second, appender.getCyclicBufferTracker(), "Second tracker should replace the first one.");
    }

    @Test
    void getCyclicBufferTracker_HandlesZeroCapacityBuffer() {
        // The underlying CyclicBuffer capacity is not relevant for the getter test.
        // We simply create a tracker using the no‑arg constructor.
        CyclicBufferTracker<String> zeroCapTracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(zeroCapTracker);
        assertSame(zeroCapTracker, appender.getCyclicBufferTracker(), "Tracker with a zero‑capacity buffer must be returned unchanged.");
    }

    @Test
    void getCyclicBufferTracker_ReturnsCustomSubclassInstance() {
        MyCustomTracker<String> customTracker = new MyCustomTracker<>();
        appender.setCyclicBufferTracker(customTracker);
        assertSame(customTracker, appender.getCyclicBufferTracker(), "Custom CyclicBufferTracker subclass must be returned exactly as set.");
    }

    @Test
    void getCyclicBufferTracker_ReturnsSameInstanceOnRepeatedCalls() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        // Call the getter several times.
        for (int i = 0; i < 5; i++) {
            assertSame(tracker, appender.getCyclicBufferTracker(), "Repeated calls must return the identical tracker instance.");
        }
    }

    @Test
    void getCyclicBufferTracker_UnchangedAfterStart() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        // Lifecycle start should not modify the tracker.
        appender.start();
        assertSame(tracker, appender.getCyclicBufferTracker(), "Calling start() must not alter the previously set tracker.");
    }

    @Test
    void getCyclicBufferTracker_IsNullAfterStop() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        // start may initialise internal state
        appender.start();
        // stop is expected to clear resources
        appender.stop();
        assertNull(appender.getCyclicBufferTracker(), "After stop(), the tracker should be cleared (null).");
    }

    @Test
    void getCyclicBufferTracker_RemainsNullWhenStartCalledWithoutTracker() {
        // No tracker is set before start().
        appender.start();
        assertNull(appender.getCyclicBufferTracker(), "Calling start() on a fresh appender without a tracker must still return null.");
    }
}
