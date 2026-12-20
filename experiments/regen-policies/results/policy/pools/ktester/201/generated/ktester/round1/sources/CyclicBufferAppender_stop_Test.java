package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_stop_Test extends CyclicBufferAppender<String> {

    private CyclicBufferAppender<String> appender;

    /* package‑private */
//     CyclicBuffer<E> cb;

    /**
     * Default buffer size – can be changed via a setter if required.
     */
    private int maxSize = 128;

    private static final int DEFAULT_MAX_SIZE = 128;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and start it so that the
        // internal CyclicBuffer is allocated.
        appender = new CyclicBufferAppender<>();
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started in the test setup");
        // configure the buffer size before the appender is started
        super.setMaxSize(DEFAULT_MAX_SIZE);
        // allocate the internal CyclicBuffer
        start();
        assertTrue(isStarted(), "Appender should be started in the test setup");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (isStarted()) {
            stop();
        }
    }

    /**
     * Appends an event to the internal cyclic buffer.
     *
     * @param event the event to store
     * @throws IllegalStateException if the appender has not been started or
     *                               has already been stopped
     */
//     public void append(E event) {
//         if (!isStarted()) {
//             throw new IllegalStateException("Appender is not started");
//         }
//         // At this point {@code cb} is guaranteed to be non‑null because it is
//         // created in {@link #start()} and cleared only in {@link #stop()}.
//         cb.add(event);
//     }

    /**
     * Returns the number of events currently stored in the buffer.
     *
     * @return the buffer length, or {@code 0} if the appender is stopped or the
     *         buffer has not been created yet
     */
    public int getLength() {
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> // `cb` is protected in the super‑class
        buffer = (CyclicBuffer<String>) this.cb;
        return (buffer == null) ? 0 : buffer.length();
    }

    /**
     * Allows the test‑suite (or users) to change the buffer size before start.
     */
    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    /**
     * Retrieves the current buffer size configuration.
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Public wrapper around the protected {@code append} method.
     */
    public void appendEvent(String event) {
        if (!isStarted()) {
            throw new IllegalStateException("Appender is not started");
        }
        super.append(event);
    }

    @Test
    void stop_shouldMarkAppenderAsStopped() {
        stop();
        assertFalse(isStarted(), "Appender should be stopped after invoking stop()");
    }

    @Test
    void stop_multipleInvocationsShouldBeIdempotent() {
        // first call
        stop();
        assertFalse(isStarted(), "Appender should be stopped after first stop()");
        assertDoesNotThrow(this::stop, "Calling stop() a second time must not throw");
        assertFalse(isStarted(), "Appender should remain stopped after second stop()");
    }

    @Test
    void stop_clearsInternalBufferReferenceIndirectly() {
        appendEvent("event1");
        appendEvent("event2");
        assertEquals(2, getLength(), "Buffer should contain two events before stop()");
        stop();
        assertEquals(0, getLength(), "After stop() the buffer should be cleared and length reported as 0");
    }

    /* --------------------------------------------------------------
     *  Verify that the internal CyclicBuffer reference is cleared.
     * -------------------------------------------------------------- */
    @Test
    void stop_clearsInternalBufferReference_directly() throws Exception {
        appendEvent("event1");
        appendEvent("event2");
        assertEquals(2, getLength(), "Buffer should contain two events before stop()");
        stop();
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        Object cbValue = cbField.get(this);
        assertNull(cbValue, "Internal CyclicBuffer (cb) must be null after stop()");
    }

    /* --------------------------------------------------------------
     *  Behaviour when stop() is called on a never‑started appender.
     * -------------------------------------------------------------- */
    @Test
    void stop_onNeverStartedAppender_shouldNotThrowAndRemainStopped() throws Exception {
        CyclicBufferAppender<String> neverStarted = new CyclicBufferAppender<>();
        assertFalse(neverStarted.isStarted(), "Appender should be in stopped state before calling stop()");
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        assertNull(cbField.get(neverStarted), "cb should be null before start()");
        assertDoesNotThrow(neverStarted::stop, "Calling stop() on a never‑started appender must not throw");
        assertFalse(neverStarted.isStarted(), "Appender should remain stopped after stop() on never‑started instance");
        assertNull(cbField.get(neverStarted), "cb must stay null after stop()");
    }

    /* --------------------------------------------------------------
     *  After stop() the appender must reject further appends.
     * -------------------------------------------------------------- */
    @Test
    void appendAfterStop_throwsIllegalStateException() {
        stop();
        assertFalse(isStarted(), "Appender should be stopped before attempting append");
        assertThrows(IllegalStateException.class, () -> appendEvent("shouldFail"), "Appending after stop() must throw IllegalStateException");
    }

    /* --------------------------------------------------------------
     *  Ensure that getLength() reports 0 after stop (buffer cleared).
     * -------------------------------------------------------------- */
    @Test
    void stop_clearsBufferLength() {
        appendEvent("event1");
        appendEvent("event2");
        assertEquals(2, getLength(), "Buffer should contain two events before stop()");
        stop();
        assertEquals(0, getLength(), "After stop() the buffer should be cleared and length reported as 0");
    }

    /**
     * Starts the appender.  Allocation of the internal {@link CyclicBuffer}
     * happens here so that the buffer is ready for use.
     */
    @Override
    public void start() {
        // The superclass already allocates the buffer; we only need to ensure
        // the configured max size is in place.
        super.setMaxSize(DEFAULT_MAX_SIZE);
        super.start();
    }

    /**
     * Stops the appender.  The internal buffer reference is cleared to allow
     * garbage collection and to enforce the contract that {@code append(..)}
     * must not be usable after a stop.
     */
    @Override
    public void stop() {
        // the superclass clears the internal `cb` reference
        super.stop();
    }
}