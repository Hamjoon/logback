package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_addScheduledFuture_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initializes internal structures.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; ContextBase does not hold external resources that need explicit shutdown.
        context = null;
    }

    @Test
    void addScheduledFuture_shouldStoreFutureInInternalList(@Mock ScheduledFuture<?> mockFuture) {
        // GIVEN – a fresh ContextBase (already created in @BeforeEach) and a mocked ScheduledFuture
        // WHEN
        context.addScheduledFuture(mockFuture);
        // THEN – the internal list should contain exactly the supplied future
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size(), "There should be exactly one scheduled future stored");
        assertSame(mockFuture, copy.get(0), "The stored future should be the same instance that was added");
    }

//     @Test
//     void addScheduledFuture_multipleCalls_accumulateFutures(@Mock ScheduledFuture<?> future1, @Mock ScheduledFuture<?> future2) {
//         // GIVEN – three distinct futures
//         // WHEN
//         context.addScheduledFuture(future1);
//         context.addScheduledFuture(future2);
//         context.addScheduledFuture(future3);
//         // THEN – they must appear in insertion order
//         List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
//         assertEquals(3, copy.size(), "Three futures should have been stored");
//         assertEquals(future1, copy.get(0), "First future should be at index 0");
//         assertEquals(future2, copy.get(1), "Second future should be at index 1");
//         assertEquals(future3, copy.get(2), "Third future should be at index 2");
//     }

    @Test
    void getCopyOfScheduledFutures_returnsDefensiveCopy() {
        // GIVEN
        ScheduledFuture<?> future = mock(ScheduledFuture.class);
        context.addScheduledFuture(future);
        // WHEN
        List<ScheduledFuture<?>> copy1 = context.getCopyOfScheduledFutures();
        // Attempt to modify the returned list
        copy1.clear();
        // THEN – internal list must remain unchanged
        List<ScheduledFuture<?>> copy2 = context.getCopyOfScheduledFutures();
        assertEquals(1, copy2.size(), "Internal list should not be affected by modifications to the returned copy");
        assertSame(future, copy2.get(0), "The stored future must still be present");
    }

    @Test
    void addScheduledFuture_nullFuture_isAccepted() {
        // GIVEN – a null reference
        ScheduledFuture<?> nullFuture = null;
        // WHEN
        context.addScheduledFuture(nullFuture);
        // THEN – the internal list contains exactly one null element
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size(), "List should contain a single element");
        assertNull(copy.get(0), "The stored element must be null");
    }

    @Test
    void addScheduledFuture_duplicateFuture_isStoredTwice(@Mock ScheduledFuture<?> duplicateFuture) {
        // GIVEN – the same future instance will be added twice
        // WHEN
        context.addScheduledFuture(duplicateFuture);
        context.addScheduledFuture(duplicateFuture);
        // THEN – both entries are present and refer to the same object
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(2, copy.size(), "Two entries should be stored");
        assertSame(duplicateFuture, copy.get(0), "First entry should be the duplicate future");
        assertSame(duplicateFuture, copy.get(1), "Second entry should also be the duplicate future");
    }

    @Test
    void addScheduledFuture_concurrentAdds_allFuturesPresent() throws InterruptedException {
        // GIVEN – 5 distinct futures and a thread pool
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<ScheduledFuture<?>> futures = new ArrayList<>(threadCount);
        for (int i = 0; i < threadCount; i++) {
            futures.add(mock(ScheduledFuture.class));
        }
        // WHEN – each thread waits on startLatch, then adds its future
        for (int i = 0; i < threadCount; i++) {
            final ScheduledFuture<?> f = futures.get(i);
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    context.addScheduledFuture(f);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all tasks to finish (with a generous timeout)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish within timeout");
        executor.shutdownNow();
        // THEN – the internal list must contain all 5 futures (order not guaranteed)
        List<ScheduledFuture<?>> stored = context.getCopyOfScheduledFutures();
        assertEquals(threadCount, stored.size(), "After concurrent adds the list size should equal the number of threads");
        assertTrue(stored.containsAll(futures), "All distinct futures added concurrently must be present in the internal list");
    }
}