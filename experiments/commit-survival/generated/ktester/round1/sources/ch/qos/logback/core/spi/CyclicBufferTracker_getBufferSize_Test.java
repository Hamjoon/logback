package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_getBufferSize_Test {

    private CyclicBufferTracker<Object> tracker;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites
        tracker = null;
    }

    @Test
    void defaultBufferSizeIsReturned() {
        // Given: a newly constructed tracker (already created in @BeforeEach)
        // When: we query its buffer size
        int size = tracker.getBufferSize();
        // Then: it should be the default defined in the class
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, size, "Default buffer size should match the constant");
    }

    @Test
    void setBufferSizeChangesReturnedValue() {
        // Given: a tracker and a new buffer size
        int newSize = 1024;
        // When: we set the buffer size
        tracker.setBufferSize(newSize);
        // Then: getBufferSize should reflect the new value
        assertEquals(newSize, tracker.getBufferSize(), "Buffer size should be updated after calling setBufferSize");
    }

    @Test
    void setBufferSizeAcceptsZeroAndNegativeValues() {
        // The implementation does not guard against non‑positive values,
        // so we verify the observable behaviour.
        // Zero
        tracker.setBufferSize(0);
        assertEquals(0, tracker.getBufferSize(), "Buffer size should be 0 after setting it to 0");
        // Negative
        int negative = -256;
        tracker.setBufferSize(negative);
        assertEquals(negative, tracker.getBufferSize(), "Buffer size should reflect a negative value if set");
    }

    /**
     * Verify that {@code setBufferSize} accepts any integer value
     * (positive, zero, negative) and that {@code getBufferSize}
     * returns exactly what was set.
     */
    @ParameterizedTest(name = "setBufferSize({0}) should be reflected in getBufferSize")
    @ValueSource(ints = { 1024, 0, -5 })
    void setBufferSizeAcceptsVariousValues(int newSize) {
        tracker.setBufferSize(newSize);
        assertEquals(newSize, tracker.getBufferSize(), "Buffer size should reflect the value passed to setBufferSize");
    }

    /**
     * Ensure that two separate {@link CyclicBufferTracker} instances do not
     * share mutable state. Changing the buffer size on one instance must not
     * affect the other.
     */
    @Test
    void instanceIsolationBetweenTrackers() {
        // Create two independent trackers
        CyclicBufferTracker<Object> firstTracker = new CyclicBufferTracker<>();
        CyclicBufferTracker<Object> secondTracker = new CyclicBufferTracker<>();
        // Change buffer size only on the first tracker
        firstTracker.setBufferSize(512);
        // Verify the first tracker reflects the change
        assertEquals(512, firstTracker.getBufferSize(), "First tracker should return the size it was set to");
        // Verify the second tracker still returns the default value
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, secondTracker.getBufferSize(), "Second tracker must retain the default buffer size, proving isolation");
    }
}