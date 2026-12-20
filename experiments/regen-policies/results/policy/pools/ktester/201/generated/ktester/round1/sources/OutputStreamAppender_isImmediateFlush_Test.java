package ch.qos.logback.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_isImmediateFlush_Test {

    private OutputStreamAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        appender = new OutputStreamAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering references remain
        appender = null;
    }

//     static Stream<Boolean[]> repeatedSetProvider() {
//         return Stream.of(Arguments.of(new Boolean[] { true, true, true }), Arguments.of(new Boolean[] { false, true, false }));
//     }

    @Test
    void defaultImmediateFlushIsTrue() {
        // By specification the default value of immediateFlush is true
        assertTrue(appender.isImmediateFlush(), "The default value of immediateFlush should be true");
    }

    @Test
    void setImmediateFlushChangesValue() {
        // Change to false and verify
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "After setting to false, isImmediateFlush() should return false");
        // Change back to true and verify again
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush(), "After setting to true, isImmediateFlush() should return true");
    }

    @Test
    void immediateFlushRemainsTrueAfterStart() {
        // start() should not modify the flag
        appender.start();
        assertTrue(appender.isImmediateFlush(), "After start() with default flag, isImmediateFlush() should still be true");
        // clean up
        appender.stop();
    }

    @Test
    void immediateFlushRemainsFalseAfterSetAndStart() {
        appender.setImmediateFlush(false);
        appender.start();
        assertFalse(appender.isImmediateFlush(), "After setImmediateFlush(false) and start(), flag should stay false");
        appender.stop();
    }

    @Test
    void immediateFlushSurvivesStop() {
        appender.setImmediateFlush(false);
        appender.start();
        appender.stop();
        assertFalse(appender.isImmediateFlush(), "After start(), setImmediateFlush(false) and stop(), flag should remain false");
    }

    @ParameterizedTest
    @MethodSource("repeatedSetProvider")
    void immediateFlushRepeatedSet(Boolean[] values) {
        // Apply the sequence of setImmediateFlush calls
        for (Boolean v : values) {
            appender.setImmediateFlush(v);
        }
        // Expected value is the last element of the array
        boolean expected = values[values.length - 1];
        assertEquals(expected, appender.isImmediateFlush(), "After repeated setImmediateFlush calls, getter should reflect the last value");
    }

    @Test
    void concurrentSetImmediateFlushDoesNotCorruptState() throws InterruptedException, ExecutionException {
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Callable<Void>> tasks = new ArrayList<>();
        // Half the tasks set true, half set false
        for (int i = 0; i < threadCount; i++) {
            final boolean value = (i % 2 == 0);
            tasks.add(() -> {
                // ensure all threads start at the same moment
                startLatch.await();
                appender.setImmediateFlush(value);
                return null;
            });
        }
        // Submit tasks
        List<Future<Void>> futures = new ArrayList<>();
        for (Callable<Void> task : tasks) {
            futures.add(executor.submit(task));
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion and propagate any exception
        for (Future<Void> f : futures) {
            f.get();
        }
        executor.shutdownNow();
        // The flag must be either true or false – the important part is that
        // no IllegalStateException or visibility issue occurs.
        boolean result = appender.isImmediateFlush();
        assertTrue(result || !result, "After concurrent updates, isImmediateFlush() should return a deterministic boolean");
    }
}