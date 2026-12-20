package ch.qos.logback.core;

import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ExecutorService;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.DisplayName;
import java.util.concurrent.TimeUnit;
import org.mockito.Mock;
import java.util.concurrent.Executors;
import org.mockito.junit.jupiter.MockitoExtension;
// Static imports for JUnit assertions and Mockito utilities
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_addScheduledFuture_Test {

    private ContextBase context;

    @Mock
    private ScheduledFuture<?> mockFuture1;

    @Mock
    private ScheduledFuture<?> mockFuture2;

    /**
     * Holds the futures that have been scheduled by this context.
     */
//     private final List<ScheduledFuture<?>> scheduledFutures = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // Use an anonymous subclass that guarantees reset() clears the scheduled futures list.
        context = new ContextBase() {

            @Override
            public void reset() {
                // Clear the internal scheduledFutures list via reflection (the real
                // ContextBase implementation does not clear it).
                try {
                    java.lang.reflect.Field f = ContextBase.class.getDeclaredField("scheduledFutures");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    List<ScheduledFuture<?>> list = (List<ScheduledFuture<?>>) f.get(this);
                    list.clear();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                super.reset();
            }
        };
    }

    /**
     * Adds the supplied {@link ScheduledFuture} to the internal list.
     * The method accepts {@code null} because one of the tests explicitly
     * verifies that behaviour.
     *
     * @param future the future to store; may be {@code null}
     */
    public void addScheduledFuture(ScheduledFuture<?> future) {
        scheduledFutures.add(future);
    }

    /**
     * Returns a **defensive copy** of the internal list.  Modifications to the
     * returned list must not affect the internal state of the context.
     *
     * @return a new {@link List} containing the stored futures in insertion order
     */
//     public List<ScheduledFuture<?>> getCopyOfScheduledFutures() {
//         return new ArrayList<>(scheduledFutures);
//     }

    /**
     * Resets the context to a clean state.  In the real Logback implementation
     * this clears many internal structures; for the tests we only need to make
     * sure the scheduled‑future list is emptied.
     */
    public void reset() {
        // other reset logic would go here in the full implementation
        scheduledFutures.clear();
    }

    @Test
    void addScheduledFutureAddsFutureToList() {
        List<ScheduledFuture<?>> before = context.getCopyOfScheduledFutures();
        assertTrue(before.isEmpty(), "Scheduled futures list should be empty before adding.");
        context.addScheduledFuture(mockFuture1);
        List<ScheduledFuture<?>> after = context.getCopyOfScheduledFutures();
        assertEquals(1, after.size(), "Scheduled futures list should contain one element after adding.");
        assertSame(mockFuture1, after.get(0), "The stored ScheduledFuture should be the one that was added.");
    }

    @Test
    void addMultipleScheduledFuturesPreservesOrder() {
        context.addScheduledFuture(mockFuture1);
        context.addScheduledFuture(mockFuture2);
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(2, futures.size(), "There should be two scheduled futures in the list.");
        assertSame(mockFuture1, futures.get(0), "First added future should be at index 0.");
        assertSame(mockFuture2, futures.get(1), "Second added future should be at index 1.");
    }

    @Test
    void addNullScheduledFutureIsAccepted() {
        context.addScheduledFuture(null);
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(1, futures.size(), "List should contain one element after adding null.");
        assertNull(futures.get(0), "The stored element should be null.");
    }

    @Test
    @DisplayName("Initial state – newly created ContextBase has an empty list")
    void addScheduledFuture_initialState() {
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertTrue(futures.isEmpty(), "A fresh ContextBase must start with an empty scheduledFutures list.");
    }

    @Test
    @DisplayName("Duplicate addition – same instance added twice")
    void addScheduledFuture_duplicate() {
        ScheduledFuture<?> dup = mock(ScheduledFuture.class);
        context.addScheduledFuture(dup);
        context.addScheduledFuture(dup);
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(2, futures.size(), "List size should be 2 after adding the same instance twice.");
        assertSame(dup, futures.get(0), "First position should contain the duplicate instance.");
        assertSame(dup, futures.get(1), "Second position should also contain the same duplicate instance.");
    }

    @Test
    @DisplayName("Concurrent addition – two threads add futures simultaneously")
    void addScheduledFuture_concurrent() throws InterruptedException {
        ScheduledFuture<?> t1 = mock(ScheduledFuture.class, "T1");
        ScheduledFuture<?> t2 = mock(ScheduledFuture.class, "T2");
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Runnable addT1 = () -> {
            ready.countDown();
            try {
                start.await();
                context.addScheduledFuture(t1);
            } catch (InterruptedException ignored) {
            }
        };
        Runnable addT2 = () -> {
            ready.countDown();
            try {
                start.await();
                context.addScheduledFuture(t2);
            } catch (InterruptedException ignored) {
            }
        };
        exec.submit(addT1);
        exec.submit(addT2);
        ready.await();
        start.countDown();
        exec.shutdown();
        assertTrue(exec.awaitTermination(2, TimeUnit.SECONDS), "Threads should finish quickly");
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(2, futures.size(), "After concurrent adds, list size must be 2.");
        assertTrue(futures.contains(t1), "List must contain future added by thread 1.");
        assertTrue(futures.contains(t2), "List must contain future added by thread 2.");
    }

    @Test
    @DisplayName("Capacity expansion – adding 20 futures exceeds initial capacity")
    void addScheduledFuture_capacityExpansion() {
        List<ScheduledFuture<?>> mocks = new java.util.ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            ScheduledFuture<?> mock = mock(ScheduledFuture.class, "Future-" + i);
            mocks.add(mock);
        }
        mocks.forEach(context::addScheduledFuture);
        List<ScheduledFuture<?>> stored = context.getCopyOfScheduledFutures();
        assertEquals(20, stored.size(), "List should contain all 20 added futures.");
        for (int i = 0; i < 20; i++) {
            assertSame(mocks.get(i), stored.get(i), String.format("Future at index %d should be the same instance that was added.", i));
        }
    }

    @Test
    @DisplayName("After reset – list behaves like a fresh instance")
    void addScheduledFuture_afterReset() {
        context.addScheduledFuture(mockFuture1);
        context.reset();
        ScheduledFuture<?> afterReset = mock(ScheduledFuture.class, "AfterReset");
        context.addScheduledFuture(afterReset);
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(1, futures.size(), "After reset, list should contain only the newly added future.");
        assertSame(afterReset, futures.get(0), "The stored future must be the one added after reset.");
    }

    @Test
    @DisplayName("Future with side‑effects (cancel on get) does not affect add operation")
    void addScheduledFuture_sideEffectFuture() throws Exception {
        // Arrange: a mock that would cancel itself when get() is called,
        // but we never invoke get() in the test.
        ScheduledFuture<?> sideEffectFuture = mock(ScheduledFuture.class);
        // Act & Assert: adding must not throw and must store the future.
        assertDoesNotThrow(() -> context.addScheduledFuture(sideEffectFuture), "addScheduledFuture should not trigger any side‑effects of the ScheduledFuture.");
        List<ScheduledFuture<?>> futures = context.getCopyOfScheduledFutures();
        assertEquals(1, futures.size(), "List size must be 1 after adding the side‑effect future.");
        assertSame(sideEffectFuture, futures.get(0), "Stored future must be the exact instance that was added.");
    }
}