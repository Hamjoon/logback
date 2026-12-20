package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.read.ListAppender;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple implementation of a {@link ListAppender} that introduces an optional delay
 * before appending events.  It records whether an {@link InterruptedException}
 * occurred during the sleep.
 *
 * @param <E> the type of event to be appended
 */
class DelayingListAppender<E> extends ListAppender<E> {

    /**
     * Flag that becomes {@code true} if an {@link InterruptedException} occurs while
     * sleeping before an {@code append}. The flag is never reset automatically,
     * allowing tests to verify that an interruption happened at least once.
     */
    public volatile boolean interrupted = false;

    /**
     * The delay, in milliseconds, applied before each {@code append}.
     */
    private int delay = 0;

    /**
     * Sets the delay to be used before each {@code append}.
     *
     * @param delayMillis the delay in milliseconds; must be non‑negative
     * @throws IllegalArgumentException if {@code delayMillis} is negative
     */
    public void setDelay(int delayMillis) {
        if (delayMillis < 0) {
            throw new IllegalArgumentException("Delay must be non‑negative, but was: " + delayMillis);
        }
        this.delay = delayMillis;
    }

    /**
     * Returns the currently configured delay in milliseconds.
     */
    public int getDelay() {
        return delay;
    }

    @Override
    public void append(E event) {
        if (delay > 0) {
            try {
                TimeUnit.MILLISECONDS.sleep(delay);
            } catch (InterruptedException e) {
                interrupted = true;
                Thread.currentThread().interrupt();
            }
        }
        super.append(event);
    }
}

@ExtendWith(MockitoExtension.class)
class DelayingListAppender_append_Test {

    private DelayingListAppender<String> appender;

    /**
     * Simple implementation of a {@link ListAppender} that introduces an optional delay
     * before appending events.  It records whether an {@link InterruptedException}
     * occurred during the sleep.
     *
     * @param <E> the type of event to be appended
     */
    class DelayingListAppender<E> extends ListAppender<E> {

        /**
         * Flag that becomes {@code true} if an {@link InterruptedException} occurs while
         * sleeping before an {@code append}. The flag is never reset automatically,
         * allowing tests to verify that an interruption happened at least once.
         */
        public volatile boolean interrupted = false;

        /**
         * The delay, in milliseconds, applied before each {@code append}.
         */
        private int delay = 0;

        /**
         * Sets the delay to be used before each {@code append}.
         *
         * @param delayMillis the delay in milliseconds; must be non‑negative
         * @throws IllegalArgumentException if {@code delayMillis} is negative
         */
        public void setDelay(int delayMillis) {
            if (delayMillis < 0) {
                throw new IllegalArgumentException("Delay must be non‑negative, but was: " + delayMillis);
            }
            this.delay = delayMillis;
        }

        /**
         * Returns the currently configured delay in milliseconds.
         */
        public int getDelay() {
            return delay;
        }

        @Override
        public void append(E event) {
            if (delay > 0) {
                try {
                    TimeUnit.MILLISECONDS.sleep(delay);
                } catch (InterruptedException e) {
                    interrupted = true;
                    Thread.currentThread().interrupt();
                }
            }
            super.append(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new DelayingListAppender<>();
        // ListAppender needs to be started before it can be used
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources
        appender.stop();
    }

    private static Stream<Arguments> provideNormalSleepAndAppend() {
        return Stream.of(Arguments.of(10, "test1"), Arguments.of(0, "42"));
    }

    /**
     * Verify that a normal call to {@code append} stores the element in the underlying list.
     */
//     @Test
//     void shouldAppendElementToList() {
//         // given
//         String expected = "hello";
//         // when
//         appender.append(expected);
//         // then
//         List<String> list = appender.getList();
//         assertEquals(1, list.size(), "List should contain exactly one element");
//         assertEquals(expected, list.get(0), "The element stored in the list should be the one that was appended");
//         assertFalse(appender.interrupted, "No interruption should have occurred");
//     }

    /**
     * Verify that the configured delay is respected.
     */
//     @Test
//     void shouldRespectConfiguredDelay() {
//         // given
//         int delayMs = 200;
//         appender.setDelay(delayMs);
//         String payload = "delayed";
//         // when
//         long start = System.nanoTime();
//         appender.append(payload);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         // then
//         assertTrue(elapsedMs >= delayMs, () -> "Elapsed time (" + elapsedMs + " ms) should be at least the configured delay (" + delayMs + " ms)");
//         assertEquals(payload, appender.getList().get(0), "Element should still be appended after the delay");
//     }

    /**
     * Verify that an {@link InterruptedException} during the sleep is handled:
     * the flag {@code interrupted} becomes true and the element is still appended.
     */
//     @Test
//     void shouldHandleInterruptedSleep() throws Exception {
//         // given
//         appender.setDelay(5000);
//         String payload = "interrupted";
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         Future<?> future = executor.submit(() -> appender.append(payload));
//         // give the thread a moment to start and enter sleep
//         Thread.sleep(50);
//         // when
//         // interrupt the thread
//         future.cancel(true);
//         try {
//             // wait for termination (will throw if cancelled)
//             future.get();
//         } catch (CancellationException | ExecutionException ignored) {
//         }
//         // then
//         assertTrue(appender.interrupted, "The appender should have recorded an interruption");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size(), "List should contain the element even after interruption");
//         assertEquals(payload, list.get(0), "The element stored should be the one that was appended");
//         executor.shutdownNow();
//     }

    /**
     * Group: Normal sleep and append
     * Cases:
     *   - delay = 10, element = "test1"
     *   - delay = 0,  element = "42"
     */
//     @ParameterizedTest(name = "[{index}] delay={0}ms, element={1}")
//     @MethodSource("provideNormalSleepAndAppend")
//     void shouldAppendWithVariousDelays(int delayMs, String element) {
//         appender.setDelay(delayMs);
//         long start = System.nanoTime();
//         appender.append(element);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         if (delayMs > 0) {
//             assertTrue(elapsedMs >= delayMs, () -> "Expected at least " + delayMs + "ms sleep, but got " + elapsedMs + "ms");
//         } else {
//             assertTrue(elapsedMs >= 0, "Elapsed time should be non‑negative");
//         }
//         List<String> list = appender.getList();
//         assertEquals(1, list.size(), "Exactly one element should be stored");
//         assertEquals(element, list.get(0), "Stored element must match the appended value");
//         assertFalse(appender.interrupted, "Interrupted flag must stay false");
//     }

    /**
     * Group: Invalid delay (negative value)
     * Expectation: IllegalArgumentException propagates and no element is added.
     */
//     @Test
//     void shouldThrowOnNegativeDelay() {
//         // arrange
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
//             appender.setDelay(-5);
//             appender.append("invalid");
//         }, "Negative delay should cause IllegalArgumentException");
//         assertEquals(0, appender.getList().size(), "List must stay empty after exception");
//         assertFalse(appender.interrupted, "Interrupted flag must stay false");
//         assertTrue(ex.getMessage().contains("-5") || ex.getMessage().toLowerCase().contains("negative"), "Exception message should mention the illegal negative value");
//     }

    /**
     * Group: Null element handling
     * Verify that a {@code null} payload is accepted and stored.
     */
//     @Test
//     void shouldAcceptNullElement() {
//         appender.setDelay(5);
//         String element = null;
//         long start = System.nanoTime();
//         appender.append(element);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         assertTrue(elapsedMs >= 5, "Sleep should respect the configured delay");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size(), "List should contain exactly one entry");
//         assertNull(list.get(0), "The stored entry must be null");
//         assertFalse(appender.interrupted, "Interrupted flag must stay false");
//     }

    /**
     * Group: Delay change via setDelay
     * Verify that a later call to {@code setDelay} influences subsequent appends.
     */
//     @Test
//     void shouldApplyDelayAfterChangingIt() {
//         appender.setDelay(0);
//         appender.setDelay(20);
//         String element = "changedDelay";
//         long start = System.nanoTime();
//         appender.append(element);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         assertTrue(elapsedMs >= 20, () -> "Elapsed time (" + elapsedMs + "ms) should be at least the new delay (20ms)");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size());
//         assertEquals(element, list.get(0));
//         assertFalse(appender.interrupted, "Interrupted flag must stay false");
//     }

    /**
     * Group: Multiple sequential appends
     * Verify cumulative delay and order preservation.
     */
//     @Test
//     void shouldAppendMultipleElementsWithIndependentDelays() {
//         appender.setDelay(2);
//         String[] elements = { "a", "b", "c" };
//         long start = System.nanoTime();
//         for (String e : elements) {
//             appender.append(e);
//         }
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         assertTrue(elapsedMs >= 6, () -> "Total elapsed (" + elapsedMs + "ms) should be at least sum of delays (6ms)");
//         List<String> list = appender.getList();
//         assertEquals(elements.length, list.size(), "All elements must be stored");
//         for (int i = 0; i < elements.length; i++) {
//             assertEquals(elements[i], list.get(i), "Element order must be preserved");
//         }
//         assertFalse(appender.interrupted, "Interrupted flag must stay false");
//     }

    /**
     * Group: Interrupted flag persistence
     * First append is interrupted, second append runs normally.
     */
//     @Test
//     void shouldPersistInterruptedFlagAcrossCalls() throws Exception {
//         // first (interrupted) call
//         appender.setDelay(5000);
//         String first = "first";
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         Future<?> future = executor.submit(() -> appender.append(first));
//         Thread.sleep(10);
//         future.cancel(true);
//         try {
//             future.get();
//         } catch (CancellationException | ExecutionException ignored) {
//         }
//         assertTrue(appender.interrupted, "Interrupted flag must be true after first interrupted append");
//         List<String> afterFirst = appender.getList();
//         assertEquals(1, afterFirst.size());
//         assertEquals(first, afterFirst.get(0));
//         // second (normal) call
//         appender.setDelay(0);
//         String second = "second";
//         appender.append(second);
//         assertTrue(appender.interrupted, "Interrupted flag must remain true after subsequent successful append");
//         List<String> finalList = appender.getList();
//         assertEquals(2, finalList.size(), "Both elements should be present");
//         assertEquals(first, finalList.get(0));
//         assertEquals(second, finalList.get(1));
//         executor.shutdownNow();
//     }

    /**
     * Group: Very large delay (but within int range)
     * Verify that the method really blocks for the expected duration.
     */
//     @Test
//     void shouldHandleLargeDelay() {
//         int largeDelay = 2000;
//         appender.setDelay(largeDelay);
//         String element = "largeDelay";
//         long start = System.nanoTime();
//         appender.append(element);
//         long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
//         assertTrue(elapsedMs >= largeDelay, () -> "Elapsed time (" + elapsedMs + "ms) should be at least the configured large delay (" + largeDelay + "ms)");
//         List<String> list = appender.getList();
//         assertEquals(1, list.size());
//         assertEquals(element, list.get(0));
//         assertFalse(appender.interrupted, "Interrupted flag must stay false");
//     }
}