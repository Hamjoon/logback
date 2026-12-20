package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setNeverBlock_Test {

    /**
     * Shared test context
     */
    static Context context;

    /**
     * The async appender under test
     */
    AsyncAppenderBase<Integer> asyncAppender;

    /**
     * A simple appender that introduces a delay in its {@code append} method
     */
    static class DelayedAppender extends AppenderBase<Integer> {

        private final long delayMillis;

        DelayedAppender(long delayMillis) {
            this.delayMillis = delayMillis;
        }

        @Override
        protected void append(Integer eventObject) {
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                // Restore interrupt status – the test does not depend on it
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Simple holder for a single boolean argument and the expected getter result.
     */
    private static class ArgumentsHolder {

        final boolean input;

        final boolean expected;

        final String description;

        ArgumentsHolder(boolean input, boolean expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Holder for a sequence of boolean inputs and the expected final flag value.
     */
    private static class ConsecutiveArgs {

        final boolean[] inputs;

        final boolean expected;

        final String description;

        ConsecutiveArgs(boolean[] inputs, boolean expected, String description) {
            this.inputs = inputs;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        // Attach a console status listener so that any internal errors are visible
        OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped after each test to avoid thread leaks
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /**
     * Arguments for the “setNeverBlock” group – each entry contains the
     *  value to set and the expected result of {@link #isNeverBlock()}.
     */
    private static Stream<ArgumentsHolder> setNeverBlockProvider() {
        return Stream.of(new ArgumentsHolder(true, true, "setNeverBlock(true) → true"), new ArgumentsHolder(false, false, "setNeverBlock(false) → false"));
    }

    /**
     * Arguments for the “setNeverBlock_consecutiveCalls” group.
     */
    private static Stream<ConsecutiveArgs> consecutiveCallsProvider() {
        return Stream.of(new ConsecutiveArgs(new boolean[] { true, true }, true, "two consecutive true settings → true"), new ConsecutiveArgs(new boolean[] { false, false }, false, "two consecutive false settings → false"), new ConsecutiveArgs(new boolean[] { true, false, true }, true, "true → false → true sequence → true"));
    }

    /**
     * Retrieves a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void defaultNeverBlockIsFalse() {
        assertFalse(asyncAppender.isNeverBlock(), "The default value of neverBlock should be false");
    }

    @Test
    void setNeverBlockTrueIsReflectedByGetter() {
        asyncAppender.setNeverBlock(true);
        assertTrue(asyncAppender.isNeverBlock(), "After calling setNeverBlock(true) the getter should return true");
    }

    @Test
    void setNeverBlockFalseIsReflectedByGetter() {
        asyncAppender.setNeverBlock(false);
        assertFalse(asyncAppender.isNeverBlock(), "After calling setNeverBlock(false) the getter should return false");
    }

    /**
     * Verifies that when {@code neverBlock} is {@code true} the appender does not
     * block even if the internal queue is full.
     *
     * The test configures the queue size to {@code 1} and attaches a
     * {@link DelayedAppender} that sleeps for 500 ms on each event. The first
     * {@code append} call fills the queue; the second call would block if
     * {@code neverBlock} were {@code false}. We measure the elapsed time and
     * assert that it is well below the delay introduced by the slow appender.
     */
    @Test
    @Timeout(value = 2, unit = java.util.concurrent.TimeUnit.SECONDS)
    void neverBlockPreventsBlockingWhenQueueIsFull() {
        // Arrange
        // tiny queue to trigger fullness quickly
        asyncAppender.setQueueSize(1);
        // the flag we are testing
        asyncAppender.setNeverBlock(true);
        // slow consumer
        asyncAppender.addAppender(new DelayedAppender(500));
        asyncAppender.start();
        // Act – first event fills the queue
        asyncAppender.append(1);
        // Act – second event would block if neverBlock were false
        long startNanos = System.nanoTime();
        asyncAppender.append(2);
        long durationMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        // Assert – the call should return quickly (well under the 500 ms delay)
        assertTrue(durationMillis < 100, "append() should not block when neverBlock is true; took " + durationMillis + " ms");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("setNeverBlockProvider")
    void setNeverBlock_basicScenarios(ArgumentsHolder args) {
        asyncAppender.setNeverBlock(args.input);
        assertEquals(args.expected, asyncAppender.isNeverBlock(), "isNeverBlock() should reflect the value passed to setNeverBlock");
    }

    /**
     * Verifies that setting the flag does **not** modify unrelated fields.
     *  We capture the values of {@code queueSize} and {@code discardingThreshold}
     *  before and after the call.
     */
    @Test
    void setNeverBlockDoesNotAlterOtherState() throws Exception {
        // Capture initial state via reflection
        int initialQueueSize = (int) getPrivateField(asyncAppender, "queueSize");
        int initialDiscardingThreshold = (int) getPrivateField(asyncAppender, "discardingThreshold");
        // the operation under test
        asyncAppender.setNeverBlock(true);
        int afterQueueSize = (int) getPrivateField(asyncAppender, "queueSize");
        int afterDiscardingThreshold = (int) getPrivateField(asyncAppender, "discardingThreshold");
        assertEquals(initialQueueSize, afterQueueSize, "queueSize must remain unchanged after setNeverBlock");
        assertEquals(initialDiscardingThreshold, afterDiscardingThreshold, "discardingThreshold must remain unchanged after setNeverBlock");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("consecutiveCallsProvider")
    void setNeverBlock_consecutiveCalls(ConsecutiveArgs args) {
        for (boolean val : args.inputs) {
            asyncAppender.setNeverBlock(val);
        }
        assertEquals(args.expected, asyncAppender.isNeverBlock(), "Final flag state after consecutive calls does not match expectation");
    }
}
