package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_reset_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        appender = new CyclicBufferAppender<>();
        // By default the appender is started so that it can accept events.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may hold.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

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
        // ensure stopped before re‑configuring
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
