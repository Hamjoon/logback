package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.ContextBase;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setQueueSize_Test {

    private static ContextBase context;

//     private static StatusChecker statusChecker;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    private OnConsoleStatusListener consoleListener;

    @BeforeAll
    static void setupBeforeAll() {
        // shared context for all tests
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh appender for each test
        // concrete instance
        asyncAppender = new AsyncAppenderBase<>();
        // a simple appender that stores events in a list
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        // status listener to capture any errors emitted by the async appender
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
        // associate the context with the async appender
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the async appender is stopped after each test to avoid thread leakage
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // clear status manager for a clean slate
        context.getStatusManager().clear();
    }

    /**
     * Supplies the test data for {@link #setQueueSize_variousInputs_reflectedInGetter}.
     *
     * <p>Each {@link Arguments} row contains:
     * <ul>
     *   <li>the value to pass to {@code setQueueSize} (or {@code null} when we want the default)</li>
     *   <li>the expected value returned by {@code getQueueSize}</li>
     *   <li>a flag indicating whether {@code setQueueSize} should actually be invoked</li>
     * </ul>
     */
    private static Stream<Arguments> queueSizeProvider() {
        return Stream.of(// default – no explicit call to setQueueSize
        Arguments.of(null, AsyncAppenderBase.DEFAULT_QUEUE_SIZE, false), // typical positive value
        Arguments.of(512, 512, true), // zero – allowed by the setter (no validation)
        Arguments.of(0, 0, true), // negative value – also allowed (setter does not guard)
        Arguments.of(-1, -1, true), // extreme positive value (Integer.MAX_VALUE)
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, true));
    }

    /**
     * Verify that a custom queue size set before {@code start()} is reflected
     * in the internal queue and in the public accessor methods.
     */
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void setQueueSize_beforeStart_isHonoured() {
        // GIVEN
        int customSize = 10;
        asyncAppender.setQueueSize(customSize);
        asyncAppender.addAppender(listAppender);
        // WHEN
        asyncAppender.start();
        // THEN
        assertTrue(asyncAppender.isStarted(), "AsyncAppender should be started");
        assertEquals(customSize, asyncAppender.getQueueSize(), "getQueueSize() must return the value supplied via setQueueSize()");
        assertEquals(customSize, asyncAppender.getRemainingCapacity(), "Remaining capacity should equal the configured queue size immediately after start");
        // append a single event and verify that the list appender receives it
        asyncAppender.doAppend(42);
        asyncAppender.stop();
        assertEquals(1, listAppender.list.size(), "ListAppender should contain exactly one event");
        statusChecker.assertIsErrorFree();
    }

    /**
     * Ensure that changing the queue size after the appender has been started
     * does not affect the already created queue.
     */
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void setQueueSize_afterStart_hasNoEffectOnExistingQueue() {
        // GIVEN
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        int originalSize = asyncAppender.getQueueSize();
        int newSize = originalSize + 5;
        // WHEN
        // should only change the field, not the live queue
        asyncAppender.setQueueSize(newSize);
        // THEN
        // The accessor still returns the new value because the field is updated,
        // but the remaining capacity stays based on the original queue.
        assertEquals(newSize, asyncAppender.getQueueSize(), "Field value should be updated even after start");
        assertEquals(originalSize, asyncAppender.getRemainingCapacity(), "Remaining capacity must reflect the size of the queue created at start time");
        asyncAppender.stop();
        statusChecker.assertIsErrorFree();
    }

    /**
     * Parameterised test covering the default value and a range of edge‑case
     * inputs for {@code setQueueSize}. The test only checks the getter – it does
     * not start the appender for values that would make queue construction fail
     * (e.g., zero or negative sizes). The purpose is to confirm that the method
     * simply assigns the supplied value.
     */
    @ParameterizedTest(name = "{index}: queueSize={0} → expected getQueueSize={1}")
    @MethodSource("queueSizeProvider")
    void setQueueSize_variousInputs_reflectedInGetter(Integer inputSize, int expectedSize, boolean callSet) {
        // GIVEN
        if (callSet) {
            asyncAppender.setQueueSize(inputSize);
        }
        // WHEN
        int actual = asyncAppender.getQueueSize();
        // THEN
        assertEquals(expectedSize, actual, () -> "After" + (callSet ? "" : " NOT") + " calling setQueueSize(" + inputSize + "), getQueueSize() should return " + expectedSize);
    }
}