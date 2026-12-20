package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.status.StatusUtil;

class AsyncAppenderBase_setMaxFlushTime_Test {

    private AsyncAppenderBase<Integer> asyncAppender;

    private ContextBase context;

    /**
     * Simple no‑op appender used to satisfy the requirement of having at
     * least one attached appender when the AsyncAppenderBase is started.
     */
    private static class NOPAppender<E> extends UnsynchronizedAppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // intentionally empty – we only need a concrete appender instance
        }
    }

    /**
     * Create a fresh AsyncAppenderBase instance for each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    /**
     * Stop the appender if it was started during a test.
     */
    @AfterEach
    void teardownAfterEach() {
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    static Stream<Integer> singleValueProvider() {
        return Stream.of(// typical positive value
        500, // zero
        0, // negative value
        -1, // largest int
        Integer.MAX_VALUE, // default constant
        AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME);
    }

    /**
     * Verify that the default maxFlushTime matches the constant defined in the class.
     */
    @Test
    void defaultMaxFlushTime_isDefinedConstant() {
        // The default is defined as 1000 in AsyncAppenderBase
        int expectedDefault = AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME;
        assertEquals(expectedDefault, asyncAppender.getMaxFlushTime(), "Default maxFlushTime should match the class constant");
    }

    /**
     * Setting a positive value before start should be reflected by the getter.
     */
    @Test
    void setMaxFlushTime_beforeStart_updatesValue() {
        int newValue = 2500;
        asyncAppender.setMaxFlushTime(newValue);
        assertEquals(newValue, asyncAppender.getMaxFlushTime(), "maxFlushTime should be updated after setter call before start");
    }

    /**
     * Setting a value after the appender has been started should also update the field.
     */
    @Test
    void setMaxFlushTime_afterStart_updatesValue() {
        // start the appender with a simple NOP appender so the worker thread can run
        asyncAppender.addAppender(new NOPAppender<>());
        asyncAppender.start();
        int newValue = 1500;
        asyncAppender.setMaxFlushTime(newValue);
        assertEquals(newValue, asyncAppender.getMaxFlushTime(), "maxFlushTime should be updated after setter call when appender is started");
    }

    /**
     * The setter accepts zero and negative values – the class does not guard against them.
     */
    @Test
    void setMaxFlushTime_allowsZeroAndNegativeValues() {
        asyncAppender.setMaxFlushTime(0);
        assertEquals(0, asyncAppender.getMaxFlushTime(), "maxFlushTime should accept zero");
        int negative = -123;
        asyncAppender.setMaxFlushTime(negative);
        assertEquals(negative, asyncAppender.getMaxFlushTime(), "maxFlushTime should accept negative values (no validation performed)");
    }

    /**
     * Ensure that changing maxFlushTime does not interfere with normal start/stop lifecycle.
     */
    @Test
    void lifecycle_isUnaffectedByChangingMaxFlushTime() {
        asyncAppender.setMaxFlushTime(2000);
        asyncAppender.addAppender(new NOPAppender<>());
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender should be started");
        asyncAppender.stop();
        assertFalse(asyncAppender.isStarted(), "Appender should be stopped");
        // verify that the worker thread has terminated without throwing
        assertFalse(asyncAppender.worker.isAlive(), "Worker thread should have terminated after stop");
    }

    /**
     * Test a variety of single‑call values (typical, zero, negative, max int,
     * default constant). The expected behaviour is that the getter returns the
     * exact value that was set.
     */
    @ParameterizedTest(name = "[{index}] setMaxFlushTime({0}) → getMaxFlushTime() == {0}")
    @MethodSource("singleValueProvider")
    void setMaxFlushTime_singleCalls(int value) {
        asyncAppender.setMaxFlushTime(value);
        assertEquals(value, asyncAppender.getMaxFlushTime(), "maxFlushTime should store the value passed to the setter");
    }

    /**
     * Verify that multiple successive calls overwrite the previous value.
     * The final getter call must reflect the last value supplied.
     */
    @Test
    void setMaxFlushTime_multipleCalls_overwritePrevious() {
        asyncAppender.setMaxFlushTime(200);
        assertEquals(200, asyncAppender.getMaxFlushTime(), "First set should be reflected");
        asyncAppender.setMaxFlushTime(800);
        assertEquals(800, asyncAppender.getMaxFlushTime(), "Second set should overwrite the first");
        asyncAppender.setMaxFlushTime(-500);
        assertEquals(-500, asyncAppender.getMaxFlushTime(), "Third set (negative) should overwrite the second");
    }

    /**
     * Ensure that the setter works before the appender is started.
     */
    @Test
    void setMaxFlushTime_beforeStart_isEffective() {
        asyncAppender.setMaxFlushTime(1234);
        assertEquals(1234, asyncAppender.getMaxFlushTime(), "Value set before start must be returned by the getter");
    }

    /**
     * Ensure that the setter still works after the appender has been stopped.
     */
    @Test
    void setMaxFlushTime_afterStop_isEffective() {
        // start and then stop the appender to put it into the stopped state
        asyncAppender.addAppender(new NOPAppender<>());
        asyncAppender.start();
        asyncAppender.stop();
        asyncAppender.setMaxFlushTime(777);
        assertEquals(777, asyncAppender.getMaxFlushTime(), "Value set after stop must be stored correctly");
    }

    /**
     * Test the extreme negative bound (Integer.MIN_VALUE). The class does not
     * perform validation, so the exact value must be stored.
     */
    @Test
    void setMaxFlushTime_intMin_isStored() {
        asyncAppender.setMaxFlushTime(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, asyncAppender.getMaxFlushTime(), "Integer.MIN_VALUE should be stored without alteration");
    }

    /**
     * Verify that setting {@code maxFlushTime} does not unintentionally modify
     * other configuration fields such as {@code queueSize} and
     * {@code discardingThreshold}.
     */
    @Test
    void setMaxFlushTime_hasNoSideEffectsOnOtherFields() {
        // capture defaults before the call
        // should be 256
        int defaultQueueSize = asyncAppender.getQueueSize();
        // should be -1 (UNDEFINED)
        int defaultDiscardingThreshold = asyncAppender.getDiscardingThreshold();
        asyncAppender.setMaxFlushTime(400);
        assertEquals(400, asyncAppender.getMaxFlushTime(), "maxFlushTime should be updated");
        assertEquals(defaultQueueSize, asyncAppender.getQueueSize(), "queueSize must remain unchanged after setting maxFlushTime");
        assertEquals(defaultDiscardingThreshold, asyncAppender.getDiscardingThreshold(), "discardingThreshold must remain unchanged after setting maxFlushTime");
    }
}