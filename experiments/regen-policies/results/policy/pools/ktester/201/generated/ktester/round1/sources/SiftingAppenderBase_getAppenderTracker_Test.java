package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getAppenderTracker_Test {

    // system under test
    private TestSiftingAppenderBase sut;

    @Mock
    private AppenderTracker<Object> // mocked dependency
    mockTracker;

    @Mock
    private Discriminator<Object> // required for start()
    mockDiscriminator;

    @Mock
    private AppenderFactory<Object> // required for start()
    mockFactory;

    /**
     * Minimal concrete implementation required for instantiation.
     */
    private static class TestSiftingAppenderBase extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // no‑op for testing
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sut = new TestSiftingAppenderBase();
        // Do NOT pre‑populate the protected field here.
        // Individual tests will set sut.appenderTracker explicitly when needed.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        sut = null;
    }

    @Test
    void getAppenderTracker_returnsConfiguredTracker() {
        // GIVEN – inject a mock tracker via the protected field
        sut.appenderTracker = mockTracker;
        // WHEN
        AppenderTracker<Object> result = sut.getAppenderTracker();
        // THEN
        assertSame(mockTracker, result, "getAppenderTracker() should return the tracker that was injected");
    }

    @Test
    void getAppenderTracker_returnsNullWhenNotSet() {
        // GIVEN
        // explicitly clear the field
        sut.appenderTracker = null;
        // WHEN
        AppenderTracker<Object> result = sut.getAppenderTracker();
        // THEN
        assertNull(result, "If no tracker is set, getAppenderTracker() should return null");
    }

    @Test
    void getAppenderTracker_returnsNullWhenNeverSet() {
        // GIVEN – a freshly created instance (setupBeforeEach already did this)
        // WHEN
        AppenderTracker<Object> result = sut.getAppenderTracker();
        // THEN
        assertNull(result, "A newly created SiftingAppenderBase should have a null appenderTracker");
    }

    @Test
    void getAppenderTracker_isNonNullAfterStart() {
        // GIVEN – configure the mandatory collaborators for start()
        sut.setDiscriminator(mockDiscriminator);
        sut.setAppenderFactory(mockFactory);
        // (timeout, maxAppenderCount and siftModel keep their defaults)
        // WHEN
        // should initialise appenderTracker internally
        sut.start();
        // THEN
        AppenderTracker<Object> tracker = sut.getAppenderTracker();
        assertNotNull(tracker, "After start() the appenderTracker should be instantiated and non‑null");
    }

    @Test
    void getAppenderTracker_remainsNonNullAfterStop() {
        // GIVEN – start the appender so that a tracker is created
        sut.setDiscriminator(mockDiscriminator);
        sut.setAppenderFactory(mockFactory);
        sut.start();
        AppenderTracker<Object> trackerAfterStart = sut.getAppenderTracker();
        assertNotNull(trackerAfterStart, "Pre‑condition: tracker must be non‑null after start()");
        // WHEN
        // stop should not nullify the tracker
        sut.stop();
        // THEN
        AppenderTracker<Object> trackerAfterStop = sut.getAppenderTracker();
        assertNotNull(trackerAfterStop, "After stop() the appenderTracker should still be non‑null");
        // It is expected (by Logback's contract) that the same instance is retained.
        assertSame(trackerAfterStart, trackerAfterStop, "The same AppenderTracker instance should be retained after stop()");
    }
}
