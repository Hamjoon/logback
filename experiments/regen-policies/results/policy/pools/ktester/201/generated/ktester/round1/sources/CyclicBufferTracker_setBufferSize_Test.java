package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_setBufferSize_Test {

    private static final String KEY = "testKey";

    private CyclicBufferTracker<Object> tracker;

    private long timestamp;

    @BeforeEach
    void setupBeforeEach() {
        tracker = new CyclicBufferTracker<>();
        // arbitrary start time
        timestamp = 1_000L;
    }

    @AfterEach
    void teardownAfterEach() {
        // The tracker does not hold external resources that need explicit cleanup.
        // Reset the reference to help the garbage collector.
        tracker = null;
    }

    /**
     * Verify that a newly created {@link CyclicBuffer} uses the default buffer size
     * defined by {@link CyclicBufferTracker#DEFAULT_BUFFER_SIZE}.
     */
    @Test
    void defaultBufferSize_isApplied() {
        // When no explicit size is set, the tracker should use its default.
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, timestamp);
        assertNotNull(buffer, "Tracker should create a non‑null CyclicBuffer");
        // The CyclicBuffer API provides {@code getMaxSize()} to retrieve its capacity.
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, buffer.getMaxSize(), "Buffer should be created with the default size");
    }

    /**
     * After calling {@code setBufferSize(int)} the tracker must create buffers
     * that respect the newly configured size.
     */
    @Test
    void setBufferSize_changesSubsequentBuffers() {
        final int newSize = 512;
        // Change the buffer size before any buffer is created.
        tracker.setBufferSize(newSize);
        // Create a buffer after the change.
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, timestamp);
        assertNotNull(buffer, "Tracker should create a non‑null CyclicBuffer after size change");
        // Verify that the buffer reflects the new size.
        assertEquals(newSize, buffer.getMaxSize(), "Buffer should be created with the size set via setBufferSize");
    }

    /**
     * Ensure that changing the buffer size does not affect already created buffers.
     */
    @Test
    void setBufferSize_doesNotAffectExistingBuffers() {
        // Create a buffer with the default size.
        CyclicBuffer<Object> firstBuffer = tracker.getOrCreate(KEY, timestamp);
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, firstBuffer.getMaxSize(), "First buffer should have the default size");
        // Change the size for subsequent buffers.
        final int newSize = 1024;
        tracker.setBufferSize(newSize);
        // Create a second buffer under a different key.
        String secondKey = "secondKey";
        CyclicBuffer<Object> secondBuffer = tracker.getOrCreate(secondKey, timestamp + 1);
        assertEquals(newSize, secondBuffer.getMaxSize(), "Second buffer should reflect the newly set size");
        // Verify the first buffer still has its original size.
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, firstBuffer.getMaxSize(), "First buffer size must remain unchanged after setBufferSize");
    }

    /**
     * Verify that {@link CyclicBufferTracker#getBufferSize()} returns the
     * default value when the tracker is instantiated and no explicit size
     * has been set.
     */
    @Test
    void getBufferSize_returnsDefaultWhenUnset() {
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize(), "Tracker should report the default buffer size before any call to setBufferSize");
    }

    /**
     * Parameterised test that exercises {@code setBufferSize(int)} with a
     * variety of inputs (positive, zero, negative, and extreme values) and
     * asserts that {@code getBufferSize()} returns exactly the value that was
     * supplied.
     *
     * <p>The data source mirrors the JSON test cases supplied in the
     * specification.</p>
     */
    @ParameterizedTest(name = "[{index}] setBufferSize({0}) → getBufferSize() == {0}")
    @CsvSource({ // typical positive value
    "512", // zero (no validation performed)
    "0", // negative value
    "-1", // maximum int value
    "2147483647" })
    void setBufferSize_variousValues_reflectedInGetter(int newSize) {
        // Act: set the buffer size
        tracker.setBufferSize(newSize);
        // Assert: the getter must return the same value
        assertEquals(newSize, tracker.getBufferSize(), "After setBufferSize(" + newSize + "), getBufferSize() should return the same value");
    }

    /**
     * Specific test for the scenario where {@code setBufferSize} is called
     * twice with the same value. The second invocation must leave the internal
     * state unchanged, i.e. {@code getBufferSize()} still returns that value.
     */
    @Test
    void setBufferSize_sameValueTwice_hasNoSideEffect() {
        final int repeatedSize = 1024;
        // First call
        tracker.setBufferSize(repeatedSize);
        assertEquals(repeatedSize, tracker.getBufferSize(), "First call to setBufferSize should store the value");
        // Second call with the identical value
        tracker.setBufferSize(repeatedSize);
        assertEquals(repeatedSize, tracker.getBufferSize(), "Second call with the same value should leave the stored size unchanged");
    }
}