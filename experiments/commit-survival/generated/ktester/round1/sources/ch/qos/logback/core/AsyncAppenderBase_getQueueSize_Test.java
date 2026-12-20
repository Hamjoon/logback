package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getQueueSize_Test {

    private AsyncAppenderBase<Integer> asyncAppender;

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and AsyncAppenderBase instance for each test
        context = new ContextBase();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and references are cleared
        if (asyncAppender != null && asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        asyncAppender = null;
        context = null;
    }

    private static Stream<Arguments> queueSizeProvider() {
        return Stream.of(// smallest positive
        Arguments.of(1), // default constant
        Arguments.of(256), // typical custom size
        Arguments.of(512), // edge case zero
        Arguments.of(0), // negative value
        Arguments.of(-10), // extreme upper bound
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void defaultQueueSize_ShouldBe256() {
        // The default queue size is defined by the constant DEFAULT_QUEUE_SIZE (256)
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppender.getQueueSize(), "Default queue size should match DEFAULT_QUEUE_SIZE constant");
    }

    @Test
    void setQueueSize_ShouldUpdateQueueSize() {
        int newSize = 512;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Queue size should reflect the value set via setQueueSize()");
    }

    @Test
    void setQueueSize_ToZero_ShouldAllowZero() {
        // Although a zero size queue is not practical, the setter does not guard against it.
        // This test ensures the getter reflects the exact value passed to the setter.
        int newSize = 0;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Queue size should be zero after setting it to zero");
    }

    @Test
    void setQueueSize_ToNegative_ShouldReflectNegativeValue() {
        // The class does not validate the argument, so the getter should return the same value.
        int newSize = -10;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Queue size should reflect negative values passed to setQueueSize()");
    }

    @Test
    void startAppendedQueueSizeRemains() {
        // Configure a larger queue, start the appender and verify the size stays the same.
        int configured = 1024;
        asyncAppender.setQueueSize(configured);
        // start may allocate the internal BlockingQueue
        asyncAppender.start();
        assertEquals(configured, asyncAppender.getQueueSize(), "Queue size must remain the configured value after start()");
    }

    @Test
    void startStopDoesNotChangeQueueSize() {
        // Set queue size, start and stop the appender, then verify the getter is unchanged.
        int configured = 256;
        asyncAppender.setQueueSize(configured);
        asyncAppender.start();
        asyncAppender.stop();
        assertEquals(configured, asyncAppender.getQueueSize(), "Queue size should stay constant after start/stop lifecycle");
    }

    @Test
    void setQueueSizeAfterStart_NegativeValue() {
        // After the appender has been started, set a negative size and ensure the getter reflects it.
        asyncAppender.start();
        int newSize = -5;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Getter must return the negative value set after start()");
    }

    @Test
    void setQueueSizeAfterStart_ZeroValue() {
        // Change the size to zero while the appender is running.
        asyncAppender.start();
        int newSize = 0;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Getter must return zero when set after the appender is already running");
    }

    @Test
    void smallestPositiveQueueSize() {
        // Verify that the smallest positive non‑zero value (1) is reported correctly.
        int newSize = 1;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Queue size should be exactly 1 when set to the smallest positive value");
    }

    @Test
    void integerMaxValueQueueSize() {
        // Ensure that Integer.MAX_VALUE does not overflow or get truncated.
        int newSize = Integer.MAX_VALUE;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Getter must correctly return Integer.MAX_VALUE");
    }

    @Test
    void explicitDefaultQueueSizeBeforeStart() {
        // Explicitly set the queue size to the default constant before starting.
        int newSize = AsyncAppenderBase.DEFAULT_QUEUE_SIZE;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Explicitly setting to DEFAULT_QUEUE_SIZE should be reflected");
    }

    @Test
    void multipleSetQueueSizeCalls_LastOneWins() {
        // Call setQueueSize twice and verify the last call wins.
        asyncAppender.setQueueSize(256);
        asyncAppender.setQueueSize(512);
        assertEquals(512, asyncAppender.getQueueSize(), "The last setQueueSize call should overwrite the previous value");
    }

    @Test
    void nonPowerOfTwoQueueSize() {
        // Use a non‑power‑of‑two value and ensure the getter returns it unchanged.
        int newSize = 123;
        asyncAppender.setQueueSize(newSize);
        assertEquals(newSize, asyncAppender.getQueueSize(), "Getter must return the exact non‑power‑of‑two value that was set");
    }

    @ParameterizedTest(name = "[{index}] queueSize={0} → expected={0}")
    @MethodSource("queueSizeProvider")
    void setQueueSize_Parameterized(int queueSize) {
        // Parameterized version of the simple set/get verification.
        asyncAppender.setQueueSize(queueSize);
        assertEquals(queueSize, asyncAppender.getQueueSize(), "Getter should return the exact value supplied to setQueueSize()");
    }
}
