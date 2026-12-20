package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// kept from the template; not strictly required
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getDiscardingThreshold_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid side‑effects.
        asyncAppenderBase = new AsyncAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started by a test to clean up the worker thread.
        if (asyncAppenderBase != null && asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        asyncAppenderBase = null;
    }

    private static Stream<Arguments> explicitThresholdProvider() {
        return Stream.of(Arguments.of(0), Arguments.of(50), // negative value other than UNDEFINED
        Arguments.of(-5));
    }

    private static Stream<Arguments> extremeThresholdProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("Default discarding threshold should be UNDEFINED (-1)")
    void defaultDiscardingThreshold() {
        // GIVEN a newly created AsyncAppenderBase (setup in @BeforeEach)
        // WHEN we query the discarding threshold
        int threshold = asyncAppenderBase.getDiscardingThreshold();
        // THEN it should be the constant UNDEFINED defined in AsyncAppenderBase
        assertEquals(AsyncAppenderBase.UNDEFINED, threshold, "The default discarding threshold must be UNDEFINED");
    }

    @Test
    @DisplayName("Setter should update the discarding threshold")
    void setAndGetDiscardingThreshold() {
        // GIVEN a specific threshold value
        int expected = 123;
        // WHEN we set it
        asyncAppenderBase.setDiscardingThreshold(expected);
        // THEN the getter must return the same value
        assertEquals(expected, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the value set via setter");
    }

    @Test
    @DisplayName("Setting a negative threshold other than UNDEFINED is allowed")
    void setNegativeThreshold() {
        // GIVEN a negative value that is not the UNDEFINED constant
        int negative = -5;
        // WHEN we set it
        asyncAppenderBase.setDiscardingThreshold(negative);
        // THEN the getter reflects the value
        assertEquals(negative, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the negative value that was set");
    }

    @ParameterizedTest(name = "[{index}] setDiscardingThreshold({0}) → get = {0}")
    @MethodSource("extremeThresholdProvider")
    @DisplayName("Getter should correctly return extreme int values")
    void extremeThresholdValues(int extremeValue) {
        asyncAppenderBase.setDiscardingThreshold(extremeValue);
        assertEquals(extremeValue, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the extreme value that was set");
    }

    @Test
    @DisplayName("Getter returns UNDEFINED when explicitly set to -1")
    void setUndefinedConstant() {
        asyncAppenderBase.setDiscardingThreshold(AsyncAppenderBase.UNDEFINED);
        assertEquals(AsyncAppenderBase.UNDEFINED, asyncAppenderBase.getDiscardingThreshold(), "Getter should return UNDEFINED when it is explicitly set");
    }

    @Test
    @DisplayName("Get discarding threshold after start")
    void getDiscardingThresholdAfterStart() {
        // GIVEN a threshold value and a started appender
        asyncAppenderBase.setDiscardingThreshold(20);
        // start should not modify the threshold
        asyncAppenderBase.start();
        // WHEN we query the threshold
        int actual = asyncAppenderBase.getDiscardingThreshold();
        // THEN it must remain unchanged
        assertEquals(20, actual, "Threshold must stay unchanged after start()");
    }

    @Test
    @DisplayName("Get discarding threshold after stop")
    void getDiscardingThresholdAfterStop() {
        // GIVEN a threshold value, start and then stop the appender
        asyncAppenderBase.setDiscardingThreshold(30);
        asyncAppenderBase.start();
        asyncAppenderBase.stop();
        // WHEN we query the threshold
        int actual = asyncAppenderBase.getDiscardingThreshold();
        // THEN it must still be the value that was set before lifecycle calls
        assertEquals(30, actual, "Threshold must stay unchanged after stop()");
    }

    @Test
    @DisplayName("Get discarding threshold after multiple updates")
    void multipleUpdates() {
        // GIVEN two successive updates
        asyncAppenderBase.setDiscardingThreshold(10);
        asyncAppenderBase.setDiscardingThreshold(40);
        // WHEN we query the threshold
        int actual = asyncAppenderBase.getDiscardingThreshold();
        // THEN the last set value must be returned
        assertEquals(40, actual, "Getter should reflect the most recent set value");
    }

    @Test
    @DisplayName("Get discarding threshold after changing queue size")
    void thresholdAfterQueueSizeChange() {
        // GIVEN a larger queue size and a valid discarding threshold
        asyncAppenderBase.setQueueSize(1000);
        asyncAppenderBase.setDiscardingThreshold(800);
        // WHEN we query the threshold
        int actual = asyncAppenderBase.getDiscardingThreshold();
        // THEN it must match the value we set, independent of queue size
        assertEquals(800, actual, "Threshold should be returned correctly after queue size alteration");
    }
}