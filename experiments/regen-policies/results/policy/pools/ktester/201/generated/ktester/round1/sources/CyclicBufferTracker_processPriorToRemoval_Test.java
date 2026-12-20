package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_processPriorToRemoval_Test {

    private TestableCyclicBufferTracker<Object> tracker;

    /**
     * A concrete subclass that makes the protected method public for testing.
     */
    private static class TestableCyclicBufferTracker<E> extends CyclicBufferTracker<E> {

        /**
         * Delegates to the protected {@code processPriorToRemoval}.
         * The method accepts any {@code CyclicBuffer} whose element type is a
         * subtype of {@code E}. An unchecked cast is required because the
         * superclass method is declared with the exact generic type {@code E}.
         */
        @SuppressWarnings("unchecked")
        public void invokeProcessPriorToRemoval(CyclicBuffer<? extends E> component) {
            super.processPriorToRemoval((CyclicBuffer<E>) component);
        }
    }

    /**
     * A faulty CyclicBuffer whose {@code clear()} method throws an exception.
     */
    private static class FaultyCyclicBuffer<E> extends CyclicBuffer<E> {

        FaultyCyclicBuffer(int size) {
            super(size);
        }

        @Override
        public void clear() {
            throw new IllegalStateException("clear failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestableCyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        tracker = null;
    }

    /**
     * Data provider for non‑empty buffers of different element types.
     */
    private static Stream<CyclicBuffer<?>> nonEmptyBuffersProvider() {
        CyclicBuffer<Integer> intBuf = new CyclicBuffer<>(10);
        intBuf.add(10);
        intBuf.add(20);
        intBuf.add(30);
        CyclicBuffer<String> strBuf = new CyclicBuffer<>(5);
        strBuf.add("a");
        strBuf.add("b");
        return Stream.of(intBuf, strBuf);
    }

    @Test
    void processPriorToRemoval_clearsNonEmptyBuffer() {
        // given: a buffer with a few elements
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(4);
        buffer.add(new Object());
        buffer.add(new Object());
        assertEquals(2, buffer.length(), "pre‑condition: buffer should contain two elements");
        // when: the tracker processes the buffer prior to removal
        tracker.invokeProcessPriorToRemoval(buffer);
        // then: the buffer must be cleared
        assertEquals(0, buffer.length(), "buffer should be empty after processPriorToRemoval");
    }

    @Test
    void processPriorToRemoval_onAlreadyEmptyBuffer_isNoOp() {
        // given: an empty buffer
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(4);
        assertEquals(0, buffer.length(), "pre‑condition: buffer should start empty");
        // when: the tracker processes the empty buffer
        tracker.invokeProcessPriorToRemoval(buffer);
        // then: the buffer remains empty and no exception is thrown
        assertEquals(0, buffer.length(), "buffer should remain empty");
    }

    @ParameterizedTest(name = "processPriorToRemoval clears buffer containing {0}")
    @MethodSource("nonEmptyBuffersProvider")
    void processPriorToRemoval_clearsVariousNonEmptyBuffers(CyclicBuffer<?> buffer) {
        // pre‑condition: buffer is not empty
        assertTrue(buffer.length() > 0, "pre‑condition: buffer must contain elements");
        // when
        tracker.invokeProcessPriorToRemoval(buffer);
        // then
        assertEquals(0, buffer.length(), "buffer should be empty after clearing");
    }

    @Test
    void processPriorToRemoval_nullComponent_throwsNPE() {
        // given
        CyclicBuffer<Object> nullBuffer = null;
        // when / then
        assertThrows(NullPointerException.class, () -> tracker.invokeProcessPriorToRemoval(nullBuffer), "processPriorToRemoval should throw NPE when component is null");
    }

    @Test
    void processPriorToRemoval_bufferWithNullElements_isCleared() {
        // given: a buffer that stores null values
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(3);
        buffer.add(null);
        buffer.add(null);
        assertEquals(2, buffer.length(), "pre‑condition: buffer should contain two null elements");
        // when
        tracker.invokeProcessPriorToRemoval(buffer);
        // then
        assertEquals(0, buffer.length(), "buffer should be empty after clearing");
    }

    @Test
    void processPriorToRemoval_multipleBuffersIndependence() {
        // given: two independent buffers
        CyclicBuffer<Integer> bufferA = new CyclicBuffer<>(5);
        bufferA.add(1);
        bufferA.add(2);
        bufferA.add(3);
        assertEquals(3, bufferA.length());
        CyclicBuffer<Integer> bufferB = new CyclicBuffer<>(5);
        bufferB.add(4);
        bufferB.add(5);
        assertEquals(2, bufferB.length());
        // when: only bufferA is processed
        tracker.invokeProcessPriorToRemoval(bufferA);
        // then: bufferA cleared, bufferB untouched
        assertEquals(0, bufferA.length(), "bufferA must be empty after processing");
        assertTrue(bufferB.length() > 0, "bufferB must remain unchanged");
        assertEquals(2, bufferB.length());
        assertArrayEquals(new Integer[] { 4, 5 }, bufferB.asList().toArray(), "bufferB contents must stay the same");
    }

    @Test
    void processPriorToRemoval_afterBufferWrapAround_isCleared() {
        // given: a buffer of capacity 3, add 4 elements to cause wrap‑around
        CyclicBuffer<Integer> buffer = new CyclicBuffer<>(3);
        buffer.add(7);
        buffer.add(8);
        buffer.add(9);
        // oldest (7) overwritten, buffer now holds [8,9,10]
        buffer.add(10);
        assertEquals(3, buffer.length());
        assertArrayEquals(new Integer[] { 8, 9, 10 }, buffer.asList().toArray(), "pre‑condition: buffer should contain the last three elements after wrap‑around");
        // when
        tracker.invokeProcessPriorToRemoval(buffer);
        // then
        assertEquals(0, buffer.length(), "buffer should be empty after clearing");
    }

    @Test
    void processPriorToRemoval_propagatesExceptionFromClear() {
        // given: a buffer whose clear() throws IllegalStateException
        FaultyCyclicBuffer<Integer> faulty = new FaultyCyclicBuffer<>(4);
        faulty.add(1);
        faulty.add(2);
        // when / then: the exception must propagate unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> tracker.invokeProcessPriorToRemoval(faulty), "processPriorToRemoval should not swallow exceptions from component.clear()");
        assertEquals("clear failed", ex.getMessage());
    }
}
