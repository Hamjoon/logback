package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;

class AsyncAppenderBase_setMaxFlushTime_Test {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeAll
    static void setupBeforeAll() {
        // shared context for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the appender is stopped if it was started by a test
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    private static Stream<Arguments> provideVariousMaxFlushTimes() {
        return Stream.of(// explicit default
        Arguments.of(1000), // edge case zero
        Arguments.of(0), // simple negative
        Arguments.of(-1), // larger positive
        Arguments.of(5000), // upper int bound
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void defaultMaxFlushTimeIsCorrect() {
        // given – a newly created AsyncAppenderBase (setup done in @BeforeEach)
        // when – we query the current max flush time
        int actual = asyncAppenderBase.getMaxFlushTime();
        // then – it should equal the constant defined in the class
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, actual, "Default maxFlushTime should match the constant");
    }

    @Test
    void setMaxFlushTimeUpdatesValue() {
        // given
        int newValue = 2500;
        // when
        asyncAppenderBase.setMaxFlushTime(newValue);
        int actual = asyncAppenderBase.getMaxFlushTime();
        // then
        assertEquals(newValue, actual, "setMaxFlushTime should update the internal maxFlushTime field");
    }

    @Test
    void setMaxFlushTimeAcceptsNegativeValues() {
        // given
        int negativeValue = -42;
        // when
        asyncAppenderBase.setMaxFlushTime(negativeValue);
        int actual = asyncAppenderBase.getMaxFlushTime();
        // then
        assertEquals(negativeValue, actual, "setMaxFlushTime should accept negative values (no validation performed)");
    }

    /**
     * Verifies that {@code setMaxFlushTime} stores any integer value
     * (including zero, negative numbers and the extreme int bounds).
     */
    @ParameterizedTest(name = "setMaxFlushTime({0}) → getMaxFlushTime() == {0}")
    @MethodSource("provideVariousMaxFlushTimes")
    void setMaxFlushTimeStoresArbitraryIntegers(int value) {
        asyncAppenderBase.setMaxFlushTime(value);
        assertEquals(value, asyncAppenderBase.getMaxFlushTime(), "Getter should return the value that was set");
    }

    @Test
    void secondSetOverridesFirst() {
        // first call
        asyncAppenderBase.setMaxFlushTime(200);
        // second call – should overwrite the previous value
        asyncAppenderBase.setMaxFlushTime(300);
        assertEquals(300, asyncAppenderBase.getMaxFlushTime(), "A later call to setMaxFlushTime should replace the earlier value");
    }

    @Test
    void acceptsIntegerMinValue() {
        asyncAppenderBase.setMaxFlushTime(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, asyncAppenderBase.getMaxFlushTime(), "Setter must accept Integer.MIN_VALUE");
    }

    @Test
    void setMaxFlushTimeWorksAfterStart() {
        // Attach a mock appender so that start() does not fail
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender = mock(Appender.class);
        asyncAppenderBase.addAppender(mockAppender);
        // start the worker thread
        asyncAppenderBase.start();
        asyncAppenderBase.setMaxFlushTime(12345);
        assertEquals(12345, asyncAppenderBase.getMaxFlushTime(), "Value should be stored correctly even after the appender has been started");
    }

    @Test
    void settingMaxFlushTimeDoesNotChangeQueueSize() {
        asyncAppenderBase.setMaxFlushTime(2500);
        assertEquals(2500, asyncAppenderBase.getMaxFlushTime(), "maxFlushTime should be set correctly");
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppenderBase.getQueueSize(), "Changing maxFlushTime must not affect the queue size");
    }

    @Test
    void maxFlushTimePersistsAcrossLifecycle() {
        // First start
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender1 = mock(Appender.class);
        asyncAppenderBase.addAppender(mockAppender1);
        asyncAppenderBase.start();
        asyncAppenderBase.stop();
        // Second start
        @SuppressWarnings("unchecked")
        Appender<Integer> mockAppender2 = mock(Appender.class);
        asyncAppenderBase.addAppender(mockAppender2);
        asyncAppenderBase.start();
        // Change the value after the second start
        asyncAppenderBase.setMaxFlushTime(750);
        assertEquals(750, asyncAppenderBase.getMaxFlushTime(), "maxFlushTime should persist after start‑stop‑start cycles");
    }
}