package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import ch.qos.logback.core.status.StatusManager;
// <-- added import for Mockito
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ContextBase_setStatusManager_Test {

    private ContextBase context;

    @Mock
    private StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        context = null;
    }

    @Test
    void setStatusManager_nullArgument_throwsIllegalArgumentException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> context.setStatusManager(null), "Expected setStatusManager(null) to throw IllegalArgumentException");
        assertEquals("null StatusManager not allowed", thrown.getMessage(), "Exception message should match the contract");
    }

    @Test
    void setStatusManager_validArgument_replacesStatusManager() {
        // Sanity check: the default manager is not the mock instance.
        assertNotSame(mockStatusManager, context.getStatusManager(), "Pre‑condition: default manager should differ from mock");
        // Invoke the method under test.
        context.setStatusManager(mockStatusManager);
        // The getter should now return the mock instance.
        assertSame(mockStatusManager, context.getStatusManager(), "After setStatusManager, getStatusManager should return the provided instance");
    }

    @Test
    void setStatusManager_replacement_secondInstanceOverridesFirst() {
        // First manager
        StatusManager first = Mockito.mock(StatusManager.class);
        // Second manager
        StatusManager second = Mockito.mock(StatusManager.class);
        context.setStatusManager(first);
        assertSame(first, context.getStatusManager(), "After first call, manager should be the first instance");
        // Second call should replace the first one.
        context.setStatusManager(second);
        assertSame(second, context.getStatusManager(), "After second call, manager should be the second instance");
    }

    @Test
    void setStatusManager_idempotent_sameInstanceMultipleCalls() {
        StatusManager single = Mockito.mock(StatusManager.class);
        // First call
        context.setStatusManager(single);
        assertSame(single, context.getStatusManager(), "After first call, manager should be the provided instance");
        // Second call with the same instance – should not throw and keep the reference.
        context.setStatusManager(single);
        assertSame(single, context.getStatusManager(), "After second identical call, manager should remain the same instance");
    }

    @Test
    void setStatusManager_multipleSequentialCalls_lastOneWins() {
        StatusManager one = Mockito.mock(StatusManager.class);
        StatusManager two = Mockito.mock(StatusManager.class);
        StatusManager three = Mockito.mock(StatusManager.class);
        context.setStatusManager(one);
        assertSame(one, context.getStatusManager(), "After first call, manager should be 'one'");
        context.setStatusManager(two);
        assertSame(two, context.getStatusManager(), "After second call, manager should be 'two'");
        context.setStatusManager(three);
        assertSame(three, context.getStatusManager(), "After third call, manager should be 'three'");
    }

    @Test
    void setStatusManager_concurrentUpdates_noException_finalManagerIsOneOfSupplied() throws Exception {
        // Prepare distinct managers for each thread.
        List<StatusManager> managers = Arrays.asList(Mockito.mock(StatusManager.class), Mockito.mock(StatusManager.class), Mockito.mock(StatusManager.class), Mockito.mock(StatusManager.class));
        int threadCount = managers.size();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Each thread waits on startLatch, then calls setStatusManager with its manager.
        for (int i = 0; i < threadCount; i++) {
            final StatusManager mgr = managers.get(i);
            executor.submit(() -> {
                try {
                    // ensure all threads start at roughly the same time
                    startLatch.await();
                    context.setStatusManager(mgr);
                } catch (Exception e) {
                    fail("Unexpected exception in concurrent setStatusManager: " + e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Wait for all to finish.
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish within timeout");
        // Shut down executor.
        executor.shutdownNow();
        // The final manager must be non‑null and one of the supplied instances.
        StatusManager finalMgr = context.getStatusManager();
        assertNotNull(finalMgr, "Final StatusManager should not be null");
        assertTrue(managers.contains(finalMgr), "Final StatusManager should be one of the managers set concurrently");
    }
}
