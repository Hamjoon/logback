package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;

class AsyncAppenderBase_getMaxFlushTime_Test {

    /**
     * The appender instance used in the tests.
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    /**
     * A minimal context required by {@link AsyncAppenderBase}.
     */
    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and appender for each test to avoid cross‑test
        // interference.
        context = new ContextBase();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped if a test started it.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> sequentialSetProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(500, 250, 250), org.junit.jupiter.params.provider.Arguments.of(100, 0, 0), org.junit.jupiter.params.provider.Arguments.of(42, -12_345, -12_345));
    }

    @Test
    @DisplayName("Default maxFlushTime should be AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME")
    void defaultMaxFlushTime() {
        // The default constant is defined in the class as 1000.
        int expected = AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME;
        assertEquals(expected, asyncAppender.getMaxFlushTime(), "The default maxFlushTime should match the constant value.");
    }

    @Test
    @DisplayName("setMaxFlushTime should change the value returned by getMaxFlushTime")
    void setCustomMaxFlushTime() {
        // a value different from the default
        int customValue = 2_500;
        asyncAppender.setMaxFlushTime(customValue);
        assertEquals(customValue, asyncAppender.getMaxFlushTime(), "After setting a custom value, getMaxFlushTime should return it.");
    }

    @Test
    @DisplayName("setMaxFlushTime should accept negative values (edge case)")
    void setNegativeMaxFlushTime() {
        int negativeValue = -1;
        asyncAppender.setMaxFlushTime(negativeValue);
        assertEquals(negativeValue, asyncAppender.getMaxFlushTime(), "Negative values should be stored and returned unchanged.");
    }

    @Test
    @DisplayName("setMaxFlushTime should accept a positive value")
    void setPositiveMaxFlushTime() {
        int custom = 5_000;
        asyncAppender.setMaxFlushTime(custom);
        assertEquals(custom, asyncAppender.getMaxFlushTime(), "Getter must return the positive value set via setter.");
    }

    @Test
    @DisplayName("setMaxFlushTime should accept zero")
    void setZeroMaxFlushTime() {
        asyncAppender.setMaxFlushTime(0);
        assertEquals(0, asyncAppender.getMaxFlushTime(), "Zero should be stored and returned unchanged.");
    }

    @Test
    @DisplayName("setMaxFlushTime should handle Integer.MAX_VALUE")
    void setMaximumIntegerValue() {
        int max = Integer.MAX_VALUE;
        asyncAppender.setMaxFlushTime(max);
        assertEquals(max, asyncAppender.getMaxFlushTime(), "Maximum int value must be stored correctly.");
    }

    @Test
    @DisplayName("Calling getMaxFlushTime() repeatedly returns the same default")
    void idempotenceOfGetter() {
        int first = asyncAppender.getMaxFlushTime();
        int second = asyncAppender.getMaxFlushTime();
        int third = asyncAppender.getMaxFlushTime();
        assertEquals(first, second);
        assertEquals(second, third);
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, first);
    }

    @Test
    @DisplayName("Getter after appender start")
    void getterAfterStart() {
        // initialize internal structures
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender should be started.");
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, asyncAppender.getMaxFlushTime(), "Starting the appender must not modify maxFlushTime.");
    }

    @Test
    @DisplayName("Getter after appender stop")
    void getterAfterStop() {
        asyncAppender.start();
        asyncAppender.stop();
        assertFalse(asyncAppender.isStarted(), "Appender should be stopped.");
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, asyncAppender.getMaxFlushTime(), "Stopping the appender must not modify maxFlushTime.");
    }

    @Test
    @DisplayName("Getter after unrelated configuration changes")
    void getterAfterUnrelatedConfigChanges() {
        // Change other configuration properties
        asyncAppender.setQueueSize(1024);
        asyncAppender.setNeverBlock(true);
        asyncAppender.setDiscardingThreshold(50);
        // Verify maxFlushTime remains untouched
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, asyncAppender.getMaxFlushTime(), "Unrelated setters must not affect maxFlushTime.");
    }

    @ParameterizedTest(name = "{index} => first={0}, second={1}, expected={2}")
    @MethodSource("sequentialSetProvider")
    @DisplayName("Multiple sequential setMaxFlushTime calls")
    void multipleSequentialSetMaxFlushTime(int firstValue, int secondValue, int expected) {
        asyncAppender.setMaxFlushTime(firstValue);
        asyncAppender.setMaxFlushTime(secondValue);
        assertEquals(expected, asyncAppender.getMaxFlushTime(), "The last set value should be returned.");
    }

    @Test
    @DisplayName("Setter should accept Integer.MIN_VALUE")
    void setterWithIntegerMinValue() {
        int min = Integer.MIN_VALUE;
        asyncAppender.setMaxFlushTime(min);
        assertEquals(min, asyncAppender.getMaxFlushTime(), "Integer.MIN_VALUE must be stored correctly.");
    }

    @Test
    @DisplayName("Reset to default using constant")
    void resetToDefaultUsingConstant() {
        // change from default
        asyncAppender.setMaxFlushTime(2_000);
        assertEquals(2_000, asyncAppender.getMaxFlushTime(), "Custom value should be stored.");
        asyncAppender.setMaxFlushTime(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME);
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, asyncAppender.getMaxFlushTime(), "Setting to the constant must reset to the default value.");
    }

    @Test
    @DisplayName("Getter after concurrent modifications (basic thread‑safety check)")
    void getterAfterConcurrentModifications() throws InterruptedException, ExecutionException {
        final int VAL_A = 3_000;
        final int VAL_B = 4_000;
        final int ITERATIONS = 10_000;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<Void> setA = () -> {
            for (int i = 0; i < ITERATIONS; i++) {
                asyncAppender.setMaxFlushTime(VAL_A);
            }
            return null;
        };
        Callable<Void> setB = () -> {
            for (int i = 0; i < ITERATIONS; i++) {
                asyncAppender.setMaxFlushTime(VAL_B);
            }
            return null;
        };
        Future<Void> fA = executor.submit(setA);
        Future<Void> fB = executor.submit(setB);
        // Wait for both threads to finish
        fA.get();
        fB.get();
        executor.shutdownNow();
        int result = asyncAppender.getMaxFlushTime();
        assertTrue(result == VAL_A || result == VAL_B, "Result should be either 3000 or 4000 after concurrent writes, but was: " + result);
    }
}
