package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_stop_Test {

    private CyclicBufferAppender<String> cyclicBufferAppender;

//     private static final Field CB_FIELD;

    @BeforeEach
    void setupBeforeEach() {
        cyclicBufferAppender = new CyclicBufferAppender<>();
        // By default the appender is not started; individual tests decide when to start.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (cyclicBufferAppender.isStarted()) {
            cyclicBufferAppender.stop();
        }
    }

    /**
     * Helper to read the current {@code cb} reference.
     */
    private CyclicBuffer<String> getCb() {
        try {
            @SuppressWarnings("unchecked")
            CyclicBuffer<String> cb = (CyclicBuffer<String>) CB_FIELD.get(cyclicBufferAppender);
            return cb;
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Helper to replace the {@code cb} reference with a supplied instance.
     */
    private void setCb(CyclicBuffer<String> newCb) {
        try {
            CB_FIELD.set(cyclicBufferAppender, newCb);
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void stopShouldClearBufferAndMarkAppenderAsStopped() {
        // given: an appender with at least one event stored
        cyclicBufferAppender.append("first-event");
        assertEquals(1, cyclicBufferAppender.getLength(), "Pre‑condition: buffer should contain one element before stop");
        // when: the appender is stopped
        cyclicBufferAppender.stop();
        // then: the appender reports it is no longer started
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should be stopped after invoking stop()");
        // and: accessing the buffer now results in a NullPointerException
        assertThrows(NullPointerException.class, () -> cyclicBufferAppender.getLength(), "Buffer has been cleared; getLength() should throw NPE");
    }

    @Test
    @DisplayName("Normal stop after start")
    void normalStopAfterStart() {
        // start() should create the internal buffer
        cyclicBufferAppender.start();
        assertNotNull(getCb(), "Buffer should be initialized after start");
        cyclicBufferAppender.append("event");
        assertEquals(1, cyclicBufferAppender.getLength());
        // stop()
        cyclicBufferAppender.stop();
        // verify contract
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped");
        assertNull(getCb(), "Internal buffer reference must be cleared (null)");
        assertThrows(NullPointerException.class, () -> cyclicBufferAppender.getLength(), "Operations that rely on the buffer should now NPE");
    }

    @Test
    @DisplayName("Stop without prior start")
    void stopWithoutPriorStart() {
        // cb is expected to be null initially
        assertNull(getCb(), "Buffer should be null before start");
        // stop() should not throw
        assertDoesNotThrow(() -> cyclicBufferAppender.stop(), "Calling stop() on a never‑started appender must not throw");
        // state checks
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should remain not started");
        assertNull(getCb(), "Buffer must stay null");
    }

    @Test
    @DisplayName("Idempotent stop (multiple invocations)")
    void idempotentStop() {
        cyclicBufferAppender.start();
        cyclicBufferAppender.append("e1");
        cyclicBufferAppender.stop();
        // first stop already cleared cb
        assertNull(getCb(), "Buffer cleared after first stop");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender stopped after first stop");
        // second stop must be safe
        assertDoesNotThrow(() -> cyclicBufferAppender.stop(), "Second stop() call must not throw");
        assertNull(getCb(), "Buffer remains null after second stop");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender stays stopped");
    }

    @Test
    @DisplayName("Stop after manual buffer manipulation")
    void stopAfterManualBufferManipulation() {
        // manually inject a non‑null buffer (simulating corruption)
        CyclicBuffer<String> fakeBuffer = new CyclicBuffer<>(10);
        setCb(fakeBuffer);
        assertNotNull(getCb(), "Manual injection succeeded");
        // stop should clear it
        cyclicBufferAppender.stop();
        assertNull(getCb(), "Manual buffer must be cleared by stop()");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped");
    }

    @Test
    @DisplayName("Stop after reset without restart")
    void stopAfterResetWithoutRestart() {
        cyclicBufferAppender.start();
        cyclicBufferAppender.append("a");
        cyclicBufferAppender.append("b");
        assertEquals(2, cyclicBufferAppender.getLength());
        // reset clears contents but keeps the buffer instance
        cyclicBufferAppender.reset();
        assertNotNull(getCb(), "Buffer instance should still exist after reset");
        assertEquals(0, cyclicBufferAppender.getLength(), "Length must be zero after reset");
        // now stop
        cyclicBufferAppender.stop();
        assertNull(getCb(), "Buffer reference must be null after stop()");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped");
    }

    @Test
    @DisplayName("Stop after custom maxSize set")
    void stopAfterCustomMaxSizeSet() {
        cyclicBufferAppender.setMaxSize(1024);
        cyclicBufferAppender.start();
        assertEquals(1024, cyclicBufferAppender.getMaxSize(), "Custom maxSize must be respected after start");
        cyclicBufferAppender.stop();
        assertEquals(1024, cyclicBufferAppender.getMaxSize(), "stop() must not modify maxSize");
        assertNull(getCb(), "Buffer must be cleared");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped");
    }

    @Test
    @DisplayName("Stop when already stopped but cb manually reinitialized")
    void stopWhenStoppedAndCbReinitialized() {
        cyclicBufferAppender.start();
        cyclicBufferAppender.stop();
        assertNull(getCb(), "Buffer cleared after first stop");
        assertFalse(cyclicBufferAppender.isStarted());
        // manually re‑inject a new buffer after the appender is stopped
        CyclicBuffer<String> newBuffer = new CyclicBuffer<>(5);
        setCb(newBuffer);
        assertNotNull(getCb(), "Re‑injected buffer present");
        // second stop must clear it again without error
        assertDoesNotThrow(() -> cyclicBufferAppender.stop(), "Second stop() after manual re‑injection must not throw");
        assertNull(getCb(), "Buffer must be null after second stop");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender stays stopped");
    }

    @Test
    @DisplayName("Stop after manual nullification of cb while started")
    void stopAfterManualNullificationWhileStarted() {
        cyclicBufferAppender.start();
        assertNotNull(getCb(), "Buffer should be non‑null after start");
        // corrupt the internal state by nulling cb
        setCb(null);
        assertNull(getCb(), "Manual nullification succeeded");
        // stop should handle null gracefully
        assertDoesNotThrow(() -> cyclicBufferAppender.stop(), "stop() must handle already‑null cb without NPE");
        assertNull(getCb(), "cb remains null");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped");
    }

    @Test
    @DisplayName("Stop after multiple start/stop cycles")
    void stopAfterMultipleStartStopCycles() {
        for (int i = 0; i < 3; i++) {
            cyclicBufferAppender.start();
            assertTrue(cyclicBufferAppender.isStarted(), "Appender started in cycle " + i);
            cyclicBufferAppender.append("event-" + i);
            assertEquals(1, cyclicBufferAppender.getLength(), "Buffer length should be 1 after append in cycle " + i);
            cyclicBufferAppender.stop();
            assertFalse(cyclicBufferAppender.isStarted(), "Appender stopped in cycle " + i);
            assertNull(getCb(), "cb must be null after stop in cycle " + i);
        }
        // final assertions after the last stop
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped after final cycle");
        assertNull(getCb(), "cb must be null after final stop");
    }

    @Test
    @DisplayName("Stop does not affect maxSize after repeated stop calls")
    void stopDoesNotAffectMaxSizeAfterRepeatedStops() {
        cyclicBufferAppender.setMaxSize(2048);
        cyclicBufferAppender.start();
        // first stop
        cyclicBufferAppender.stop();
        assertEquals(2048, cyclicBufferAppender.getMaxSize(), "maxSize unchanged after first stop");
        assertNull(getCb());
        // subsequent stops
        for (int i = 0; i < 2; i++) {
            assertDoesNotThrow(() -> cyclicBufferAppender.stop(), "Repeated stop() call #" + (i + 2) + " must not throw");
            assertEquals(2048, cyclicBufferAppender.getMaxSize(), "maxSize must stay unchanged after stop #" + (i + 2));
            assertNull(getCb(), "cb stays null after stop #" + (i + 2));
        }
        assertFalse(cyclicBufferAppender.isStarted(), "Appender remains stopped after repeated stops");
    }

    @Test
    @DisplayName("Stop while appender is started but cb is already null")
    void stopWhileStartedButCbAlreadyNull() {
        cyclicBufferAppender.start();
        // force cb to null via reflection
        setCb(null);
        assertNull(getCb(), "cb manually set to null before stop");
        // stop should succeed
        assertDoesNotThrow(() -> cyclicBufferAppender.stop(), "stop() must handle null cb gracefully");
        assertFalse(cyclicBufferAppender.isStarted(), "Appender must be stopped");
        assertNull(getCb(), "cb remains null after stop");
    }
}