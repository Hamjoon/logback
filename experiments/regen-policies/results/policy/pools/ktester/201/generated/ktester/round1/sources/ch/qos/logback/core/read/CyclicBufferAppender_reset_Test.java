package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_reset_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh CyclicBufferAppender that has been started
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the appender after each test
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void resetShouldClearTheCyclicBuffer() {
        // WHEN: an event is appended
        appender.append("foobar");
        assertEquals(1, appender.getLength(), "Buffer should contain one element after append");
        // AND: reset is invoked
        appender.reset();
        // THEN: the buffer should be empty
        assertEquals(0, appender.getLength(), "Buffer should be empty after reset");
    }

    /**
     * Group: resetClearsBuffer
     *
     * <p>Append three events, verify they are stored, call {@code reset()},
     * then verify the buffer is empty and that {@code get(i)} no longer returns
     * a valid element (either {@code null} or throws {@link IndexOutOfBoundsException}).</p>
     */
    @Test
    void resetClearsBuffer_andGetReturnsNullOrThrows() {
        // Append three distinct events
        appender.append("event1");
        appender.append("event2");
        appender.append("event3");
        // Verify length and content before reset
        assertEquals(3, appender.getLength(), "Length should be 3 before reset");
        assertEquals("event1", appender.get(0));
        assertEquals("event2", appender.get(1));
        assertEquals("event3", appender.get(2));
        // Perform reset
        appender.reset();
        // Buffer must be empty
        assertEquals(0, appender.getLength(), "Length should be 0 after reset");
        // After reset, get(0) should either return null or throw an exception.
        // We accept both behaviours because the underlying CyclicBuffer
        // implementation may choose either.
        try {
            String result = appender.get(0);
            assertNull(result, "After reset, get(0) should return null");
        } catch (IndexOutOfBoundsException ex) {
            // Expected alternative behaviour – test passes.
        }
    }

    /**
     * Group: subsequent appends work after reset
     *
     * <p>Append two events, reset the buffer, then append another event.
     * Verify that the buffer contains only the newly appended event.</p>
     */
    @Test
    void subsequentAppendsWorkAfterReset() {
        // Append two events before reset
        appender.append("first");
        appender.append("second");
        assertEquals(2, appender.getLength(), "Length should be 2 before reset");
        // Reset the buffer
        appender.reset();
        assertEquals(0, appender.getLength(), "Length should be 0 after reset");
        // Append a new event after reset
        appender.append("third");
        // Verify that only the new event is present
        assertEquals(1, appender.getLength(), "Length should be 1 after appending post‑reset");
        assertEquals("third", appender.get(0), "The stored event should be the one appended after reset");
    }
}