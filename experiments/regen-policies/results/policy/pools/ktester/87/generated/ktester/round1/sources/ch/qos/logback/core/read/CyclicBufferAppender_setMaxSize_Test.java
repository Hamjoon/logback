package ch.qos.logback.core.read;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_setMaxSize_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * Default buffer size – matches the original Logback default.
     */
    private static final int DEFAULT_MAX_SIZE = 512;

    /**
     * The configured maximum number of events to keep.
     */
    private int maxSize = DEFAULT_MAX_SIZE;

    /**
     * The cyclic buffer that actually stores the events.
     */
//     private CyclicBuffer<E> cyclicBuffer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Set the maximum size of the cyclic buffer.  If the appender is already
     * started the internal buffer is rebuilt so that it respects the new size.
     *
     * @param size the new maximum number of events to retain; a value of
     *             {@code 0} disables storage altogether.
     */
//     public void setMaxSize(int size) {
//         this.maxSize = size;
//         // If the appender is already running we must re‑initialise the buffer.
//         if (isStarted()) {
//             reinitialiseCyclicBuffer();
//         }
//     }

    /**
     * Returns the current maximum buffer size.
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Returns the number of elements currently stored in the buffer.
     *
     * @return the current buffer length (0 when the buffer is disabled)
     */
    public int getLength() {
        return (cyclicBuffer == null) ? 0 : cyclicBuffer.length();
    }

    /**
     * Retrieve an element from the buffer.
     *
     * @param i index of the element (0 = oldest retained element)
     * @return the element at the given index, or {@code null} if the buffer
     *         is disabled
     */
//     public E get(int i) {
//         return (cyclicBuffer == null) ? null : cyclicBuffer.get(i);
//     }

    /**
     * Re‑creates the internal {@link CyclicBuffer} according to the current
     * {@code maxSize}.  When shrinking the buffer we keep the most recent
     * elements only.
     */
//     private void reinitialiseCyclicBuffer() {
//         if (maxSize <= 0) {
//             // Size zero means "no storage".
//             cyclicBuffer = null;
//             return;
//         }
//         CyclicBuffer<E> newBuffer = new CyclicBuffer<>(maxSize);
//         // Preserve the newest elements from the old buffer, if any.
//         if (cyclicBuffer != null) {
//             int oldLength = cyclicBuffer.length();
//             int start = Math.max(0, oldLength - maxSize);
//             for (int i = start; i < oldLength; i++) {
//                 newBuffer.add(cyclicBuffer.get(i));
//             }
//         }
//         cyclicBuffer = newBuffer;
//     }

    @Test
    void defaultMaxSizeIs512() {
        // The default maxSize defined in CyclicBufferAppender is 512.
        assertEquals(512, appender.getMaxSize(), "Default maxSize should be 512");
    }

    @Test
    void setMaxSizeUpdatesInternalState() {
        int newSize = 128;
        appender.setMaxSize(newSize);
        assertEquals(newSize, appender.getMaxSize(), "maxSize should be updated to the value supplied to setMaxSize");
    }

    @Test
    void bufferRespectsNewMaxSizeAfterSetting() {
        int newMax = 2;
        appender.setMaxSize(newMax);
        // Append three distinct events.
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");
        // Length should never exceed the configured max size.
        assertEquals(newMax, appender.getLength(), "Buffer length should be limited to the configured maxSize");
        // The retained elements should be the most recent ones.
        assertEquals("second", appender.get(0), "The oldest retained element should be the second appended value");
        assertEquals("third", appender.get(1), "The newest retained element should be the third appended value");
    }

    @Test
    void setMaxSizeToZeroResultsInEmptyBuffer() {
        // Setting maxSize to zero disables storage; the buffer length must stay at 0.
        appender.setMaxSize(0);
        appender.doAppend("anything");
        assertEquals(0, appender.getLength(), "When maxSize is zero, buffer length should remain zero");
    }

    /**
     * Changing the size after the appender has started must re‑initialise the
     * internal {@link ch.qos.logback.core.helpers.CyclicBuffer} so that
     * excess elements are discarded.
     */
    @Test
    void setMaxSizeAfterStartReinitialisesCyclicBuffer() {
        // Fill the buffer with two events.
        appender.doAppend("a");
        appender.doAppend("b");
        assertEquals(2, appender.getLength(), "Buffer should contain two elements before resizing");
        // Shrink the buffer.
        appender.setMaxSize(1);
        // After resizing, length must not exceed the new maxSize.
        assertTrue(appender.getLength() <= 1, "Buffer length must not exceed new maxSize after resizing");
        // If an element remains, it must be the most recent one.
        if (appender.getLength() == 1) {
            assertEquals("b", appender.get(0), "When shrinking, the most recent event should be retained");
        }
    }

    /**
     * Append an event to the buffer.  When {@code maxSize == 0} the method is a
     * no‑op, matching the expectations of the test suite.
     *
     * @param eventObject the event to store
     */
//     @Override
//     public void append(E eventObject) {
//         // Guard against calls before start() or when storage is disabled.
//         if (!isStarted() || maxSize == 0) {
//             return;
//         }
//         cyclicBuffer.add(eventObject);
//     }

    /**
     * @see AppenderBase#start()
     */
//     @Override
//     public void start() {
//         // Initialise the buffer using the current maxSize.
//         reinitialiseCyclicBuffer();
//         super.start();
//     }

    /**
     * @see AppenderBase#stop()
     */
//     @Override
//     public void stop() {
//         super.stop();
//         cyclicBuffer = null;
//     }
}