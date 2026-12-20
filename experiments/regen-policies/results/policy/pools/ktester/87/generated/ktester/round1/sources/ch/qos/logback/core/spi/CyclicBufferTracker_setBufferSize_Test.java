package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_setBufferSize_Test {

    private CyclicBufferTracker<Object> tracker;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh tracker for each test to avoid cross‑test interference.
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        tracker = null;
    }

    @Test
    void defaultBufferSize_isCorrect() {
        // The tracker should initialise its buffer size to the constant value.
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize(), "Default buffer size should match the constant");
    }

    @Test
    void setBufferSize_updatesValue() {
        int newSize = 1024;
        tracker.setBufferSize(newSize);
        assertEquals(newSize, tracker.getBufferSize(), "Buffer size should reflect the value set via setBufferSize");
    }

    @Test
    void setBufferSize_allowsZeroAndNegativeValues() {
        // The current implementation does not guard against non‑positive values,
        // so the test simply ensures the method stores whatever is passed.
        tracker.setBufferSize(0);
        assertEquals(0, tracker.getBufferSize(), "Zero should be stored as buffer size");
        tracker.setBufferSize(-50);
        assertEquals(-50, tracker.getBufferSize(), "Negative values should be stored as buffer size");
    }

    @Test
    void bufferSize_isIndependentFromCreatedBuffers() {
        // Create the first buffer with the initial size.
        CyclicBuffer<Object> firstBuffer = tracker.getOrCreate("first", System.currentTimeMillis());
        int originalSize = tracker.getBufferSize();
        // Change the size on the tracker.
        int increasedSize = originalSize + 100;
        tracker.setBufferSize(increasedSize);
        // Create a second buffer after the size change.
        CyclicBuffer<Object> secondBuffer = tracker.getOrCreate("second", System.currentTimeMillis());
        // The first buffer must retain the original max size.
        assertEquals(originalSize, firstBuffer.getMaxSize(), "Existing buffer should retain its original max size");
        // The second buffer must reflect the new size.
        assertEquals(increasedSize, secondBuffer.getMaxSize(), "Newly created buffer should use the updated buffer size");
    }

    /**
     * The implementation does not validate the argument, therefore any integer
     * (zero, negative, or positive) should be stored unchanged.
     */
    @ParameterizedTest
    @ValueSource(ints = { 0, -1, -50, 1, 256 })
    void setBufferSize_allowsArbitraryValues(int input) {
        tracker.setBufferSize(input);
        assertEquals(input, tracker.getBufferSize(), "Tracker should store the exact value passed to setBufferSize");
    }
}
