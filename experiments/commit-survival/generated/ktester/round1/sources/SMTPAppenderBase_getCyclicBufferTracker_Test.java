package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.mail.internet.InternetAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getCyclicBufferTracker_Test {

    private TestSMTPAppender<Object> appender;

    /**
     * Concrete subclass used only for testing the protected members of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // No‑op for test
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<E> makeSubjectLayout(String subjectStr) {
            // Not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // No‑op for test
        }
    }

    /**
     * Simple concrete subclass of {@link CyclicBufferTracker} to test type preservation.
     */
    private static class MyCyclicBufferTracker extends CyclicBufferTracker<Object> {
        // No explicit constructor is required – the superclass provides a no‑arg constructor.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() is invoked in future extensions.
        appender.stop();
    }

    @Test
    void getCyclicBufferTracker_returnsNullWhenNotSet() {
        // Given: a freshly created appender with no tracker set
        // When:
        CyclicBufferTracker<Object> tracker = appender.getCyclicBufferTracker();
        // Then:
        assertNull(tracker, "Tracker should be null when not configured");
    }

    @Test
    void setCyclicBufferTracker_thenGetCyclicBufferTracker_returnsSameInstance() {
        // Given:
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = mock(CyclicBufferTracker.class);
        // When:
        appender.setCyclicBufferTracker(mockTracker);
        // Then:
        assertSame(mockTracker, appender.getCyclicBufferTracker(), "Getter should return the exact instance that was set via the setter");
    }

    @Test
    void setCyclicBufferTracker_twice_lastAssignmentWins() {
        // Given two distinct trackers
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> first = mock(CyclicBufferTracker.class);
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> second = mock(CyclicBufferTracker.class);
        // When: assign first, then second
        appender.setCyclicBufferTracker(first);
        appender.setCyclicBufferTracker(second);
        // Then: getter reflects the most recent assignment
        assertSame(second, appender.getCyclicBufferTracker(), "Getter must return the second (most recent) tracker");
    }

    @Test
    void setCyclicBufferTracker_withSubclass_preservesConcreteType() {
        // Given a concrete subclass instance
        MyCyclicBufferTracker myTracker = new MyCyclicBufferTracker();
        // When:
        appender.setCyclicBufferTracker(myTracker);
        // Then:
        CyclicBufferTracker<Object> returned = appender.getCyclicBufferTracker();
        assertSame(myTracker, returned, "Getter should return the same subclass instance that was set");
        assertTrue(returned instanceof MyCyclicBufferTracker, "Returned instance must retain its concrete subclass type");
    }

    @Test
    void setCyclicBufferTracker_nullAssignmentClearsField() {
        // Given a non‑null tracker initially set
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> initial = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(initial);
        // When: explicitly set to null
        appender.setCyclicBufferTracker(null);
        // Then:
        assertNull(appender.getCyclicBufferTracker(), "Getter should return null after an explicit null assignment");
    }

    @Test
    void setCyclicBufferTracker_idempotentRepeatedAssignment() {
        // Given a single tracker instance
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> shared = mock(CyclicBufferTracker.class);
        // When: assign the same instance twice
        appender.setCyclicBufferTracker(shared);
        appender.setCyclicBufferTracker(shared);
        // Then:
        assertSame(shared, appender.getCyclicBufferTracker(), "Repeated identical assignments must leave the same instance in place");
    }

    @Test
    void getCyclicBufferTracker_multipleCallsWhenNeverSet_alwaysNull() {
        // When & Then: call getter several times without any prior set
        assertNull(appender.getCyclicBufferTracker(), "First call should return null");
        assertNull(appender.getCyclicBufferTracker(), "Second call should still return null");
        assertNull(appender.getCyclicBufferTracker(), "Third call should still return null");
    }

    @Test
    void lifecycleStartStop_doesNotResetTracker() {
        // Given a tracker set before lifecycle methods
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> tracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(tracker);
        // When: start and then stop the appender
        // start() is safe even without full configuration for this test
        appender.start();
        appender.stop();
        // Then: the tracker reference must be unchanged
        assertSame(tracker, appender.getCyclicBufferTracker(), "Lifecycle methods must not alter the tracker field");
    }

    @Test
    void concurrentSetCyclicBufferTracker_lastWriteIsOneOfTheTwoInstances() throws Exception {
        // Given two distinct tracker instances
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> trackerA = mock(CyclicBufferTracker.class);
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> trackerB = mock(CyclicBufferTracker.class);
        // Synchronisation aid to start both threads at the same time
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable setA = () -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                appender.setCyclicBufferTracker(trackerA);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable setB = () -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                appender.setCyclicBufferTracker(trackerB);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(setA);
        Thread t2 = new Thread(setB);
        t1.start();
        t2.start();
        // Wait until both threads are ready
        assertTrue(readyLatch.await(1, TimeUnit.SECONDS), "Threads did not become ready in time");
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        // Then: the final value must be one of the two (non‑null)
        CyclicBufferTracker<Object> result = appender.getCyclicBufferTracker();
        assertNotNull(result, "Resulting tracker must not be null after concurrent writes");
        assertTrue(result == trackerA || result == trackerB, "Result should be either trackerA or trackerB");
    }
}
