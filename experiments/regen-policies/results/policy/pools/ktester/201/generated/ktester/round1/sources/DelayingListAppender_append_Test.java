package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DelayingListAppender_append_Test {

    private DelayingListAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        appender = new DelayingListAppender<>();
        // Ensure the internal list is empty.
        // ListAppender provides a clear() method, but DelayingListAppender does not expose it directly.
        // Use the protected list field to clear it.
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
        return Stream.of(// default delay (1 ms)
        Arguments.of("firstElement", 1, false, 5L), // explicit zero delay
        Arguments.of("zeroDelay", 0, false, 1L));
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
        assertTrue(elapsed.toMillis() >= delayMs, "Method should have slept at least the configured delay");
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
        // long enough to allow us to interrupt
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
    void shouldAppendElementUnderNormalConditions(String element, int delayMs, boolean expectInterrupted, long maxAllowedMs) {
        // GIVEN
        // use the public setter
        appender.setDelay(delayMs);
        // WHEN
        Instant start = Instant.now();
        appender.append(element);
        Instant finish = Instant.now();
        // THEN
        Duration elapsed = Duration.between(start, finish);
        assertTrue(elapsed.toMillis() >= delayMs, "Elapsed time should be at least the configured delay");
        assertTrue(elapsed.toMillis() <= maxAllowedMs, "Elapsed time should not exceed the generous upper bound");
        List<String> events = appender.list;
        assertNotNull(events, "Internal list must not be null");
        assertEquals(1, events.size(), "Exactly one element should have been appended");
        assertEquals(element, events.get(0), "Appended element must match the supplied one");
        assertEquals(expectInterrupted, appender.interrupted, "Interrupted flag should reflect expectation");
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
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> appender.append("anyElement"), "Negative delay should cause IllegalArgumentException");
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
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> appender.append(null), "Appending null should propagate NullPointerException");
        assertFalse(appender.interrupted, "Interrupted flag must remain false");
        assertTrue(appender.list.isEmpty(), "Internal list must stay empty after NPE");
    }
}
