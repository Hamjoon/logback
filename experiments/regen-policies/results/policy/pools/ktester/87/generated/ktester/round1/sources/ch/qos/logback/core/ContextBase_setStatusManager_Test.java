package ch.qos.logback.core;

import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
// import ch.qos.logback.core.status.BasicStatusManager;

// @ExtendWith(Mockito.MockitoExtension.class)
class ContextBase_setStatusManager_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Use the public no‑arg constructor; it internally calls initCollisionMaps()
        context = new ContextBase();
    }

    @Test
    void setStatusManager_nullArgument_throwsIllegalArgumentException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> context.setStatusManager(null), "Expected setStatusManager(null) to throw, but it didn't");
        assertEquals("null StatusManager not allowed", thrown.getMessage());
    }

    @Test
    void setStatusManager_validArgument_replacesStatusManager() {
        // Given: a mock StatusManager
        StatusManager mockStatusManager = mock(StatusManager.class);
        // When: we set it on the context
        context.setStatusManager(mockStatusManager);
        // Then: the context should return the same instance via getStatusManager()
        assertSame(mockStatusManager, context.getStatusManager(), "The StatusManager set should be the one returned by getStatusManager()");
    }

    /**
     * Verify that a second call to {@code setStatusManager} overwrites the
     * previously stored manager.
     */
    @Test
    void setStatusManager_replaceExistingManager() {
        // First manager
        StatusManager first = new BasicStatusManager();
        context.setStatusManager(first);
        assertSame(first, context.getStatusManager(), "First manager should be stored after first call");
        // Second manager
        StatusManager second = mock(StatusManager.class);
        context.setStatusManager(second);
        assertSame(second, context.getStatusManager(), "Second manager should replace the first one");
        assertNotSame(first, context.getStatusManager(), "Stored manager must not be the first instance after replacement");
    }

    /**
     * Setting the same instance twice must leave the stored reference unchanged.
     */
    @Test
    void setStatusManager_sameInstanceResets_noChange() {
        StatusManager shared = new BasicStatusManager();
        // First set
        context.setStatusManager(shared);
        assertSame(shared, context.getStatusManager(), "Shared manager should be stored after first call");
        // Second set with the same reference
        context.setStatusManager(shared);
        assertSame(shared, context.getStatusManager(), "Stored reference must remain the same after re‑setting the identical instance");
    }

    /**
     * Any object that implements {@link StatusManager} must be accepted.
     * Here we use an anonymous implementation that does nothing.
     */
    @Test
    void setStatusManager_customImplementation_isAccepted() {
        // Anonymous custom implementation based on BasicStatusManager (no abstract methods to implement)
        StatusManager custom = new BasicStatusManager() {
        };
        // The test focuses only on the storage behaviour, not on the methods themselves.
        context.setStatusManager(custom);
        assertSame(custom, context.getStatusManager(), "Custom StatusManager implementation must be stored unchanged");
    }

    /**
     * Stress test: invoke {@code setStatusManager} concurrently from two threads.
     * The method is not synchronized, but it must not throw and the final
     * stored value should be one of the two supplied instances (last write wins).
     */
    @Test
    void setStatusManager_concurrentCalls_noException_lastWriteWins() throws Exception {
        // Two distinct managers
        StatusManager managerA = mock(StatusManager.class, "managerA");
        StatusManager managerB = mock(StatusManager.class, "managerB");
        // Latch to start both threads at the same time
        CountDownLatch startLatch = new CountDownLatch(1);
        // Latch to wait for both threads to finish
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable taskA = () -> {
            try {
                startLatch.await();
                context.setStatusManager(managerA);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable taskB = () -> {
            try {
                startLatch.await();
                context.setStatusManager(managerB);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);
        executor.submit(taskA);
        executor.submit(taskB);
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish (with a reasonable timeout)
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Both threads should finish within the timeout");
        // No exception should have been thrown; verify the final stored manager
        StatusManager finalManager = context.getStatusManager();
        assertTrue(finalManager == managerA || finalManager == managerB, "Final StatusManager should be either managerA or managerB");
        executor.shutdownNow();
    }
}