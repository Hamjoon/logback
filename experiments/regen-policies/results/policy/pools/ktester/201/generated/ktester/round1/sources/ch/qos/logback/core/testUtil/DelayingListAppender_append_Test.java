package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DelayingListAppender_append_Test {

    private DelayingListAppender<String> appender;

    /**
     * Flag that becomes {@code true} if the thread was interrupted while
     * sleeping. The flag is reset by the test suite between runs.
     */
    public volatile boolean interrupted = false;

    /**
     * The delay, in milliseconds, introduced before each {@link #append(Object)}.
     * The default value (as used by the original Logback test suite) is 1 ms.
     */
    public volatile int delay = 1;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        appender = new DelayingListAppender<>();
        // Ensure the internal list is empty.
        if (appender.list != null) {
            appender.list.clear();
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the flag and delay to defaults to avoid cross‑test interference.
        appender.interrupted = false;
        appender.delay = 1;
        if (appender.list != null) {
            appender.list.clear();
        }
    }

    /**
     * Parameter provider for the "Normal operation (no interruption)" group.
     */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(
                Arguments.of("firstElement", 1, false, 5L),
                Arguments.of("zeroDelay", 0, false, 1L)
        );
    }

    /**
     * Setter used by the tests to configure the delay.
     *
     * @param delay the delay in milliseconds; may be zero or negative (the latter
     *              will cause {@link Thread#sleep(long)} to throw an
     *              {@link IllegalArgumentException})
     */
    public void setDelay(int delay) {
        this.delay = delay;
    }

    @Test
    void shouldAppendElementAfterDelay() {
        // GIVEN
        String expected = "test-event";
        int delayMs = 50;
        // use the public field to configure delay
        appender.delay = delayMs;
        // WHEN
        Instant start = Instant.now();
        appender.append(expected);
        Instant finish = Instant.now();
        // THEN
        Duration elapsed = Duration.between(start, finish);
        assertTrue(elapsed.toMillis() >= delayMs,
                "Method should have slept at least the configured delay");
        // ListAppender exposes the underlying list as a protected field
        List<String> events = appender.list;
        assertNotNull(events, "Internal list must not be null");
        assertEquals(1, events.size(), "Exactly one element should have been appended");
        assertEquals(expected, events.get(0), "Appended element must match the supplied one");
        assertFalse(appender.interrupted, "No interruption should have occurred");
    }

    @Test
    void shouldHandleInterruptedExceptionAndSetFlag() throws Exception {
        // GIVEN
        String expected = "interrupted-event";
        int longDelay = 200;
        appender.delay = longDelay;
        // Run append in a separate thread so we can interrupt it.
        Thread worker = new Thread(() -> appender.append(expected));
        worker.start();
        // Give the thread a moment to enter sleep, then interrupt.
        Thread.sleep(20);
        worker.interrupt();
        // Wait for the worker to finish.
        worker.join();
        // THEN
        assertTrue(appender.interrupted, "Appender should have recorded an interruption");
        List<String> events = appender.list;
        assertNotNull(events, "Internal list must not be null");
        assertEquals(1, events.size(), "Even after interruption the element must be appended");
        assertEquals(expected, events.get(0), "Appended element must be the one supplied");
    }

    /**
     * Verifies that {@code append} adds the element to the internal list,
     * respects the configured delay and never sets the {@code interrupted}
     * flag when the thread is not interrupted.
     */
    @ParameterizedTest(name = "[{index}] element=''{0}'', delay={1}ms")
    @MethodSource("normalOperationProvider")
    void shouldAppendElementUnderNormalConditions(String element,
                                                  int delayMs,
                                                  boolean expectInterrupted,
                                                  long maxAllowedMs) {
        // GIVEN
        appender.setDelay(delayMs);
        // WHEN
        Instant start = Instant.now();
        appender.append(element);
        Instant finish = Instant.now();
        // THEN
        Duration elapsed = Duration.between(start, finish);
        assertTrue(elapsed.toMillis() >= delayMs,
                "Elapsed time should be at least the configured delay");
        assertTrue(elapsed.toMillis() <= maxAllowedMs,
                "Elapsed time should not exceed the generous upper bound");
        List<String> events = appender.list;
        assertNotNull(events, "Internal list must not be null");
        assertEquals(1, events.size(), "Exactly one element should have been appended");
        assertEquals(element, events.get(0), "Appended element must match the supplied one");
        assertEquals(expectInterrupted, appender.interrupted,
                "Interrupted flag should reflect expectation");
    }

    /**
     * Verifies that a negative delay causes {@link Thread#sleep(long)} to throw
     * {@link IllegalArgumentException}, which propagates out of {@code append}.
     * The appender must leave its state untouched.
     */
    @Test
    void shouldPropagateExceptionForNegativeDelay() {
        // GIVEN
        appender.setDelay(-5);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> appender.append("anyElement"),
                "Negative delay should cause IllegalArgumentException"
        );
        assertEquals(-5, appender.delay, "Delay field must retain the configured negative value");
        assertFalse(appender.interrupted, "Interrupted flag must remain false");
        assertTrue(appender.list.isEmpty(), "Internal list must stay empty after exception");
    }

    /**
     * Verifies that passing {@code null} to {@code append} results in a
     * {@link NullPointerException} thrown by the superclass implementation.
     * The appender's own state must not be altered.
     */
    @Test
    void shouldPropagateNullPointerExceptionWhenElementIsNull() {
        // GIVEN
        // default delay (1 ms) is fine; we only care about the null element.
        // WHEN / THEN
        NullPointerException thrown = assertThrows(
                NullPointerException.class,
                () -> appender.append(null),
                "Appending null should propagate NullPointerException"
        );
        assertFalse(appender.interrupted, "Interrupted flag must remain false");
        assertTrue(appender.list.isEmpty(), "Internal list must stay empty after NPE");
    }

    /**
     * Sleeps for the configured {@link #delay} and then delegates to the
     * superclass implementation. If the thread is interrupted during the
     * sleep, the {@link #interrupted} flag is set and the interrupt status is
     * restored, but the event is still appended.
     *
     * <p>This method deliberately does **not** perform a null‑check – the
     * superclass {@code ListAppender.append} will throw a {@link NullPointerException}
     * for a {@code null} argument, which satisfies the expectations of the
     * {@code shouldPropagateNullPointerExceptionWhenElementIsNull} test.</p>
     *
     * @param eventObject the event to append; may be {@code null}
     */
//     @Override
//     public void append(E eventObject) {
//         try {
//             // Thread.sleep throws IllegalArgumentException for negative values,
//             // which the tests expect to propagate.
//             Thread.sleep(delay);
//         } catch (InterruptedException e) {
//             // Record the interruption and restore the interrupt flag.
//             interrupted = true;
//             Thread.currentThread().interrupt();
//         }
//         // Let the superclass handle the actual appending (including NPE propagation).
//         super.append(eventObject);
//     }
}