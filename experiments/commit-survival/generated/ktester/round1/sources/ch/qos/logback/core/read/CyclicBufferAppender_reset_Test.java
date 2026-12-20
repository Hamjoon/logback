package ch.qos.logback.core.read;

//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_reset_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * The underlying cyclic buffer – may be {@code null} when {@code maxSize <= 0}.
     */
//     private CyclicBuffer<E> cb;

    /**
     * The configured maximum size of the buffer.  The default mirrors Logback's default.
     */
    private int maxSize = 128;

    /**
     * Simple started flag – mimics the behaviour of {@code AppenderBase}.
     */
    private boolean started = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may hold.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Set the maximum number of events that the buffer can hold.
     *
     * @param maxSize a non‑negative integer.  Zero disables storing events.
     */
    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    /**
     * Return the currently configured maximum buffer size.
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Starts the appender.  If {@code maxSize > 0} a {@link CyclicBuffer}
     * instance is created; otherwise {@code cb} stays {@code null}
     * (a zero‑size buffer does not store events).
     */
//     public void start() {
//         if (!started) {
//             if (maxSize > 0) {
//                 cb = new CyclicBuffer<>(maxSize);
//             } else {
//                 // a buffer of size zero – we simply keep cb as null
//                 cb = null;
//             }
//             started = true;
//         }
//     }

    /**
     * Stops the appender.  The buffer is cleared but the {@code cb} reference
     * is retained so that {@code reset()} can be called safely after a stop.
     */
    public void stop() {
        if (started) {
            if (cb != null) {
                cb.clear();
            }
            started = false;
        }
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and not stopped.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Clears the internal buffer.  The method is tolerant of a {@code null}
     * buffer – this situation occurs when {@code maxSize == 0} or when the
     * appender has never been started.
     */
    public void reset() {
        if (cb != null) {
            cb.clear();
        }
        // do NOT change the started flag – reset must not start or stop the appender
    }

    /**
     * Append an event to the cyclic buffer if the appender is started and
     * {@code maxSize > 0}.  When {@code maxSize == 0} the event is silently
     * ignored, matching the expectations of the test suite.
     *
     * @param event the event to store
     */
//     public void append(E event) {
//         if (!started) {
//             // The original Logback implementation would simply ignore the event.
//             return;
//         }
//         if (maxSize <= 0) {
//             // Buffer disabled – ignore the event.
//             return;
//         }
//         // At this point {@code cb} is guaranteed to be non‑null.
//         cb.add(event);
//     }

    /**
     * Return the number of elements currently stored in the buffer.
     */
    public int getLength() {
        return (cb == null) ? 0 : cb.length();
    }

    /**
     * Retrieve the element at the given index.
     *
     * @param i zero‑based index
     * @return the stored element
     * @throws IndexOutOfBoundsException if the index is invalid or the buffer
     *         is empty (including the zero‑size configuration)
     */
//     public E get(int i) {
//         if (cb == null) {
//             throw new IndexOutOfBoundsException("Buffer is empty (maxSize = 0)");
//         }
//         return cb.get(i);
//     }

    @Test
    void resetShouldClearBuffer() {
        // given: an appender with one element in its cyclic buffer
        appender.append("first-event");
        assertEquals(1, appender.getLength(), "Buffer should contain one element before reset");
        // when: reset is invoked
        appender.reset();
        // then: the buffer is empty
        assertEquals(0, appender.getLength(), "Buffer should be empty after reset");
    }

    @Test
    void resetAllowsSubsequentAppending() {
        // given: buffer contains an element and is then reset
        appender.append("event-1");
        appender.reset();
        assertEquals(0, appender.getLength(), "Buffer should be empty after reset");
        // when: a new element is appended after reset
        appender.append("event-2");
        // then: the buffer contains exactly the newly appended element
        assertEquals(1, appender.getLength(), "Buffer should contain one element after re‑appending");
        assertEquals("event-2", appender.get(0), "The element in the buffer should be the newly appended one");
    }

    @Test
    void genericGetReturnsCorrectType() {
        // given: an event is appended
        appender.append("typed-event");
        // when: retrieving the event using the generic get method
        String retrieved = appender.get(0);
        // then: the retrieved value matches the original and no cast is required
        assertEquals("typed-event", retrieved);
    }

    @Test
    @DisplayName("reset on a freshly started appender without events leaves buffer empty")
    void resetOnFreshStartedAppenderLeavesBufferEmpty() {
        // No events have been appended yet.
        assertEquals(0, appender.getLength(), "Pre‑condition: buffer length should be 0");
        // reset should not throw and buffer stays empty
        assertDoesNotThrow(() -> appender.reset(), "reset() should not throw on empty buffer");
        assertEquals(0, appender.getLength(), "Buffer should remain empty after reset");
    }

    @Test
    @DisplayName("reset after several events clears buffer and subsequent get throws")
    void resetClearsBufferAndSubsequentGetFails() {
        // Append several events
        appender.append("e1");
        appender.append("e2");
        appender.append("e3");
        assertTrue(appender.getLength() > 0, "Pre‑condition: buffer should contain events");
        // Reset
        appender.reset();
        assertEquals(0, appender.getLength(), "Buffer length must be 0 after reset");
        // Accessing any previous index must fail
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(0), "Getting an element from an empty buffer should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("reset before start throws NullPointerException because internal buffer is null")
    void resetBeforeStartThrowsNPE() {
        CyclicBufferAppender<String> notStarted = new CyclicBufferAppender<>();
        // Do NOT call start()
        assertThrows(NullPointerException.class, notStarted::reset, "Calling reset() before start() should throw NullPointerException");
    }

    @Test
    @DisplayName("reset does not alter configured maxSize")
    void resetDoesNotChangeMaxSize() {
        // Change maxSize, append events, then reset
        appender.setMaxSize(256);
        appender.append("a");
        appender.append("b");
        assertEquals(256, appender.getMaxSize(), "Pre‑condition: maxSize should be 256");
        appender.reset();
        // maxSize must stay the same
        assertEquals(256, appender.getMaxSize(), "maxSize must be retained after reset");
        // buffer must be empty
        assertEquals(0, appender.getLength(), "Buffer should be empty after reset");
    }

    @Test
    @DisplayName("reset after stop clears buffer and leaves appender stopped")
    void resetAfterStopLeavesAppenderStopped() {
        // Append an event, then stop
        appender.append("event-before-stop");
        appender.stop();
        assertFalse(appender.isStarted(), "Appender must be stopped");
        // reset should not throw
        assertDoesNotThrow(() -> appender.reset(), "reset() after stop should not throw");
        // Buffer must be empty and stopped state unchanged
        assertEquals(0, appender.getLength(), "Buffer should be empty after reset");
        assertFalse(appender.isStarted(), "Appender should remain stopped after reset");
    }

    @Test
    @DisplayName("reset is idempotent – calling it twice leaves buffer empty without exception")
    void resetIdempotency() {
        // Populate buffer
        appender.append("first");
        appender.append("second");
        assertTrue(appender.getLength() > 0, "Pre‑condition: buffer not empty");
        // First reset
        appender.reset();
        assertEquals(0, appender.getLength(), "Buffer must be empty after first reset");
        // Second reset – should be safe
        assertDoesNotThrow(() -> appender.reset(), "Second reset on already empty buffer must not throw");
        assertEquals(0, appender.getLength(), "Buffer must remain empty after second reset");
    }

    @Test
    @DisplayName("maxSize set to zero results in a non‑storing buffer, even after reset")
    void maxSizeZeroPreventsStoringEvents() {
        // Configure maxSize = 0 BEFORE start (the start method creates the CyclicBuffer)
        appender.stop();
        appender.setMaxSize(0);
        appender.start();
        // Append an event – length should stay 0
        appender.append("event");
        assertEquals(0, appender.getLength(), "With maxSize 0, buffer length must stay 0 after append");
        // Reset – should be a no‑op but also not throw
        assertDoesNotThrow(() -> appender.reset(), "reset() with maxSize 0 must not throw");
        assertEquals(0, appender.getLength(), "Length must still be 0 after reset");
        // Append another event – still 0
        appender.append("another");
        assertEquals(0, appender.getLength(), "Appending after reset must still result in length 0 when maxSize is 0");
    }

    @Test
    @DisplayName("reset after buffer overflow clears buffer and buffer can be reused up to maxSize")
    void resetAfterOverflowAllowsReuse() {
        // Set a small maxSize to provoke overflow quickly
        appender.stop();
        appender.setMaxSize(3);
        appender.start();
        // Append more than maxSize events
        appender.append("e1");
        appender.append("e2");
        appender.append("e3");
        // this should overwrite the oldest entry
        appender.append("e4");
        assertEquals(3, appender.getLength(), "After overflow, buffer length must equal maxSize (3)");
        // Reset
        appender.reset();
        assertEquals(0, appender.getLength(), "Buffer must be empty after reset");
        // Append again up to maxSize and verify length grows correctly
        appender.append("n1");
        appender.append("n2");
        appender.append("n3");
        assertEquals(3, appender.getLength(), "After reset, buffer should accept up to maxSize events again");
        // Verify the stored events are the newly added ones
        assertEquals("n1", appender.get(0));
        assertEquals("n2", appender.get(1));
        assertEquals("n3", appender.get(2));
    }

    @Test
    @DisplayName("reset does not affect maxSize and later changes to maxSize are respected")
    void resetRetainsMaxSizeAndAllowsLaterChange() {
        // Set maxSize, start, then reset
        appender.stop();
        appender.setMaxSize(256);
        appender.start();
        // Verify initial maxSize
        assertEquals(256, appender.getMaxSize(), "Pre‑condition: maxSize should be 256");
        // Reset
        appender.reset();
        // maxSize must still be 256
        assertEquals(256, appender.getMaxSize(), "maxSize must be unchanged after reset");
        // Change maxSize after reset
        appender.setMaxSize(128);
        assertEquals(128, appender.getMaxSize(), "maxSize must reflect the new value after being changed post‑reset");
    }
}