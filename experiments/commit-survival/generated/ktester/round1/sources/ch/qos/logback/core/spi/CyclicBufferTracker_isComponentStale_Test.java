package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_isComponentStale_Test {

    private TestableCyclicBufferTracker<Object> tracker;

    /**
     * A concrete subclass that makes {@code isComponentStale} publicly accessible.
     */
    private static class TestableCyclicBufferTracker<E> extends CyclicBufferTracker<E> {

        public boolean isComponentStalePublic(CyclicBuffer<E> buffer) {
            return super.isComponentStale(buffer);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestableCyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the pattern clear.
        tracker = null;
    }

    /**
     * Provides a stream of different {@link CyclicBuffer} states to be used in the
     * parameterized test. The three scenarios cover the full contract:
     * <ul>
     *   <li>null buffer</li>
     *   <li>empty buffer</li>
     *   <li>buffer with elements</li>
     * </ul>
     */
    private static Stream<Arguments> bufferProvider() {
        // Empty buffer
        CyclicBuffer<Object> empty = new CyclicBuffer<>(64);
        // Buffer with a couple of elements
        CyclicBuffer<Object> populated = new CyclicBuffer<>(64);
        populated.add(new Object());
        populated.add(new Object());
        return Stream.of(Arguments.of("null buffer", null), Arguments.of("empty buffer", empty), Arguments.of("populated buffer", populated));
    }

    @Test
    void isComponentStale_returnsFalse_forNewEmptyBuffer() {
        // GIVEN a freshly created CyclicBuffer
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(tracker.getBufferSize());
        // WHEN we ask the tracker whether the buffer is stale
        boolean stale = tracker.isComponentStalePublic(buffer);
        // THEN it must report false (the current contract)
        assertFalse(stale, "A newly created buffer should never be considered stale");
    }

    @Test
    void isComponentStale_returnsFalse_forNonEmptyBuffer() {
        // GIVEN a buffer that already contains some elements
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(tracker.getBufferSize());
        buffer.add(new Object());
        buffer.add(new Object());
        // WHEN we query the staleness
        boolean stale = tracker.isComponentStalePublic(buffer);
        // THEN it must still be false
        assertFalse(stale, "A populated buffer should not be considered stale by the default implementation");
    }

    @Test
    void isComponentStale_returnsFalse_forNullBuffer() {
        // GIVEN a null reference (the contract does not specify NPE, but the implementation
        // simply returns false – we verify that it does not throw)
        CyclicBuffer<Object> buffer = null;
        // WHEN we invoke the method
        boolean stale = tracker.isComponentStalePublic(buffer);
        // THEN the result should be false
        assertFalse(stale, "null buffers are treated as non‑stale by the default implementation");
    }

    /**
     * Verifies that {@code isComponentStale} always returns {@code false},
     * regardless of the supplied buffer state.
     *
     * @param description textual description used only for readability of test reports
     * @param buffer      the buffer instance (or {@code null}) to be examined
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bufferProvider")
    void isComponentStale_alwaysReturnsFalse(String description, CyclicBuffer<Object> buffer) {
        // WHEN we ask the tracker whether the buffer is stale
        boolean stale = tracker.isComponentStalePublic(buffer);
        // THEN the result must be false for every possible input
        assertFalse(stale, () -> String.format("Expected buffer '%s' to be reported as non‑stale, but got true", description));
    }
}
