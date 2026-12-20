package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class CyclicBufferTracker_processPriorToRemoval_Test {

    private TestableCyclicBufferTracker<Object> tracker;

    private final String key = "testKey";

    /**
     * Test‑specific subclass that makes {@code processPriorToRemoval} public.
     */
    private static class TestableCyclicBufferTracker<E> extends CyclicBufferTracker<E> {

        public void invokeProcessPriorToRemoval(CyclicBuffer<E> component) {
            super.processPriorToRemoval(component);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestableCyclicBufferTracker<>();
    }

    /**
     * Supplies the arguments for {@link #processPriorToRemoval_variants(String, CyclicBuffer, Class)}.
     */
    private static Stream<Arguments> provideBuffers() {
        // 1) non‑empty buffer (capacity 10, two elements added)
        CyclicBuffer<Object> nonEmpty = new CyclicBuffer<>(10);
        nonEmpty.add(new Object());
        nonEmpty.add(new Object());
        // 2) already empty buffer (capacity 10)
        CyclicBuffer<Object> empty = new CyclicBuffer<>(10);
        // 3) full buffer – use the default capacity defined in CyclicBufferTracker (256)
        int defaultCapacity = CyclicBufferTracker.DEFAULT_BUFFER_SIZE;
        CyclicBuffer<Object> full = new CyclicBuffer<>(defaultCapacity);
        for (int i = 0; i < defaultCapacity; i++) {
            full.add(new Object());
        }
        // 4) null reference – expect NullPointerException
        CyclicBuffer<Object> nullBuffer = null;
        return Stream.of(Arguments.of("non‑empty buffer", nonEmpty, null), Arguments.of("already empty buffer", empty, null), Arguments.of("full buffer (capacity = " + defaultCapacity + ")", full, null), Arguments.of("null buffer", nullBuffer, NullPointerException.class));
    }

    @Test
    void processPriorToRemoval_clearsBuffer() {
        // GIVEN a buffer with two elements
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(10);
        buffer.add(new Object());
        buffer.add(new Object());
        assertEquals(2, buffer.length(), "pre‑condition: buffer should contain two elements");
        // WHEN the protected method is invoked via the testable subclass
        tracker.invokeProcessPriorToRemoval(buffer);
        // THEN the buffer must be empty
        assertEquals(0, buffer.length(), "buffer must be cleared by processPriorToRemoval");
    }

    @Test
    void removeStaleComponents_triggersProcessPriorToRemoval() {
        // GIVEN a freshly created buffer that will become stale
        long now = 0L;
        CyclicBuffer<Object> buffer = tracker.getOrCreate(key, now);
        buffer.add(new Object());
        assertEquals(1, buffer.length(), "buffer should contain one element before it becomes stale");
        // advance time beyond the default timeout so the component becomes stale
        now += ComponentTracker.DEFAULT_TIMEOUT + 1_000L;
        // WHEN stale components are removed
        tracker.removeStaleComponents(now);
        // THEN the buffer has been cleared and the key removed from the tracker
        assertEquals(0, buffer.length(), "stale buffer must be cleared when removeStaleComponents is invoked");
        assertFalse(tracker.liveKeysAsOrderedList().contains(key), "stale key should have been removed from live keys");
        assertEquals(0, tracker.getComponentCount(), "tracker should have zero components after stale removal");
    }

    /**
     * Parameterized test that drives the four scenarios described in the JSON
     * test case definition:
     * <ul>
     *   <li>non‑empty buffer</li>
     *   <li>already empty buffer</li>
     *   <li>full buffer (capacity = 256)</li>
     *   <li>null buffer (expect NPE)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBuffers")
    void processPriorToRemoval_variants(String description, CyclicBuffer<Object> buffer, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // The implementation does not guard against null, so a NPE is expected.
            assertThrows(expectedException, () -> tracker.invokeProcessPriorToRemoval(buffer), description + " should throw " + expectedException.getSimpleName());
        } else {
            // Normal execution – after the call the buffer must be empty.
            tracker.invokeProcessPriorToRemoval(buffer);
            assertEquals(0, buffer.length(), description + " should result in an empty buffer");
        }
    }
}
