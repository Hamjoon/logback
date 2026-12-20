package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_getBufferSize_Test {

    private CyclicBufferTracker<Object> tracker;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test state leakage.
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance.
        tracker = null;
    }

    /**
     * Provides a set of distinct buffer size values together with the expected result.
     * The values are taken directly from the JSON test cases supplied in the specification.
     */
    private static Stream<Arguments> bufferSizeProvider() {
        return Stream.of(// Positive value
        Arguments.of(512, 512, "After calling setBufferSize(512), getBufferSize() must return 512."), // Zero value (allowed)
        Arguments.of(0, 0, "After calling setBufferSize(0), getBufferSize() must return 0."), // Negative value (allowed)
        Arguments.of(-1, -1, "After calling setBufferSize(-1), getBufferSize() must return -1."), // Maximum int value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "After calling setBufferSize(Integer.MAX_VALUE), getBufferSize() must return Integer.MAX_VALUE."));
    }

    @Test
    void defaultBufferSize_isInitializedCorrectly() {
        // Given a newly created tracker (handled in @BeforeEach)
        // When we query the buffer size
        int size = tracker.getBufferSize();
        // Then it should be the default defined in the class
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, size, "Default buffer size should match the constant");
    }

    @Test
    void setBufferSize_updatesValueReturnedByGetBufferSize() {
        // Given a newly created tracker
        int newSize = 1024;
        // When we set a new buffer size
        tracker.setBufferSize(newSize);
        // Then getBufferSize should reflect the new value
        assertEquals(newSize, tracker.getBufferSize(), "Buffer size should be updated after calling setBufferSize");
    }

    @Test
    void setBufferSize_canBeCalledMultipleTimes() {
        // Given a tracker
        int firstSize = 512;
        int secondSize = 2048;
        // When we set the buffer size twice
        tracker.setBufferSize(firstSize);
        assertEquals(firstSize, tracker.getBufferSize(), "First setBufferSize call should be reflected");
        tracker.setBufferSize(secondSize);
        // Then the latest value should be returned
        assertEquals(secondSize, tracker.getBufferSize(), "Second setBufferSize call should overwrite the previous value");
    }

    @Test
    void bufferSizeDoesNotAffectOtherTrackerBehavior() {
        // This test ensures that changing buffer size does not break basic tracker operations.
        // Given a tracker with a custom buffer size
        tracker.setBufferSize(128);
        String key = "testKey";
        long now = System.currentTimeMillis();
        // When we obtain a buffer and add an element
        CyclicBuffer<Object> buffer = tracker.getOrCreate(key, now);
        buffer.add(new Object());
        // Then the buffer should contain the element irrespective of the buffer size setting
        assertEquals(1, buffer.length(), "Buffer should contain the added element even after changing buffer size");
        assertEquals(128, tracker.getBufferSize(), "Tracker should still report the custom buffer size");
    }

    @ParameterizedTest(name = "[{index}] setBufferSize({0}) → expected {1}")
    @MethodSource("bufferSizeProvider")
    void setBufferSize_variousValues_updatesCorrectly(int inputSize, int expectedSize, String description) {
        // Given a fresh tracker (handled by @BeforeEach)
        // When we set the buffer size to the supplied input value
        tracker.setBufferSize(inputSize);
        // Then getBufferSize() should return the expected value
        assertEquals(expectedSize, tracker.getBufferSize(), description);
    }
}