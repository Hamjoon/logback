package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.concurrent.CountDownLatch;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DelayingListAppender_append_Test {

    private DelayingListAppender<String> appender;

    /**
     * Flag that is set to {@code true} when the thread is interrupted while sleeping.
     */
    volatile boolean interrupted = false;

    /**
     * Desired delay in milliseconds before each {@link #append(Object)} call.
     */
    private int delay = 0;

    @BeforeEach
    void setupBeforeEach() {
        appender = new DelayingListAppender<>();
        // ListAppender (the superclass) must be started before it can accept events.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender and release any internal resources.
        appender.stop();
        // Clear the internal list to avoid cross‑test contamination.
//         List<String> list = appender.getList();
        if (list != null) {
            list.clear();
        }
        // Ensure the thread interrupt flag does not leak to other tests.
        Thread.interrupted();
    }

    /**
     * Sets the delay (in milliseconds) that the appender will sleep before
     * appending an event.
     *
     * @param delay the delay in ms; may be zero.  A negative value will cause
     *              {@link Thread#sleep(long)} to throw {@link IllegalArgumentException}
     *              when {@link #append(Object)} is invoked.
     */
    public void setDelay(int delay) {
        this.delay = delay;
        appender.setDelay(delay);
    }

    /**
     * Exposes the internal list maintained by {@link ListAppender}.  The method
     * is {@code public} so that test code can inspect the contents.
     *
     * @return the mutable list of appended events
     */
//     public List<E> getList() {
//         return super.getList();
//     }

//     @Test
//     void append_ShouldAddElementToList_WithZeroDelay() {
//         // given
//         // eliminate waiting time for the test
//         setDelay(0);
//         String message = "test-event";
//         // when
//         appender.append(message);
//         // then
//         List<String> list = appender.getList();
//         assertNotNull(list, "Internal list should not be null");
//         assertEquals(1, list.size(), "Exactly one element should have been appended");
//         assertEquals(message, list.get(0), "Appended element should match the input");
//         assertFalse(appender.interrupted, "Interrupted flag should remain false when no interruption occurs");
//     }

//     @Test
//     void append_ShouldSleepForConfiguredDelay() throws InterruptedException {
//         // given
//         int delayMs = 50;
//         setDelay(delayMs);
//         String message = "delayed-event";
//         long start = System.currentTimeMillis();
//         // when
//         appender.append(message);
//         long elapsed = System.currentTimeMillis() - start;
//         // then
//         assertTrue(elapsed >= delayMs, "Method should have slept for at least the configured delay (expected >= " + delayMs + " ms, actual " + elapsed + " ms)");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size());
//         assertEquals(message, list.get(0));
//         assertFalse(appender.interrupted, "Interrupted flag should be false when sleep completes normally");
//     }

//     @Test
//     void append_ShouldHandleInterruptedExceptionAndSetFlag() {
//         // given
//         int delayMs = 100;
//         setDelay(delayMs);
//         String message = "interrupted-event";
//         // Interrupt the current thread before calling append.
//         Thread.currentThread().interrupt();
//         // when
//         appender.append(message);
//         // then
//         List<String> list = appender.getList();
//         assertEquals(1, list.size(), "Element should still be appended even after interruption");
//         assertEquals(message, list.get(0));
//         assertTrue(appender.interrupted, "Interrupted flag must be set when sleep is interrupted");
//         // Clear the interrupt status so it does not affect other tests.
//         Thread.interrupted();
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void appendAddsElement_ShouldAppendAndNotSetInterruptedFlag() {
//         // given
//         setDelay(0);
//         String message = "first";
//         // when
//         appender.append(message);
//         // then
//         List<String> list = appender.getList();
//         assertNotNull(list, "Internal list should not be null");
//         assertEquals(1, list.size(), "Exactly one element should have been appended");
//         assertEquals(message, list.get(0), "Appended element should match the input");
//         assertFalse(appender.interrupted, "Interrupted flag should remain false when no interruption occurs");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void appendRespectsDelay_ShouldSleepApproximatelyConfiguredTime() {
//         // given
//         int delayMs = 150;
//         setDelay(delayMs);
//         String message = "delayed";
//         long start = System.nanoTime();
//         // when
//         appender.append(message);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         // then
//         assertTrue(elapsedMs >= delayMs, "Method should have slept for at least the configured delay (expected >= " + delayMs + " ms, actual " + elapsedMs + " ms)");
//         // Allow a small tolerance (±30 ms) for scheduling jitter.
//         assertTrue(elapsedMs <= delayMs + 30, "Method should not significantly exceed the configured delay (expected <= " + (delayMs + 30) + " ms, actual " + elapsedMs + " ms)");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size(), "One element should have been appended");
//         assertEquals(message, list.get(0), "Appended element should match the input");
//         assertFalse(appender.interrupted, "Interrupted flag should be false when sleep completes normally");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void appendZeroDelay_ShouldReturnImmediately() {
//         // given
//         setDelay(0);
//         String message = "zero";
//         long start = System.nanoTime();
//         // when
//         appender.append(message);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         // then
//         assertTrue(elapsedMs < 5, "Method should return almost immediately (<5 ms), but took " + elapsedMs + " ms");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size());
//         assertEquals(message, list.get(0));
//         assertFalse(appender.interrupted, "Interrupted flag should remain false");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void appendNegativeDelayThrows_ShouldPropagateIllegalArgumentException() {
//         // given
//         setDelay(-10);
//         String message = "any";
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> appender.append(message), "Thread.sleep with a negative argument should throw IllegalArgumentException");
//         // Even though the exception is thrown, the internal list must stay untouched.
//         List<String> list = appender.getList();
//         assertTrue(list.isEmpty(), "No element should be appended when an exception occurs");
//         assertFalse(appender.interrupted, "Interrupted flag should remain false when exception occurs before sleep");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void appendInterruptedFlag_ShouldSetFlagWhenSleepInterrupted() throws Exception {
//         // given
//         int delayMs = 200;
//         setDelay(delayMs);
//         String message = "interrupted";
//         CountDownLatch sleepingLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(1);
//         Thread worker = new Thread(() -> {
//             try {
//                 // Signal that we are about to call append (and thus sleep)
//                 sleepingLatch.countDown();
//                 appender.append(message);
//             } finally {
//                 doneLatch.countDown();
//             }
//         }, "DelayingAppender-Worker");
//         worker.start();
//         // Wait until the worker thread has entered append (and is sleeping)
//         assertTrue(sleepingLatch.await(100, TimeUnit.MILLISECONDS), "Worker thread did not start in time");
//         // Interrupt the worker while it is sleeping
//         worker.interrupt();
//         // Wait for the worker to finish
//         assertTrue(doneLatch.await(500, TimeUnit.MILLISECONDS), "Worker thread did not finish after interruption");
//         // then
//         List<String> list = appender.getList();
//         assertEquals(1, list.size(), "Element should still be appended even after interruption");
//         assertEquals(message, list.get(0), "Appended element should match the input");
//         assertTrue(appender.interrupted, "Interrupted flag must be set when sleep is interrupted");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void multipleAppendsPreserveOrder_ShouldMaintainInsertionOrder() {
//         // given
//         setDelay(0);
//         String[] messages = { "first", "second", "third" };
//         // when
//         for (String msg : messages) {
//             appender.append(msg);
//         }
//         // then
//         List<String> list = appender.getList();
//         assertEquals(messages.length, list.size(), "All elements should be present");
//         assertIterableEquals(List.of(messages), list, "Elements must appear in the order they were appended");
//         assertFalse(appender.interrupted, "Interrupted flag should remain false for normal appends");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] delay={0}ms, value={1}")
//     @CsvSource({ "0, zeroDelay", "1, minimalDelay" })
//     void append_WithVariousSmallDelays_ShouldAppendQuickly(int delayMs, String value) {
//         // given
//         setDelay(delayMs);
//         long start = System.nanoTime();
//         // when
//         appender.append(value);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         // then
//         assertTrue(elapsedMs < 10, "Append with delay " + delayMs + " ms should complete quickly (<10 ms), but took " + elapsedMs + " ms");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size());
//         assertEquals(value, list.get(0));
//         assertFalse(appender.interrupted, "Interrupted flag should stay false");
//     }

    /**
     * Appends the given event to the internal list after sleeping for the
     * configured delay.  If the sleep is interrupted, the {@code interrupted}
     * flag is set and the thread's interrupt status is restored.
     *
     * @param eventObject the event to append
     */
//     @Override
//     public void append(E eventObject) {
//         try {
//             if (delay != 0) {
//                 // Thread.sleep throws IllegalArgumentException for negative values,
//                 // which is exactly what the tests expect.
//                 Thread.sleep(delay);
//             }
//         } catch (InterruptedException e) {
//             // Record that an interruption happened and restore the interrupt flag.
//             interrupted = true;
//             Thread.currentThread().interrupt();
//         }
//         // Delegate to the superclass to actually store the event.
//         super.append(eventObject);
//     }
}