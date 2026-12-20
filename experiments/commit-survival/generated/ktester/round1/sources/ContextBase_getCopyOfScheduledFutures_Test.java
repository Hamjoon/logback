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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ContextBase_getCopyOfScheduledFutures_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes the internal list.
        context = new ContextBase();
    }

    @Test
    void copyContainsAddedScheduledFutures() {
        // GIVEN
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future2 = mock(ScheduledFuture.class);
        // WHEN
        context.addScheduledFuture(future1);
        context.addScheduledFuture(future2);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // THEN
        assertEquals(2, copy.size(), "Copy should contain exactly the two futures that were added");
        assertTrue(copy.contains(future1), "Copy should contain the first future");
        assertTrue(copy.contains(future2), "Copy should contain the second future");
    }

    @Test
    void copyIsIndependentFromInternalList() {
        // GIVEN
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future1 = mock(ScheduledFuture.class);
        context.addScheduledFuture(future1);
        List<ScheduledFuture<?>> firstCopy = context.getCopyOfScheduledFutures();
        // WHEN – modify the copy
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future2 = mock(ScheduledFuture.class);
        // this should not affect the internal list
        firstCopy.add(future2);
        // THEN – internal list unchanged
        List<ScheduledFuture<?>> secondCopy = context.getCopyOfScheduledFutures();
        assertEquals(1, secondCopy.size(), "Modifying the returned copy must not alter the ContextBase internal list");
        assertTrue(secondCopy.contains(future1), "Internal list must still contain the originally added future");
        assertFalse(secondCopy.contains(future2), "Internal list must not contain the future added only to the copy");
        // WHEN – add another future to the context after the first copy was taken
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future3 = mock(ScheduledFuture.class);
        context.addScheduledFuture(future3);
        List<ScheduledFuture<?>> thirdCopy = context.getCopyOfScheduledFutures();
        // THEN – new copy reflects the new internal state, but the first copy remains unchanged
        assertEquals(2, thirdCopy.size(), "New copy should reflect both futures added to the context");
        assertTrue(thirdCopy.contains(future1));
        assertTrue(thirdCopy.contains(future3));
        assertEquals(2, firstCopy.size(), "The first copy should still have the size it had when it was created (2 after adding future2 to it)");
        assertTrue(firstCopy.contains(future1));
        assertTrue(firstCopy.contains(future2), "The first copy still contains the element that was added to that copy only");
    }

    /* --------------------------------------------------------------------- *
     *  1. Empty scheduled futures
     * --------------------------------------------------------------------- */
    @Test
    void emptyScheduledFutures_returnsEmptyListAndIsIndependent() {
        // GIVEN – no futures have been added
        // WHEN
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // THEN
        assertNotNull(copy, "Returned list must not be null");
        assertTrue(copy.isEmpty(), "Returned list should be empty when no futures were added");
        // The copy must be a different instance from the internal list
        assertNotSame(getInternalScheduledFutures(), copy, "Returned list must be a new instance, not the internal list");
    }

    /* --------------------------------------------------------------------- *
     *  2. Single scheduled future
     * --------------------------------------------------------------------- */
    @Test
    void singleScheduledFuture_isReturnedInCopy() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> future = mock(ScheduledFuture.class);
        context.addScheduledFuture(future);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size(), "Copy should contain exactly one future");
        assertSame(future, copy.get(0), "Copy should contain the same mock instance");
        // Verify defensive copy
        copy.clear();
        assertEquals(1, context.getCopyOfScheduledFutures().size(), "Modifying the returned list must not affect the internal list");
    }

    /* --------------------------------------------------------------------- *
     *  3. Multiple scheduled futures – order preservation
     * --------------------------------------------------------------------- */
    @Test
    void multipleScheduledFutures_preserveInsertionOrder() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f3 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        context.addScheduledFuture(f3);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(3, copy.size(), "Copy should contain three futures");
        assertEquals(List.of(f1, f2, f3), copy, "Futures must appear in the same order they were added");
    }

    /* --------------------------------------------------------------------- *
     *  4. Independence after original modification
     * --------------------------------------------------------------------- */
    @Test
    void copyRemainsUnchangedAfterAddingMoreFuturesToContext() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        List<ScheduledFuture<?>> snapshot = context.getCopyOfScheduledFutures();
        // Add a third future after snapshot
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f3 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f3);
        List<ScheduledFuture<?>> laterCopy = context.getCopyOfScheduledFutures();
        // Snapshot must stay at size 2
        assertEquals(2, snapshot.size(), "Earlier snapshot must retain original size");
        assertTrue(snapshot.containsAll(List.of(f1, f2)), "Snapshot must still contain the first two futures");
        // New copy reflects the third future
        assertEquals(3, laterCopy.size(), "Later copy must reflect the newly added future");
        assertTrue(laterCopy.contains(f3), "Later copy must contain the third future");
    }

    /* --------------------------------------------------------------------- *
     *  5. Independence after returned list modification
     * --------------------------------------------------------------------- */
    @Test
    void modifyingReturnedListDoesNotAffectInternalState() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        // modify the returned list
        copy.clear();
        List<ScheduledFuture<?>> afterClear = context.getCopyOfScheduledFutures();
        assertEquals(2, afterClear.size(), "Internal list must remain unchanged after clearing the returned copy");
        assertTrue(afterClear.containsAll(List.of(f1, f2)));
    }

    /* --------------------------------------------------------------------- *
     *  6. Copy contains null entry
     * --------------------------------------------------------------------- */
    @Test
    void nullScheduledFuture_isPreservedInCopy() {
        // add a null entry
        context.addScheduledFuture(null);
        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertEquals(1, copy.size(), "Copy size should be 1 when a null entry is added");
        assertNull(copy.get(0), "The element at index 0 must be null");
        // Defensive copy check
        assertNotSame(getInternalScheduledFutures(), copy, "Returned list must be a new instance even when it contains null");
    }

    /* --------------------------------------------------------------------- *
     *  7. Each call returns a new list instance
     * --------------------------------------------------------------------- */
    @Test
    void successiveCallsReturnDistinctListInstances() {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        List<ScheduledFuture<?>> listA = context.getCopyOfScheduledFutures();
        List<ScheduledFuture<?>> listB = context.getCopyOfScheduledFutures();
        assertNotSame(listA, listB, "Two successive calls must return different List objects");
        assertEquals(listA, listB, "Both lists must contain the same elements in the same order");
    }

    /* --------------------------------------------------------------------- *
     *  8. Shallow copy semantics
     * --------------------------------------------------------------------- */
    @Test
    void copyHoldsSameFutureReferences_shallowCopy() throws Exception {
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        try {
            ScheduledFuture<?> realFuture = executor.schedule(() -> {
                /* no‑op */
            }, 1, TimeUnit.SECONDS);
            context.addScheduledFuture(realFuture);
            List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
            // Cancel via the copy's reference
            ScheduledFuture<?> fromCopy = copy.get(0);
            assertTrue(fromCopy.cancel(false), "Cancellation via copy should succeed");
            // The same instance is stored internally, so internal view must reflect cancellation
            ScheduledFuture<?> internal = context.getCopyOfScheduledFutures().get(0);
            assertTrue(internal.isCancelled(), "Internal future must report cancelled after copy cancellation");
        } finally {
            executor.shutdownNow();
        }
    }

    /* --------------------------------------------------------------------- *
     *  9. Copy remains unchanged after internal list cleared
     * --------------------------------------------------------------------- */
    @Test
    void snapshotUnaffectedByInternalClear() throws Exception {
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f1 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f2 = mock(ScheduledFuture.class);
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> f3 = mock(ScheduledFuture.class);
        context.addScheduledFuture(f1);
        context.addScheduledFuture(f2);
        context.addScheduledFuture(f3);
        List<ScheduledFuture<?>> snapshot = context.getCopyOfScheduledFutures();
        // Clear internal list via reflection (ContextBase does not expose a clear method)
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        List<?> internal = (List<?>) field.get(context);
        internal.clear();
        // Snapshot must stay the same
        assertEquals(3, snapshot.size(), "Snapshot must retain its original size after internal clear");
        assertTrue(snapshot.containsAll(List.of(f1, f2, f3)));
    }

    /* --------------------------------------------------------------------- *
     * 10. Concurrent modification safety
     * --------------------------------------------------------------------- */
    @Test
    void concurrentAddsAndCopiesYieldConsistentSnapshots() throws Exception {
        final int threadCount = 10;
        final int futuresPerThread = 100;
        ExecutorService addPool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicBoolean exceptionOccurred = new AtomicBoolean(false);
        List<Integer> observedSizes = new CopyOnWriteArrayList<>();
        // Worker that adds futures
        Runnable adder = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < futuresPerThread; i++) {
                    @SuppressWarnings("unchecked")
                    ScheduledFuture<Object> f = mock(ScheduledFuture.class);
                    context.addScheduledFuture(f);
                }
            } catch (Exception e) {
                exceptionOccurred.set(true);
            } finally {
                doneLatch.countDown();
            }
        };
        // Submit adders
        for (int i = 0; i < threadCount; i++) {
            addPool.submit(adder);
        }
        // Start adding and simultaneously capture snapshots
        startLatch.countDown();
        for (int i = 0; i < 20; i++) {
            List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
            observedSizes.add(copy.size());
            // Small pause to increase interleaving
            Thread.sleep(10);
        }
        // Wait for all adders to finish
        doneLatch.await();
        addPool.shutdownNow();
        assertFalse(exceptionOccurred.get(), "No exception should have been thrown during concurrent execution");
        // All observed sizes must be within the expected range
        for (Integer size : observedSizes) {
            assertTrue(size >= 0 && size <= threadCount * futuresPerThread, "Observed size " + size + " is out of expected bounds");
        }
        // Final size must be exactly the total number of futures added
        assertEquals(threadCount * futuresPerThread, context.getCopyOfScheduledFutures().size(), "After all threads complete, internal list must contain all futures");
    }

    /* --------------------------------------------------------------------- *
     * 11. Internal list null leads to NPE
     * --------------------------------------------------------------------- */
    @Test
    void nullInternalList_throwsNullPointerException() throws Exception {
        // Set the private field scheduledFutures to null via reflection
        Field field = ContextBase.class.getDeclaredField("scheduledFutures");
        field.setAccessible(true);
        field.set(context, null);
        assertThrows(NullPointerException.class, () -> context.getCopyOfScheduledFutures(), "Calling getCopyOfScheduledFutures() when internal list is null must throw NPE");
    }

    /* --------------------------------------------------------------------- *
     *  Utility: obtain the internal scheduledFutures list for assertions
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private List<ScheduledFuture<?>> getInternalScheduledFutures() {
        try {
            Field field = ContextBase.class.getDeclaredField("scheduledFutures");
            field.setAccessible(true);
            return (List<ScheduledFuture<?>>) field.get(context);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
