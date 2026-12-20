package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AsyncAppenderBase_getDiscardingThreshold_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        asyncAppenderBase = new AsyncAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped if it was started during a test.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    private static Stream<Arguments> singleSetterProvider() {
        return Stream.of(// positive value
        Arguments.of(50, 50), // zero
        Arguments.of(0, 0), // negative other than UNDEFINED
        Arguments.of(-5, -5), // explicit UNDEFINED
        Arguments.of(-1, -1), // max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // min int
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    private static Stream<Arguments> queueInteractionProvider() {
        return Stream.of(// threshold lower than queueSize
        Arguments.of(100, 80), // threshold higher than queueSize
        Arguments.of(100, 200));
    }

    @Test
    @DisplayName("Default discarding threshold should be UNDEFINED (-1)")
    void defaultDiscardingThreshold_isUndefined() {
        // When a new AsyncAppenderBase is created, the discarding threshold
        // has not been set, so it should be the constant UNDEFINED (-1).
        int threshold = asyncAppenderBase.getDiscardingThreshold();
        assertEquals(-1, threshold, "The default discarding threshold should be -1 (UNDEFINED).");
    }

    @Test
    @DisplayName("Getter returns the value set via setDiscardingThreshold")
    void getDiscardingThreshold_returnsValueSetBySetter() {
        // Given
        int expected = 128;
        asyncAppenderBase.setDiscardingThreshold(expected);
        // When
        int actual = asyncAppenderBase.getDiscardingThreshold();
        // Then
        assertEquals(expected, actual, "getDiscardingThreshold() should return the value set by setDiscardingThreshold().");
    }

    @Test
    @DisplayName("Setting a negative threshold (including UNDEFINED) is reflected")
    void setNegativeDiscardingThreshold_isReflected() {
        // Given
        // same as UNDEFINED
        int negativeValue = -1;
        asyncAppenderBase.setDiscardingThreshold(negativeValue);
        // When
        int actual = asyncAppenderBase.getDiscardingThreshold();
        // Then
        assertEquals(negativeValue, actual, "Negative values (including UNDEFINED) should be returned unchanged.");
    }

    @Test
    @DisplayName("Repeated calls on a fresh instance always return default")
    void repeatedGetter_callsOnFreshInstance_returnDefault() {
        int first = asyncAppenderBase.getDiscardingThreshold();
        int second = asyncAppenderBase.getDiscardingThreshold();
        int third = asyncAppenderBase.getDiscardingThreshold();
        assertAll(() -> assertEquals(-1, first, "First call should be default"), () -> assertEquals(-1, second, "Second call should be unchanged"), () -> assertEquals(-1, third, "Third call should be unchanged"));
    }

    @Test
    @DisplayName("Repeated calls after setting a value always return that value")
    void repeatedGetter_callsAfterSettingValue_returnSame() {
        asyncAppenderBase.setDiscardingThreshold(30);
        int first = asyncAppenderBase.getDiscardingThreshold();
        int second = asyncAppenderBase.getDiscardingThreshold();
        int third = asyncAppenderBase.getDiscardingThreshold();
        assertAll(() -> assertEquals(30, first, "First call after set"), () -> assertEquals(30, second, "Second call after set"), () -> assertEquals(30, third, "Third call after set"));
    }

    @Test
    @DisplayName("Sequential setDiscardingThreshold calls keep the last value")
    void sequentialUpdates_lastValueIsReturned() {
        asyncAppenderBase.setDiscardingThreshold(10);
        asyncAppenderBase.setDiscardingThreshold(20);
        assertEquals(20, asyncAppenderBase.getDiscardingThreshold(), "After two updates the last value (20) should be returned");
        asyncAppenderBase.setDiscardingThreshold(30);
        asyncAppenderBase.setDiscardingThreshold(-5);
        asyncAppenderBase.setDiscardingThreshold(0);
        assertEquals(0, asyncAppenderBase.getDiscardingThreshold(), "After three updates the last value (0) should be returned");
    }

    @Test
    @DisplayName("Getter returns configured value after start()")
    void getterAfterStart_returnsConfiguredValue() {
        asyncAppenderBase.setDiscardingThreshold(30);
        // start() may rely on queueSize; use default queue size (256) which is fine.
        asyncAppenderBase.start();
        assertTrue(asyncAppenderBase.isStarted(), "Appender should be started");
        assertEquals(30, asyncAppenderBase.getDiscardingThreshold(), "Getter must still return the value set before start");
    }

    @Test
    @DisplayName("Getter returns configured value after stop()")
    void getterAfterStop_returnsConfiguredValue() {
        asyncAppenderBase.setDiscardingThreshold(45);
        asyncAppenderBase.start();
        asyncAppenderBase.stop();
        assertFalse(asyncAppenderBase.isStarted(), "Appender should be stopped");
        assertEquals(45, asyncAppenderBase.getDiscardingThreshold(), "Getter must still return the value after stop");
    }

    @ParameterizedTest(name = "[{index}] queueSize={0}, discardingThreshold={1} → expect {1}")
    @MethodSource("queueInteractionProvider")
    @DisplayName("Queue size changes do not affect discardingThreshold getter")
    void queueSizeInteraction_doesNotAffectGetter(int queueSize, int discardingThreshold) {
        asyncAppenderBase.setQueueSize(queueSize);
        asyncAppenderBase.setDiscardingThreshold(discardingThreshold);
        assertEquals(discardingThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the discardingThreshold irrespective of queueSize");
    }

    @Test
    @DisplayName("Setter accepts any integer value without validation")
    void setterAcceptsArbitraryIntValues() {
        int[] arbitraryValues = { -123456, -1, 0, 1, 9999, Integer.MAX_VALUE, Integer.MIN_VALUE };
        for (int val : arbitraryValues) {
            asyncAppenderBase.setDiscardingThreshold(val);
            assertEquals(val, asyncAppenderBase.getDiscardingThreshold(), "Getter should reflect the arbitrary value " + val);
        }
    }
}
