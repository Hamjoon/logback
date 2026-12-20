package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class AsyncAppenderBase_getQueueSize_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialize a fresh AsyncAppenderBase and a Context for each test
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leaks
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    private static Stream<Arguments> validQueueSizesBeforeStart() {
        return Stream.of(// typical positive value
        Arguments.of(512), // smallest allowed positive value
        Arguments.of(1));
    }

    private static Stream<Arguments> invalidQueueSizesBeforeStart() {
        return Stream.of(// negative value
        Arguments.of(-10), // excessively large value
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void defaultQueueSizeShouldBe256() {
        // Given: a newly created AsyncAppenderBase (setup in @BeforeEach)
        // When: we query its queue size
        int actualQueueSize = asyncAppenderBase.getQueueSize();
        // Then: it should equal the defined default
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, actualQueueSize, "Default queue size should be " + AsyncAppenderBase.DEFAULT_QUEUE_SIZE);
    }

    @Test
    void setQueueSizeShouldUpdateQueueSize() {
        // Given: a newly created AsyncAppenderBase
        int newSize = 1024;
        // When: we set a new queue size
        asyncAppenderBase.setQueueSize(newSize);
        // Then: getQueueSize should reflect the new value
        assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should be updated to the value set via setQueueSize()");
    }

    @Test
    void setQueueSizeToZeroShouldBeReflected() {
        // Edge case: setting the queue size to zero (allowed by the setter)
        int newSize = 0;
        asyncAppenderBase.setQueueSize(newSize);
        assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should reflect a zero value when set");
    }

    @Test
    void setQueueSizeToNegativeShouldBeReflected() {
        // Edge case: setting a negative value (the class does not guard against it)
        int newSize = -5;
        asyncAppenderBase.setQueueSize(newSize);
        assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should reflect the negative value set, as no validation is performed");
    }

    @ParameterizedTest(name = "setQueueSize({0}) before start → getQueueSize() = {0}")
    @MethodSource("validQueueSizesBeforeStart")
    void setValidQueueSizeBeforeStart_ShouldBeReflected(int queueSize) {
        // Given: a fresh AsyncAppenderBase
        // When: we set a valid queue size before the appender is started
        asyncAppenderBase.setQueueSize(queueSize);
        // Then: getQueueSize should return the value we set
        assertEquals(queueSize, asyncAppenderBase.getQueueSize(), "Queue size should be updated to the value set via setQueueSize()");
    }

    @ParameterizedTest(name = "setQueueSize({0}) before start → IllegalArgumentException")
    @MethodSource("invalidQueueSizesBeforeStart")
    void setInvalidQueueSizeBeforeStart_ShouldThrow(int invalidSize) {
        // Given: a fresh AsyncAppenderBase
        // When/Then: setting an illegal size must raise IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.setQueueSize(invalidSize), "Setting queue size to " + invalidSize + " should throw IllegalArgumentException");
    }

    @Test
    void queueSizeSetBeforeStart_RemainsAfterStart() {
        // Given: queue size set before start()
        int expected = 128;
        asyncAppenderBase.setQueueSize(expected);
        // When: the appender is started
        asyncAppenderBase.start();
        // Then: the stored queue size must stay unchanged
        assertEquals(expected, asyncAppenderBase.getQueueSize(), "Queue size set before start() must be retained after start()");
    }

    @Test
    void queueSizeSetAfterStart_ShouldBeReflected() {
        // Given: the appender is already started
        asyncAppenderBase.start();
        // When: we change the queue size after start()
        int newSize = 256;
        asyncAppenderBase.setQueueSize(newSize);
        // Then: getQueueSize should return the new value
        assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size changed after start() should be reflected by getQueueSize()");
    }

    @Test
    void multipleSetQueueSizeCalls_LastValueWins() {
        // Given: two successive calls to setQueueSize
        asyncAppenderBase.setQueueSize(64);
        asyncAppenderBase.setQueueSize(128);
        // When: we query the queue size
        int actual = asyncAppenderBase.getQueueSize();
        // Then: the last call determines the stored value
        assertEquals(128, actual, "The last setQueueSize call should determine the value returned by getQueueSize()");
    }
}
