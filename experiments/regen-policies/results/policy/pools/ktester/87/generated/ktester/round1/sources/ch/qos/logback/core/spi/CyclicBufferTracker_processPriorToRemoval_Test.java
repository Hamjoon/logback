import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_processPriorToRemoval_Test {

//     private TestableCyclicBufferTracker<Object> tracker;

    private static final String KEY = "testKey";

    /**
     * Testable subclass that exposes the protected {@code processPriorToRemoval} method.
     */
    private static class TestableCyclicBufferTracker extends CyclicBufferTracker {

        void invokeProcessPriorToRemoval(CyclicBuffer component) {
            // delegate to the protected method in the superclass
            super.processPriorToRemoval(component);
        }
    }

    /**
     * Helper buffer that throws an exception from {@code clear()}.
     */
    private static class ThrowingCyclicBuffer extends CyclicBuffer<Integer> {

        ThrowingCyclicBuffer(int size) {
            super(size);
        }

        @Override
        public void clear() {
            // keep the original clear behaviour and then throw
            super.clear();
            throw new IllegalStateException("forced exception from clear()");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestableCyclicBufferTracker();
    }

    @Test
    void processPriorToRemoval_clearsNonEmptyBuffer() {
        // given: a buffer containing two elements
        long now = 1000L;
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, now);
        buffer.add(new Object());
        buffer.add(new Object());
        assertEquals(2, buffer.length(), "pre‑condition: buffer should contain two elements");
        // when: the protected method is invoked
        tracker.invokeProcessPriorToRemoval(buffer);
        // then: the buffer is cleared
        assertEquals(0, buffer.length(), "buffer should be empty after processPriorToRemoval");
    }

    @Test
    void processPriorToRemoval_onAlreadyEmptyBufferDoesNotThrow() {
        // given: an empty buffer
        long now = 2000L;
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, now);
        assertEquals(0, buffer.length(), "pre‑condition: buffer should be empty");
        // when / then: invoking the method must not throw and buffer stays empty
        assertDoesNotThrow(() -> tracker.invokeProcessPriorToRemoval(buffer));
        assertEquals(0, buffer.length(), "buffer should remain empty after processPriorToRemoval");
    }

    @Test
    void processPriorToRemoval_clearsBufferWithMultipleElements() {
        // given: a buffer of Integers containing [1, 2, 3]
        CyclicBuffer<Integer> buffer = new CyclicBuffer<>(10);
        buffer.add(1);
        buffer.add(2);
        buffer.add(3);
        assertEquals(3, buffer.length(), "pre‑condition: buffer should contain three elements");
        // when
        tracker.invokeProcessPriorToRemoval(buffer);
        // then
        assertEquals(0, buffer.length(), "buffer should be empty after clear()");
    }

    @Test
    void processPriorToRemoval_onAlreadyEmptyStringBufferDoesNotThrow() {
        // given: an empty CyclicBuffer<String>
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        assertEquals(0, buffer.length(), "pre‑condition: buffer should be empty");
        // when / then
        assertDoesNotThrow(() -> tracker.invokeProcessPriorToRemoval(buffer));
        assertEquals(0, buffer.length(), "buffer should remain empty after clear()");
    }

    @Test
    void processPriorToRemoval_nullComponentThrowsNullPointerException() {
        // given: a null component
        CyclicBuffer<Object> nullBuffer = null;
        // when / then
        assertThrows(NullPointerException.class, () -> tracker.invokeProcessPriorToRemoval(nullBuffer), "processPriorToRemoval should throw NPE when passed a null component");
    }

    @Test
    void processPriorToRemoval_propagatesExceptionFromClear() {
        // given: a CyclicBuffer subclass whose clear() method throws IllegalStateException
        CyclicBuffer<Integer> throwingBuffer = new ThrowingCyclicBuffer(10);
        // populate to ensure clear() would be called
        throwingBuffer.add(42);
        // when / then: the IllegalStateException must propagate unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> tracker.invokeProcessPriorToRemoval(throwingBuffer), "processPriorToRemoval should propagate exceptions thrown by clear()");
        assertEquals("forced exception from clear()", ex.getMessage(), "exception message should be preserved");
    }
}