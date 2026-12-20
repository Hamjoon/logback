package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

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
        // Nothing to clean up for this simple class.
        tracker = null;
    }

    /**
     * Supplies the data for {@link #setBufferSize_updatesInternalState(int, int)}.
     * Each {@link Arguments} instance contains the input value and the expected
     * value returned by {@code getBufferSize()}.
     */
    private static Stream<Arguments> provideBufferSizeValues() {
        return Stream.of(Arguments.of(128, 128), Arguments.of(0, 0), Arguments.of(-1, -1), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(256, 256), Arguments.of(1, 1), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), Arguments.of(257, 257), Arguments.of(1024, 1024), Arguments.of(50, 50));
    }

    @Test
    void defaultBufferSize_isInitializedCorrectly() {
        // The tracker should start with the constant DEFAULT_BUFFER_SIZE (256).
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize(), "Default buffer size should match the constant defined in CyclicBufferTracker");
    }

//     @Test
//     void setBufferSize_updatesInternalState() {
//         tracker.setBufferSize(bufferSize);
//         assertEquals(expected, tracker.getBufferSize(), () -> "After setting bufferSize to " + bufferSize + " the getter should return " + expected);
//     }

    @Test
    void setBufferSize_multipleCalls_lastValueWins() {
        // First assignment
        tracker.setBufferSize(50);
        assertEquals(50, tracker.getBufferSize(), "First assignment should be reflected");
        // Second assignment
        tracker.setBufferSize(75);
        assertEquals(75, tracker.getBufferSize(), "Second assignment should overwrite the first");
        // Third (final) assignment
        tracker.setBufferSize(25);
        assertEquals(25, tracker.getBufferSize(), "After three sequential calls the getter must reflect the last value (25)");
    }

    @Test
    void setBufferSize_zero_isAccepted() {
        // The implementation does not guard against zero, so we verify the observable state.
        tracker.setBufferSize(0);
        assertEquals(0, tracker.getBufferSize(), "Zero is a valid integer for the setter – the getter should reflect it");
    }

    @Test
    void setBufferSize_negative_isAccepted() {
        // Likewise for negative values – the class does not enforce constraints.
        int negative = -100;
        tracker.setBufferSize(negative);
        assertEquals(negative, tracker.getBufferSize(), "Negative values are accepted by the setter and reflected by the getter");
    }
}