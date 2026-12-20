package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ContextBase_getCopyOfScheduledFutures_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes internal structures.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure each test gets a fresh instance.
        context = null;
    }

    @Test
    void getCopyOfScheduledFutures_returnsEmptyListWhenNoFuturesAdded() {
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertNotNull(copy, "The returned list should never be null");
        assertTrue(copy.isEmpty(), "The list should be empty when no futures have been added");
    }

    @Test
    void getCopyOfScheduledFutures_returnsDefensiveCopy(@Mock ScheduledFuture<?> future1, @Mock ScheduledFuture<?> future2) {
        // Arrange – add two mock futures to the context
        context.addScheduledFuture(future1);
        context.addScheduledFuture(future2);
        // Act – obtain a copy
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // Assert – the copy reflects the internal state
        assertEquals(2, copy.size(), "Copy should contain exactly two futures");
        assertTrue(copy.contains(future1), "Copy should contain the first added future");
        assertTrue(copy.contains(future2), "Copy should contain the second added future");
        // The returned list must be a new instance (defensive copy)
        assertNotSame(copy, context.getCopyOfScheduledFutures(), "Each call should return a new list instance");
        // Modifying the returned list must not affect the internal list
        copy.remove(future1);
        List<ScheduledFuture<?>> copyAfterModification = context.getCopyOfScheduledFutures();
        assertEquals(2, copyAfterModification.size(), "Internal list must remain unchanged after external modification of the copy");
        assertTrue(copyAfterModification.contains(future1), "Internal list must still contain the first future after external removal");
    }

    /* --------------------------------------------------------------
     *  Basic behaviour – three futures, order preservation
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_returnsAllAddedFuturesInInsertionOrder(@Mock ScheduledFuture<?> f1, @Mock ScheduledFuture<?> f2, @Mock ScheduledFuture<?> f3) {
        // Arrange
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        context.addScheduledFuture(f3);
        // Act
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // Assert
        assertEquals(3, copy.size(), "Copy should contain exactly three futures");
        assertEquals(f1, copy.get(0), "First element should be the first added future");
        assertEquals(f2, copy.get(1), "Second element should be the second added future");
        assertEquals(f3, copy.get(2), "Third element should be the third added future");
    }

    /* --------------------------------------------------------------
     *  Defensive copy – modifications of the returned list do not affect internal state
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_isDefensiveCopy(@Mock ScheduledFuture<?> f1, @Mock ScheduledFuture<?> f2) {
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // Verify that the copy is a different instance
        assertNotSame(copy, context.getCopyOfScheduledFutures(), "Each call should return a new list instance");
        // Modify the copy and ensure the internal list stays unchanged
        copy.remove(f1);
        List<ScheduledFuture<?>> afterModification = context.getCopyOfScheduledFutures();
        assertEquals(2, afterModification.size(), "Internal list must remain unchanged after external modification of the copy");
        assertTrue(afterModification.contains(f1), "Internal list must still contain the first future");
    }

    /* --------------------------------------------------------------
     *  Null handling – internal list may contain null, copy must preserve it
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_copiesNullEntry() throws Exception {
        // Use reflection to inject a null entry (addScheduledFuture may reject null)
        Field f = ContextBase.class.getDeclaredField("scheduledFutures");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ScheduledFuture<?>> internal = (List<ScheduledFuture<?>>) f.get(context);
        // directly add null
        internal.add(null);
        // Also add a non‑null mock for completeness
        ScheduledFuture<?> mock = mock(ScheduledFuture.class);
        context.addScheduledFuture(mock);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(2, copy.size(), "Copy should contain both the null and the mock entry");
        assertNull(copy.get(0), "First element should be null");
        assertEquals(mock, copy.get(1), "Second element should be the mock future");
    }

    /* --------------------------------------------------------------
     *  Snapshot semantics – later additions are not reflected in earlier copies
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_snapshotIsImmutableAfterCreation(@Mock ScheduledFuture<?> f1, @Mock ScheduledFuture<?> f2, @Mock ScheduledFuture<?> f3) {
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        List<ScheduledFuture<?>> snapshot = context.getCopyOfScheduledFutures();
        // Add a third future after the snapshot was taken
        context.addScheduledFuture(f3);
        // Snapshot must still contain only the first two futures
        assertEquals(2, snapshot.size(), "Snapshot should not see futures added later");
        assertTrue(snapshot.contains(f1) && snapshot.contains(f2), "Snapshot must contain the original futures");
        assertFalse(snapshot.contains(f3), "Snapshot must not contain the later added future");
    }

    /* --------------------------------------------------------------
     *  Duplicate entries – same instance added multiple times
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_preservesDuplicateEntries(@Mock ScheduledFuture<?> dup) {
        // Add the same mock four times
        for (int i = 0; i < 4; i++) {
            context.addScheduledFuture(dup);
        }
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(4, copy.size(), "Copy should contain four entries");
        for (int i = 0; i < 4; i++) {
            assertEquals(dup, copy.get(i), "All positions should reference the same mock instance");
        }
    }

    /* --------------------------------------------------------------
     *  Large collection – 100 distinct futures
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_handlesLargeNumberOfFutures() {
        List<ScheduledFuture<?>> mocks = new ArrayList<>(100);
        for (int i = 0; i < 100; i++) {
            @SuppressWarnings("unchecked")
            ScheduledFuture<Object> mock = mock(ScheduledFuture.class);
            mocks.add(mock);
            context.addScheduledFuture(mock);
        }
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(100, copy.size(), "Copy should contain exactly 100 futures");
        assertEquals(mocks, copy, "Order of futures in the copy must match insertion order");
    }

    /* --------------------------------------------------------------
     *  Concurrent modifications – no CME, snapshot size bounded
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_isThreadSafeUnderConcurrentAdds() throws Exception {
        final int threadCount = 5;
        final int futuresPerThread = 20;
        ExecutorService addExecutor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger totalAdded = new AtomicInteger(0);
        // Worker that adds futures
        Runnable adder = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < futuresPerThread; i++) {
                    @SuppressWarnings("unchecked")
                    ScheduledFuture<Object> mock = mock(ScheduledFuture.class);
                    context.addScheduledFuture(mock);
                    totalAdded.incrementAndGet();
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        // Start adders
        for (int i = 0; i < threadCount; i++) {
            addExecutor.submit(adder);
        }
        // Thread that repeatedly snapshots the list
        Callable<List<Integer>> snapshotter = () -> {
            List<Integer> observedSizes = new ArrayList<>();
            // ensure we start at the same time as adders
            startLatch.await();
            while (doneLatch.getCount() > 0) {
                List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
                observedSizes.add(copy.size());
                // Small pause to avoid a tight loop that starves other threads
                Thread.sleep(5);
            }
            // One final snapshot after all adders are done
            observedSizes.add(context.getCopyOfScheduledFutures().size());
            return observedSizes;
        };
        Future<List<Integer>> snapshotFuture = addExecutor.submit(snapshotter);
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for workers to finish
        doneLatch.await();
        addExecutor.shutdown();
        addExecutor.awaitTermination(5, TimeUnit.SECONDS);
        List<Integer> observed = snapshotFuture.get();
        // No ConcurrentModificationException means the method is thread‑safe.
        // Verify that every observed size is within the expected bounds.
        int maxPossible = threadCount * futuresPerThread;
        for (int size : observed) {
            assertTrue(size >= 0 && size <= maxPossible, "Observed snapshot size must be between 0 and total added futures");
        }
        // Finally, ensure the internal list contains all futures that were added.
        assertEquals(maxPossible, context.getCopyOfScheduledFutures().size(), "After all threads complete, internal list must contain all added futures");
    }

    /* --------------------------------------------------------------
     *  Modifying the returned copy does not affect the internal list
     * -------------------------------------------------------------- */
    @Test
    void getCopyOfScheduledFutures_modifyingCopyDoesNotAffectInternal(@Mock ScheduledFuture<?> original, @Mock ScheduledFuture<?> replacement) {
        context.addScheduledFuture(original);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // Replace the first element in the copy
        copy.set(0, replacement);
        // Internal list must still hold the original instance
        List<ScheduledFuture<?>> after = context.getCopyOfScheduledFutures();
        assertEquals(1, after.size(), "Internal list size must remain unchanged");
        assertEquals(original, after.get(0), "Internal list must still contain the original future");
    }
}
