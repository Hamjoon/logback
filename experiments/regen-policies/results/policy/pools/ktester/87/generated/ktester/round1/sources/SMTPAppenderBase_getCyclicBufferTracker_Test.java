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
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getCyclicBufferTracker_Test {

    private TestSMTPAppender appender;

    @Mock
    private CyclicBufferTracker<Object> mockTracker;

    /**
     * Minimal concrete implementation of the abstract class
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for testing
        }
    }

    /**
     * Simple mutable tracker used for the "mutation visibility" test.
     * It records added objects in a public list.
     */
    private static class MutableTracker<E> extends CyclicBufferTracker<E> {

        final List<E> recorded = new ArrayList<>();

        public MutableTracker() {
            // The superclass has a no‑arg constructor in Logback.
            super();
        }

        /**
         * Simulate a mutation that a real tracker might expose.
         */
        public void add(E e) {
            recorded.add(e);
        }

        public List<E> getRecorded() {
            return recorded;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender reference is cleared between tests
        appender = null;
    }

    @Test
    void getCyclicBufferTracker_returnsNullWhenNotSet() {
        // By default the tracker is not initialised
        assertNull(appender.getCyclicBufferTracker(), "Expected getCyclicBufferTracker() to return null when no tracker has been set");
    }

    @Test
    void getCyclicBufferTracker_returnsTrackerAfterSettingIt() {
        // Arrange
        appender.setCyclicBufferTracker(mockTracker);
        // Act
        CyclicBufferTracker<Object> returned = appender.getCyclicBufferTracker();
        // Assert
        assertNotNull(returned, "Tracker should not be null after being set");
        assertSame(mockTracker, returned, "Returned tracker should be the same instance that was set");
    }

    @Test
    void overwriteCbTracker_returnsMostRecentTracker() {
        // First tracker
        CyclicBufferTracker<Object> first = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(first);
        assertSame(first, appender.getCyclicBufferTracker(), "Initial tracker should be returned after first set");
        // Second (different) tracker
        CyclicBufferTracker<Object> second = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(second);
        // Verify that the getter now returns the second instance
        CyclicBufferTracker<Object> returned = appender.getCyclicBufferTracker();
        assertSame(second, returned, "Getter must return the most recently set tracker");
        assertNotSame(first, returned, "Returned tracker must not be the earlier instance");
    }

    @Test
    void setterWithNull_resetsTrackerToNull() {
        // Set a non‑null tracker first
        appender.setCyclicBufferTracker(mockTracker);
        assertNotNull(appender.getCyclicBufferTracker(), "Precondition: tracker should be non‑null");
        // Now set null
        appender.setCyclicBufferTracker(null);
        assertNull(appender.getCyclicBufferTracker(), "After setting null, getCyclicBufferTracker() must return null");
    }

    @Test
    void getterIdempotence_multipleCallsReturnSameInstance() {
        appender.setCyclicBufferTracker(mockTracker);
        CyclicBufferTracker<Object> firstCall = appender.getCyclicBufferTracker();
        CyclicBufferTracker<Object> secondCall = appender.getCyclicBufferTracker();
        CyclicBufferTracker<Object> thirdCall = appender.getCyclicBufferTracker();
        assertSame(firstCall, secondCall, "First and second calls should return identical reference");
        assertSame(secondCall, thirdCall, "Second and third calls should return identical reference");
    }

    @Test
    void trackerUnchangedAfterStart() {
        // Arrange: set a custom tracker before start()
        CyclicBufferTracker<Object> custom = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(custom);
        // Act: start the appender (the minimal subclass does not override start)
        appender.start();
        // Assert: the tracker reference must be unchanged
        assertSame(custom, appender.getCyclicBufferTracker(), "Tracker should remain the same instance after start()");
    }

    @Test
    void trackerUnchangedAfterStop() {
        // Arrange: set a custom tracker and start the appender
        CyclicBufferTracker<Object> custom = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(custom);
        appender.start();
        // Act: stop the appender
        appender.stop();
        // Assert: the tracker reference must still be the same
        assertSame(custom, appender.getCyclicBufferTracker(), "Tracker should remain unchanged after stop()");
    }

    @Test
    void trackerMutationVisibility_reflectedThroughGetter() {
        // Create a mutable tracker and set it
        MutableTracker<Object> mutableTracker = new MutableTracker<>();
        appender.setCyclicBufferTracker(mutableTracker);
        // Mutate the tracker directly
        Object dummyEvent = new Object();
        mutableTracker.add(dummyEvent);
        // Retrieve the tracker via the getter and verify the mutation is visible
        CyclicBufferTracker<Object> retrieved = appender.getCyclicBufferTracker();
        assertSame(mutableTracker, retrieved, "Getter must return the exact mutable tracker instance that was set");
        // Cast back to MutableTracker to inspect the internal state
        @SuppressWarnings("unchecked")
        MutableTracker<Object> casted = (MutableTracker<Object>) retrieved;
        assertTrue(casted.getRecorded().contains(dummyEvent), "Mutations performed on the original tracker must be observable through the getter");
    }
}
