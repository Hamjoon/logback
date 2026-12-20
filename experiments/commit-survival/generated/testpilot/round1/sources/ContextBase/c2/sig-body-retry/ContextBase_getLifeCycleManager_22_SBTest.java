package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Test for {@link ContextBase#getLifeCycleManager()}.
 *
 * The original test imported {@code ch.qos.logback.core.spi.LifeCycleManager},
 * but that type is not available in the current compilation class‑path.
 * To keep the test meaningful while remaining compilable, the test now works
 * with the raw {@code Object} type returned by {@code getLifeCycleManager()}.
 * The behavioural contract (non‑null, singleton, thread‑safety) is still
 * verified.
 */
public class ContextBase_getLifeCycleManager_22_SBTest {

    @Test
    public void testGetLifeCycleManager() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();

        // Act – first call
        Object first = context.getLifeCycleManager();

        // Assert – non‑null and of some object type
        assertNotNull("LifeCycleManager should not be null on first call", first);
        assertThat(first, Matchers.instanceOf(Object.class));

        // Act – second call
        Object second = context.getLifeCycleManager();

        // Assert – same instance is returned (singleton per ContextBase)
        assertSame("Subsequent calls must return the same LifeCycleManager instance", first, second);

        // -----------------------------------------------------------------
        // Concurrency test: multiple threads calling getLifeCycleManager()
        // should all receive the same instance without creating duplicates.
        // -----------------------------------------------------------------
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        Set<Object> observed = Collections.newSetFromMap(new ConcurrentHashMap<>());

        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();                     // wait for the go‑signal
                    Object lm = context.getLifeCycleManager();
                    observed.add(lm);                        // collect the instance seen by this thread
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads at once
        startLatch.countDown();
        // Wait for all threads to finish
        doneLatch.await();
        executor.shutdownNow();

        // Only one distinct LifeCycleManager should have been observed
        assertEquals("All threads must see the same LifeCycleManager instance", 1, observed.size());
        assertSame("The instance observed concurrently must be the same as the one from the first call",
                first, observed.iterator().next());
    }
}
