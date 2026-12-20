package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_stop_Test {

    private CyclicBufferAppender<String> cyclicBufferAppender;

    @BeforeEach
    void setupBeforeEach() {
        cyclicBufferAppender = new CyclicBufferAppender<>();
        // Most tests need a started appender; individual tests can override.
        cyclicBufferAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (cyclicBufferAppender.isStarted()) {
            cyclicBufferAppender.stop();
        }
    }

    /**
     * Retrieves the value of the package‑private {@code cb} field via reflection.
     *
     * @param appender the instance under test
     * @return the {@link CyclicBuffer} instance or {@code null}
     * @throws Exception if reflection fails
     */
    private static Object getCyclicBufferField(CyclicBufferAppender<?> appender) throws Exception {
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        return cbField.get(appender);
    }

    @Test
    void stopShouldMarkAppenderAsStopped() {
        // given: the appender has processed a couple of events
        cyclicBufferAppender.append("first");
        cyclicBufferAppender.append("second");
        assertEquals(2, cyclicBufferAppender.getLength(), "Pre‑condition: buffer should contain two events");
        // when: the appender is stopped
        cyclicBufferAppender.stop();
        // then: the appender reports that it is no longer started
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should report that it is stopped after calling stop()");
    }

    @Test
    void stopCanBeCalledWhenBufferIsEmpty() {
        // given: an empty, started appender
        assertEquals(0, cyclicBufferAppender.getLength(), "Pre‑condition: buffer should be empty");
        // when: stop is invoked
        cyclicBufferAppender.stop();
        // then: the appender is stopped and no exception is thrown
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should be stopped even when the buffer was empty");
    }

    /**
     * Verify that {@code stop()} clears the internal {@code cb} field
     * and marks the appender as stopped.
     */
    @Test
    void stopClearsInternalBufferAndMarksStopped() throws Exception {
        // given: a started appender that already allocated its cyclic buffer
        cyclicBufferAppender.append("event");
        assertNotNull(getCyclicBufferField(cyclicBufferAppender), "Pre‑condition: internal buffer should be non‑null after start/append");
        // when
        cyclicBufferAppender.stop();
        // then
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped");
        assertNull(getCyclicBufferField(cyclicBufferAppender), "Internal CyclicBuffer (cb) must be cleared (null) after stop()");
    }

    /**
     * Ensure that calling {@code stop()} on a freshly constructed appender
     * (i.e. never {@code start()}ed) does not throw and leaves the internal
     * buffer {@code null} while marking the appender as stopped.
     */
    @Test
    void stopOnNeverStartedAppenderLeavesCbNullAndMarksStopped() throws Exception {
        // given: a brand‑new appender that has never been started
        // no start()
        cyclicBufferAppender = new CyclicBufferAppender<>();
        assertNull(getCyclicBufferField(cyclicBufferAppender), "Pre‑condition: internal buffer should be null before start");
        // when
        // should be safe
        cyclicBufferAppender.stop();
        // then
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should be reported as stopped even if it was never started");
        assertNull(getCyclicBufferField(cyclicBufferAppender), "Internal buffer must remain null after stop() on a never‑started appender");
    }

    /**
     * Check idempotency: invoking {@code stop()} twice must not cause NPEs
     * and must leave the state unchanged after the first call.
     */
    @Test
    void stopIsIdempotent() throws Exception {
        // given: a started appender with some events
        cyclicBufferAppender.append("one");
        cyclicBufferAppender.append("two");
        assertTrue(cyclicBufferAppender.isStarted());
        // when: stop is called the first time
        cyclicBufferAppender.stop();
        // then: state after first stop
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should be stopped after first stop()");
        assertNull(getCyclicBufferField(cyclicBufferAppender), "Internal buffer must be null after first stop()");
        // when: stop is called a second time
        // should be a no‑op, no exception
        cyclicBufferAppender.stop();
        // then: state remains the same
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should remain stopped after second stop()");
        assertNull(getCyclicBufferField(cyclicBufferAppender), "Internal buffer must stay null after second stop()");
    }

    /**
     * After {@code stop()} has been executed, attempts to {@code append(...)}
     * must not add new events. The implementation may either ignore the call
     * or throw an {@link IllegalStateException}; both behaviours are acceptable.
     */
    @Test
    void appendAfterStopDoesNotAddEvent() {
        // given: a started appender with one event
        cyclicBufferAppender.append("initial");
        assertEquals(1, cyclicBufferAppender.getLength());
        // when: the appender is stopped
        cyclicBufferAppender.stop();
        assertFalse(cyclicBufferAppender.isStarted());
        // then: appending after stop should not increase the buffer size
        try {
            cyclicBufferAppender.append("shouldBeIgnored");
        } catch (IllegalStateException ise) {
            // Acceptable – the appender may reject appends when stopped.
        }
        assertEquals(0, cyclicBufferAppender.getLength(), "Buffer length must be zero after stop (cb cleared) and no new events added");
    }
}
