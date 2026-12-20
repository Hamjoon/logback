package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_getBufferSize_Test {

    private CyclicBufferTracker<Object> tracker;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference (helps GC in large test suites)
        tracker = null;
    }

    private static Stream<Arguments> provideZeroAndNegativeValues() {
        return Stream.of(// zero
        arguments(0), // negative
        arguments(-10));
    }

    private static Stream<Arguments> provideMultipleSetCalls() {
        return Stream.of(arguments(128, 512), arguments(-5, 0));
    }

    private static Stream<Arguments> provideExtremeIntegerValues() {
        return Stream.of(arguments(Integer.MAX_VALUE), arguments(Integer.MIN_VALUE));
    }

    @Test
    void defaultBufferSize_is256() {
        // given – a newly constructed tracker (already created in @BeforeEach)
        // when
        int size = tracker.getBufferSize();
        // then
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, size, "The default buffer size should match the constant DEFAULT_BUFFER_SIZE");
    }

    @Test
    void setBufferSize_updatesValue() {
        // given
        int newSize = 1024;
        assertNotEquals(newSize, tracker.getBufferSize(), "Pre‑condition: the new size must differ from the default");
        // when
        tracker.setBufferSize(newSize);
        int retrievedSize = tracker.getBufferSize();
        // then
        assertEquals(newSize, retrievedSize, "After calling setBufferSize the getter should return the new value");
    }

    @Test
    void setBufferSize_multipleCallsReflectLatestValue() {
        // given
        int firstSize = 512;
        int secondSize = 2048;
        // when
        tracker.setBufferSize(firstSize);
        assertEquals(firstSize, tracker.getBufferSize(), "First set should be reflected");
        tracker.setBufferSize(secondSize);
        // then
        assertEquals(secondSize, tracker.getBufferSize(), "Second set should overwrite the previous value");
    }

    /**
     * Verify that setting zero or a negative value is accepted (the class does not validate).
     */
    @ParameterizedTest(name = "[{index}] setBufferSize({0}) → getBufferSize() = {0}")
    @MethodSource("provideZeroAndNegativeValues")
    void setBufferSize_allowsZeroAndNegative(int bufferSize) {
        // when
        tracker.setBufferSize(bufferSize);
        int actual = tracker.getBufferSize();
        // then
        assertEquals(bufferSize, actual, "The getter should return exactly the value that was set, even if zero or negative");
    }

    /**
     * Multiple successive calls – verify that the last call wins.
     */
    @ParameterizedTest(name = "[{index}] setBufferSize({0}) then setBufferSize({1}) → getBufferSize() = {1}")
    @MethodSource("provideMultipleSetCalls")
    void setBufferSize_multipleCalls_LastValueWins(int first, int second) {
        // when
        tracker.setBufferSize(first);
        tracker.setBufferSize(second);
        int actual = tracker.getBufferSize();
        // then
        assertEquals(second, actual, "After two calls the getter must reflect the most recent value");
    }

    /**
     * Extreme integer values (Integer.MAX_VALUE and Integer.MIN_VALUE) should be stored unchanged.
     */
    @ParameterizedTest(name = "[{index}] setBufferSize({0}) → getBufferSize() = {0}")
    @MethodSource("provideExtremeIntegerValues")
    void setBufferSize_extremeIntegers(int extremeValue) {
        // when
        tracker.setBufferSize(extremeValue);
        int actual = tracker.getBufferSize();
        // then
        assertEquals(extremeValue, actual, "Extreme integer values must be handled without overflow or truncation");
    }

    /**
     * Verify that two independently created tracker instances maintain separate state.
     */
    @Test
    void independentTrackerInstances_doNotShareState() {
        // given two distinct tracker objects
        CyclicBufferTracker<Object> trackerA = new CyclicBufferTracker<>();
        CyclicBufferTracker<Object> trackerB = new CyclicBufferTracker<>();
        // when we set different buffer sizes on each
        trackerA.setBufferSize(64);
        trackerB.setBufferSize(128);
        // then each instance should return its own value
        assertEquals(64, trackerA.getBufferSize(), "Instance A should retain its own buffer size");
        assertEquals(128, trackerB.getBufferSize(), "Instance B should retain its own buffer size");
    }

    /**
     * After changing the size, resetting to the default constant should bring back the original value.
     */
    @Test
    void resetToDefaultAfterChange_returnsDefault() {
        // given a custom size
        tracker.setBufferSize(200);
        assertEquals(200, tracker.getBufferSize(), "Sanity check – custom size should be applied");
        // when resetting to the class default
        tracker.setBufferSize(CyclicBufferTracker.DEFAULT_BUFFER_SIZE);
        int actual = tracker.getBufferSize();
        // then the default constant must be returned
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, actual, "After resetting, the tracker should report the default buffer size");
    }
}
