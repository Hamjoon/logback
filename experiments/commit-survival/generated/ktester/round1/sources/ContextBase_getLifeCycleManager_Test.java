package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;

class ContextBase_getLifeCycleManager_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance
        context = new ContextBase();
    }

    @Test
    void getLifeCycleManager_initializesAndReturnsSameInstance() {
        // First invocation should create a LifeCycleManager instance
        LifeCycleManager manager1 = context.getLifeCycleManager();
        assertNotNull(manager1, "First call to getLifeCycleManager() should not return null");
        assertTrue(manager1 instanceof LifeCycleManager, "Returned object should be an instance of LifeCycleManager");
        // Subsequent invocations must return the very same instance (lazy‑initialisation)
        LifeCycleManager manager2 = context.getLifeCycleManager();
        assertSame(manager1, manager2, "Subsequent calls to getLifeCycleManager() should return the same instance");
    }

    @Test
    void getLifeCycleManager_isThreadSafe() throws InterruptedException {
        // Run getLifeCycleManager() concurrently from several threads and verify
        // that all threads receive the same instance.
        final LifeCycleManager[] results = new LifeCycleManager[5];
        Thread[] threads = new Thread[results.length];
        for (int i = 0; i < results.length; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> results[idx] = context.getLifeCycleManager());
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        LifeCycleManager first = results[0];
        assertNotNull(first, "Manager should have been created by at least one thread");
        for (int i = 1; i < results.length; i++) {
            assertSame(first, results[i], "All threads must receive the same LifeCycleManager instance");
        }
    }

    @Test
    void isolationAcrossMultipleContextBaseInstances() {
        // Two distinct ContextBase objects must not share a LifeCycleManager.
        ContextBase ctx1 = new ContextBase();
        ContextBase ctx2 = new ContextBase();
        LifeCycleManager mgr1 = ctx1.getLifeCycleManager();
        LifeCycleManager mgr2 = ctx2.getLifeCycleManager();
        assertNotNull(mgr1);
        assertNotNull(mgr2);
        assertNotSame(mgr1, mgr2, "Each ContextBase should have its own LifeCycleManager (no static sharing)");
    }

    @Test
    void effectOfResetOnLifeCycleManager() {
        // Obtain a manager, reset the context and obtain a new manager.
        LifeCycleManager beforeReset = context.getLifeCycleManager();
        assertNotNull(beforeReset, "Manager before reset must not be null");
        // The public reset() method should clear the cached manager.
        context.reset();
        LifeCycleManager afterReset = context.getLifeCycleManager();
        assertNotNull(afterReset, "Manager after reset must not be null");
        assertNotSame(beforeReset, afterReset, "A new LifeCycleManager instance should be created after reset()");
    }

    @Test
    void lifeCycleManagerStabilityAcrossStartStop() {
        // start() and stop() must not recreate the manager.
        context.start();
        LifeCycleManager afterStart = context.getLifeCycleManager();
        assertNotNull(afterStart, "Manager after start() must not be null");
        context.stop();
        LifeCycleManager afterStop = context.getLifeCycleManager();
        assertNotNull(afterStop, "Manager after stop() must not be null");
        assertSame(afterStart, afterStop, "LifeCycleManager instance should remain the same across start/stop");
    }

    @Test
    void noSideEffectsOnPropertyMapWhenRetrievingLifeCycleManager() {
        // Populate property map, invoke getLifeCycleManager, then verify map unchanged.
        String key = "testKey";
        String value = "testValue";
        context.putProperty(key, value);
        // Capture the map size before the call.
        int sizeBefore = context.getCopyOfPropertyMap().size();
        // Invoke method under test.
        context.getLifeCycleManager();
        // Verify property map still contains the original entry and size unchanged.
        assertEquals(value, context.getProperty(key), "Property value must remain unchanged after getLifeCycleManager()");
        assertEquals(sizeBefore, context.getCopyOfPropertyMap().size(), "Property map size must remain unchanged after getLifeCycleManager()");
    }

    @Test
    void concurrentReinitializationAfterReset() throws InterruptedException {
        // Reset the context first.
        context.reset();
        final LifeCycleManager[] results = new LifeCycleManager[6];
        Thread[] threads = new Thread[results.length];
        for (int i = 0; i < results.length; i++) {
            final int idx = i;
            threads[i] = new Thread(() -> results[idx] = context.getLifeCycleManager());
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        LifeCycleManager first = results[0];
        assertNotNull(first, "Manager should have been created after reset");
        for (int i = 1; i < results.length; i++) {
            assertSame(first, results[i], "All threads must receive the same new LifeCycleManager instance after reset");
        }
    }
}
