package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getMaxFlushTime_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test. A Context is not required for the
        // getter, but many Logback components expect a non‑null context, so we set one.
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid leaking the internal worker thread.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    @Test
    void defaultMaxFlushTimeIsReturned() {
        // GIVEN – a newly created AsyncAppenderBase (setup in @BeforeEach)
        // WHEN
        int maxFlushTime = asyncAppenderBase.getMaxFlushTime();
        // THEN
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, maxFlushTime, "The default maxFlushTime should match the constant defined in AsyncAppenderBase");
    }

    @Test
    void setMaxFlushTimeChangesReturnedValue() {
        // GIVEN
        int newFlushTime = 2500;
        asyncAppenderBase.setMaxFlushTime(newFlushTime);
        // WHEN
        int retrieved = asyncAppenderBase.getMaxFlushTime();
        // THEN
        assertEquals(newFlushTime, retrieved, "After calling setMaxFlushTime the getter should return the newly set value");
    }

    /**
     * Parameterized test covering zero, negative, Integer.MAX_VALUE and Integer.MIN_VALUE.
     */
    @ParameterizedTest(name = "setMaxFlushTime({0}) → getMaxFlushTime() == {0}")
    @CsvSource({ "0", "-200", // Integer.MAX_VALUE
    "2147483647", // Integer.MIN_VALUE
    "-2147483648" })
    void setVariousMaxFlushTimeValues(int value) {
        // GIVEN
        asyncAppenderBase.setMaxFlushTime(value);
        // WHEN
        int result = asyncAppenderBase.getMaxFlushTime();
        // THEN
        assertEquals(value, result, "Getter must return exactly the value that was set, regardless of sign or magnitude");
    }

    @Test
    void sequentialUpdatesReflectLastValue() {
        // GIVEN – first update
        asyncAppenderBase.setMaxFlushTime(1000);
        assertEquals(1000, asyncAppenderBase.getMaxFlushTime(), "After first update getter should return 1000");
        // WHEN – second update
        asyncAppenderBase.setMaxFlushTime(300);
        // THEN
        assertEquals(300, asyncAppenderBase.getMaxFlushTime(), "After second update getter should reflect 300");
        // WHEN – third update
        asyncAppenderBase.setMaxFlushTime(800);
        // THEN
        assertEquals(800, asyncAppenderBase.getMaxFlushTime(), "After third update getter should reflect the last value (800)");
    }

    @Test
    void getterRemainsAfterStartAndStopLifecycle() {
        // GIVEN
        int configured = 1500;
        asyncAppenderBase.setMaxFlushTime(configured);
        // start may spawn internal worker thread
        asyncAppenderBase.start();
        // stop should clean up but not alter maxFlushTime
        asyncAppenderBase.stop();
        // WHEN
        int afterLifecycle = asyncAppenderBase.getMaxFlushTime();
        // THEN
        assertEquals(configured, afterLifecycle, "Lifecycle start/stop must not modify maxFlushTime");
    }

    @Test
    void getterUnaffectedByUnrelatedSetters() {
        // GIVEN – set maxFlushTime to a known value
        int flush = 2500;
        asyncAppenderBase.setMaxFlushTime(flush);
        // WHEN – change other configuration properties
        asyncAppenderBase.setQueueSize(512);
        asyncAppenderBase.setNeverBlock(true);
        // THEN – maxFlushTime should stay the same
        assertEquals(flush, asyncAppenderBase.getMaxFlushTime(), "Changing unrelated properties must not affect maxFlushTime");
    }

    @Test
    void resetToDefaultConstantWorks() {
        // GIVEN – custom value first
        asyncAppenderBase.setMaxFlushTime(4000);
        assertEquals(4000, asyncAppenderBase.getMaxFlushTime(), "Custom value should be reflected before resetting");
        // WHEN – reset to the default constant
        asyncAppenderBase.setMaxFlushTime(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME);
        // THEN
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, asyncAppenderBase.getMaxFlushTime(), "After resetting to DEFAULT_MAX_FLUSH_TIME the getter must return the default value (1000)");
    }
}