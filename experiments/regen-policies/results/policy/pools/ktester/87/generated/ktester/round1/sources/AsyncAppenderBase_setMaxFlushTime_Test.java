package ch.qos.logback.core;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AsyncAppenderBase_setMaxFlushTime_Test {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests – required only if the appender is started
        context = new ContextBase();
        // attach a simple status listener so that any internal errors are visible in the test output
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.setContext(context);
        context.getStatusManager().add(listener);
        listener.start();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is terminated if the test started the appender
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Print any status messages that may have been collected during the tests
        StatusPrinter.printInCaseOfErrorsOrWarnings(context);
    }

    @Test
    void defaultMaxFlushTime_isDefinedByConstant() {
        // GIVEN – a freshly created AsyncAppenderBase (setup in @BeforeEach)
        // WHEN – we query the max flush time
        int actual = asyncAppenderBase.getMaxFlushTime();
        // THEN – it must match the public constant
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, actual, "Default maxFlushTime should equal DEFAULT_MAX_FLUSH_TIME constant");
    }

    @Test
    void setMaxFlushTime_updatesInternalState() {
        // GIVEN
        int newValue = 2_500;
        // WHEN
        asyncAppenderBase.setMaxFlushTime(newValue);
        // THEN
        assertEquals(newValue, asyncAppenderBase.getMaxFlushTime(), "maxFlushTime should reflect the value set via setMaxFlushTime");
    }

    @Test
    void setMaxFlushTime_survivesStartStopLifecycle() {
        // GIVEN – configure the value before the appender is started
        int input = 3_000;
        int expected = 3_000;
        asyncAppenderBase.setMaxFlushTime(input);
        // start creates the worker thread
        asyncAppenderBase.start();
        // WHEN – stop the appender (which shuts down the worker thread)
        asyncAppenderBase.stop();
        // THEN – the value must still be the one we configured
        assertEquals(expected, asyncAppenderBase.getMaxFlushTime(), "maxFlushTime must retain the configured value after start/stop");
    }

    @Test
    void setMaxFlushTime_allowsNegativeValues() {
        // GIVEN
        int negativeValue = -42;
        // WHEN
        asyncAppenderBase.setMaxFlushTime(negativeValue);
        // THEN
        assertEquals(negativeValue, asyncAppenderBase.getMaxFlushTime(), "maxFlushTime should accept negative values (no validation in the class)");
    }

    /**
     * Parameterized test that verifies {@code setMaxFlushTime} stores the supplied value
     * and that {@code getMaxFlushTime} returns exactly the same value.
     *
     * The data set covers typical, boundary and extreme values, including zero,
     * a negative number and {@code Integer.MAX_VALUE}.
     */
    @ParameterizedTest(name = "setMaxFlushTime({0}) → getMaxFlushTime() == {1}")
    @CsvSource({ // typical positive value
    // zero – allowed by the implementation
    "2000, 2000", // negative value – no validation performed
    "0, 0", // extreme positive value (no overflow)
    "-5, -5", "2147483647, 2147483647" })
    void setMaxFlushTime_updatesAndRetrievesCorrectly(int input, int expected) {
        // GIVEN
        // WHEN
        asyncAppenderBase.setMaxFlushTime(input);
        // THEN
        assertEquals(expected, asyncAppenderBase.getMaxFlushTime(), "maxFlushTime should reflect the value set via setMaxFlushTime");
    }
}
