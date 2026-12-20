package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_isComponentStale_Test {

    /**
     * Tracker instance used in the tests
     */
    private CyclicBufferTracker<Object> tracker;

    /**
     * A sample key used to retrieve/create a CyclicBuffer
     */
    private static final String KEY = "testKey";

    /**
     * A deterministic timestamp used for component creation
     */
    private static final long BASE_TIME = 1_000L;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh tracker to avoid cross‑test contamination.
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        tracker = null;
    }

    /**
     * Verify that {@code isComponentStale} returns {@code false} for a freshly
     * created {@link CyclicBuffer}. The current implementation of
     * {@code CyclicBufferTracker.isComponentStale} is a stub that always returns
     * {@code false}, so this test documents the expected contract.
     */
    @Test
    void isComponentStaleReturnsFalseForNewBuffer() {
        // given
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, BASE_TIME);
        // when
        boolean stale = tracker.isComponentStale(buffer);
        // then
        assertFalse(stale, "A newly created buffer should not be considered stale");
    }

    /**
     * Verify that adding elements to the buffer does not change the result of
     * {@code isComponentStale}. The method is protected, but the test class is
     * in the same package, so it can be invoked directly.
     */
    @Test
    void isComponentStaleReturnsFalseAfterAddingElements() {
        // given
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, BASE_TIME);
        buffer.add(new Object());
        buffer.add(new Object());
        // when
        boolean stale = tracker.isComponentStale(buffer);
        // then
        assertFalse(stale, "A buffer with elements should still not be considered stale");
    }

    /**
     * Verify that passing {@code null} to {@code isComponentStale} does not
     * cause an unexpected exception. The current implementation simply returns
     * {@code false}, but the test guards against future changes that might
     * introduce a {@link NullPointerException}.
     */
    @Test
    void isComponentStaleHandlesNullGracefully() {
        // when / then
        assertDoesNotThrow(() -> {
            boolean stale = tracker.isComponentStale(null);
            assertFalse(stale, "Null component should be treated as non‑stale");
        });
    }

    /**
     * Verify that overflow (adding more elements than the buffer capacity)
     * still results in {@code false}. This ensures that internal circular‑buffer
     * mechanics do not affect the stale‑check logic.
     */
    @Test
    void isComponentStaleReturnsFalseAfterOverflow() {
        // given
        // Use a small buffer size to force overflow quickly.
        tracker.setBufferSize(3);
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, BASE_TIME);
        // Add more than 3 elements – the buffer will wrap around.
        for (int i = 0; i < 10; i++) {
            buffer.add(new Object());
        }
        // when
        boolean stale = tracker.isComponentStale(buffer);
        // then
        assertFalse(stale, "Even after overflow the buffer should not be considered stale");
    }

    /**
     * Parameterized test that runs the same verification for several
     * different buffer sizes. This demonstrates that the stale‑check result is
     * independent of the configured size.
     *
     * @param size a buffer size to configure before creating the component
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 16, 64, 256, 1024 })
    void isComponentStaleIsAlwaysFalseRegardlessOfBufferSize(int size) {
        // given
        tracker.setBufferSize(size);
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY + size, BASE_TIME);
        // when
        boolean stale = tracker.isComponentStale(buffer);
        // then
        assertFalse(stale, () -> "Buffer with size " + size + " should never be considered stale");
    }
}