package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getDiscardingThreshold_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    @BeforeEach
    void setupBeforeEach() {
        asyncAppenderBase = new AsyncAppenderBase<>();
        // The AsyncAppenderBase needs a Context to operate correctly,
        // even though the getter we test does not depend on it.
        asyncAppenderBase.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread (if started) is stopped to avoid interference
        // with subsequent tests.
        asyncAppenderBase.stop();
    }

    @Test
    @DisplayName("Default discardingThreshold should be UNDEFINED (-1)")
    void defaultDiscardingThreshold_isUndefined() {
        // The constant UNDEFINED is package‑private, so we assert the known value.
        int expectedDefault = -1;
        Assertions.assertEquals(expectedDefault, asyncAppenderBase.getDiscardingThreshold(), "The default discardingThreshold should be -1 (UNDEFINED)");
    }

    @Test
    @DisplayName("Setting discardingThreshold updates the value returned by the getter")
    void setDiscardingThreshold_updatesValue() {
        int newThreshold = 42;
        asyncAppenderBase.setDiscardingThreshold(newThreshold);
        Assertions.assertEquals(newThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the value set via setDiscardingThreshold");
    }

    @Test
    @DisplayName("Setting discardingThreshold to a negative value other than UNDEFINED works")
    void setDiscardingThreshold_negativeValue() {
        int negativeThreshold = -5;
        asyncAppenderBase.setDiscardingThreshold(negativeThreshold);
        Assertions.assertEquals(negativeThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the negative value that was set");
    }

    @Test
    @DisplayName("Setting discardingThreshold to a positive value (100) updates the getter")
    void setDiscardingThreshold_positiveValue() {
        int newThreshold = 100;
        asyncAppenderBase.setDiscardingThreshold(newThreshold);
        Assertions.assertEquals(newThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the value set via setDiscardingThreshold(100)");
    }

    @Test
    @DisplayName("Setting discardingThreshold to zero updates the getter")
    void setDiscardingThreshold_zero() {
        int zeroThreshold = 0;
        asyncAppenderBase.setDiscardingThreshold(zeroThreshold);
        Assertions.assertEquals(zeroThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return 0 after setDiscardingThreshold(0)");
    }

    @Test
    @DisplayName("Setting discardingThreshold to a custom negative value (-5) works")
    void setDiscardingThreshold_customNegative() {
        int negativeThreshold = -5;
        asyncAppenderBase.setDiscardingThreshold(negativeThreshold);
        Assertions.assertEquals(negativeThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the negative value that was set");
    }

    @Test
    @DisplayName("Setting discardingThreshold after start() is reflected by the getter")
    void setDiscardingThreshold_afterStart() {
        // start may initialise internal structures
        asyncAppenderBase.start();
        int newThreshold = 50;
        asyncAppenderBase.setDiscardingThreshold(newThreshold);
        Assertions.assertEquals(newThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the value set after start()");
    }

    @Test
    @DisplayName("Setting discardingThreshold after stop() is reflected by the getter")
    void setDiscardingThreshold_afterStop() {
        asyncAppenderBase.start();
        // bring the appender to stopped state
        asyncAppenderBase.stop();
        int newThreshold = 75;
        asyncAppenderBase.setDiscardingThreshold(newThreshold);
        Assertions.assertEquals(newThreshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the value set after stop()");
    }

    @Test
    @DisplayName("Multiple successive setDiscardingThreshold calls keep the last value")
    void multipleSetDiscardingThreshold_calls() {
        asyncAppenderBase.setDiscardingThreshold(150);
        // last call should win
        asyncAppenderBase.setDiscardingThreshold(200);
        Assertions.assertEquals(200, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the last value set (200)");
    }

    @Test
    @DisplayName("Discarding threshold is independent of queue size")
    void discardingThreshold_independentOfQueueSize() {
        // Reduce the queue size; this must not affect the discardingThreshold field.
        asyncAppenderBase.setQueueSize(10);
        int threshold = 30;
        asyncAppenderBase.setDiscardingThreshold(threshold);
        Assertions.assertEquals(threshold, asyncAppenderBase.getDiscardingThreshold(), "Getter should return the discardingThreshold regardless of queue size");
    }
}
