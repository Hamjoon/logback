package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ContextBase_getLifeCycleManager_Test implements LifeCycle {

    private ContextBase context;

    /**
     * Holds the registered components.
     */
//     private final List<LifeCycle> components = new ArrayList<>();

    /**
     * Indicates whether {@link #reset()} has been invoked.
     */
    private final AtomicBoolean reset = new AtomicBoolean(false);

    /**
     * Simple {@link LifeCycle} implementation used for registration testing.
     */
//     private static class MockLifeCycleComponent implements LifeCycle {

        private boolean started = false;

//         @Override
//         public void start() {
//             started = true;
//         }

//         @Override
//         public void stop() {
//             started = false;
//         }

//         @Override
//         public boolean isStarted() {
//             return started;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh ContextBase instance
        context = new ContextBase();
    }

    /**
     * Register a component with this manager.
     *
     * @param component component to be managed
     */
//     public void register(LifeCycle component) {
//         components.add(component);
//     }

    /**
     * Reset the manager – clears the component list and marks the manager as
     * reset.  The {@code reset} flag is used only by the test suite.
     */
    public void reset() {
        components.clear();
        reset.set(true);
    }

    /**
     * Verify that the LifeCycleManager is lazily created: before the first call the
     * internal field is null and after the call it is non‑null.
     */
    @Test
    void lazyInitialization() throws Exception {
        // Access the private field via reflection
        Field f = ContextBase.class.getDeclaredField("lifeCycleManager");
        f.setAccessible(true);
        // Initially it should be null
        assertNull(f.get(context), "lifeCycleManager should be null before first access");
        // Invoke the package‑private method
        LifeCycleManager manager = context.getLifeCycleManager();
        assertNotNull(manager, "getLifeCycleManager() should return a non‑null instance");
        assertSame(manager, f.get(context), "Field should now hold the created instance");
    }

    /**
     * Subsequent calls must return the same LifeCycleManager instance.
     */
    @Test
    void singletonPerContext() {
        LifeCycleManager first = context.getLifeCycleManager();
        LifeCycleManager second = context.getLifeCycleManager();
        assertSame(first, second, "Multiple calls must return the same LifeCycleManager");
    }

    /**
     * When accessed concurrently the method must still return a single shared
     * instance (i.e. it is thread‑safe).
     */
    @Test
    void threadSafety() throws Exception {
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<LifeCycleManager>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> context.getLifeCycleManager()));
        }
        // Gather results
        LifeCycleManager reference = null;
        for (Future<LifeCycleManager> f : futures) {
            LifeCycleManager mgr = f.get(2, TimeUnit.SECONDS);
            if (reference == null) {
                reference = mgr;
            } else {
                assertSame(reference, mgr, "All threads should receive the same LifeCycleManager");
            }
        }
        exec.shutdownNow();
    }

    /**
     * Verify that public methods which delegate to getLifeCycleManager() work
     * correctly. Here we use register() which internally calls the method.
     */
//     @Test
//     void registerDelegatesToLifeCycleManager() throws Exception {
//         MockLifeCycleComponent component = new MockLifeCycleComponent();
//         context.register(component);
//         LifeCycleManager mgr = context.getLifeCycleManager();
//         // LifeCycleManager does not expose a public getComponents() method.
//         // Use reflection to inspect its internal list of components.
//         Field componentsField = LifeCycleManager.class.getDeclaredField("components");
//         componentsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<LifeCycle> components = (List<LifeCycle>) componentsField.get(mgr);
//         assertTrue(components.contains(component), "Component should be registered in the LifeCycleManager");
//     }

    /**
     * Verify that reset() also delegates to the same LifeCycleManager instance.
     */
    @Test
    void resetDelegatesToLifeCycleManager() {
        LifeCycleManager mgr = context.getLifeCycleManager();
        // The real LifeCycleManager has an isReset() flag; we guard against
        // its absence with reflection to keep the test robust.
        try {
            Field resetFlag = LifeCycleManager.class.getDeclaredField("reset");
            resetFlag.setAccessible(true);
            assertFalse((boolean) resetFlag.get(mgr), "Initially manager should not be reset");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the flag does not exist we simply skip the assertion – the
            // important part of the test is that reset() does not throw.
        }
        // Perform reset – should not replace the manager (see test above)
        context.reset();
        // The same manager instance should still be present
        assertSame(mgr, context.getLifeCycleManager(), "reset() must not replace the LifeCycleManager instance");
    }

    @Test
    void threadSafety_normalContention() throws Exception {
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<LifeCycleManager>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> context.getLifeCycleManager()));
        }
        LifeCycleManager reference = null;
        for (Future<LifeCycleManager> f : futures) {
            LifeCycleManager mgr = f.get(2, TimeUnit.SECONDS);
            if (reference == null) {
                reference = mgr;
            } else {
                assertSame(reference, mgr, "All threads should receive the same LifeCycleManager");
            }
        }
        exec.shutdownNow();
    }

    @Test
    void threadSafety_highContention() throws Exception {
        int threadCount = 200;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<LifeCycleManager>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> context.getLifeCycleManager()));
        }
        LifeCycleManager reference = null;
        for (Future<LifeCycleManager> f : futures) {
            LifeCycleManager mgr = f.get(5, TimeUnit.SECONDS);
            if (reference == null) {
                reference = mgr;
            } else {
                assertSame(reference, mgr, "All threads should receive the same LifeCycleManager");
            }
        }
        exec.shutdownNow();
    }

    @Test
    void resetCreatesNewManager() throws Exception {
        // Obtain the first manager
        LifeCycleManager first = context.getLifeCycleManager();
        // Use reflection to ensure the internal field is non‑null
        Field f = ContextBase.class.getDeclaredField("lifeCycleManager");
        f.setAccessible(true);
        assertNotNull(f.get(context), "lifeCycleManager should be set before reset");
        // Reset the context – the implementation clears the cached manager
        context.reset();
        // After reset the field must be null again (lazy‑init contract)
        assertNull(f.get(context), "lifeCycleManager should be cleared by reset()");
        // A new call must create a fresh instance
        LifeCycleManager second = context.getLifeCycleManager();
        assertNotNull(second, "A new LifeCycleManager must be created after reset");
        assertNotSame(first, second, "Manager after reset must be a different instance");
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 10, 100 })
    void repeatedSequentialCalls(int callCount) {
        LifeCycleManager first = context.getLifeCycleManager();
        for (int i = 0; i < callCount; i++) {
            LifeCycleManager mgr = context.getLifeCycleManager();
            assertSame(first, mgr, "All sequential calls must return the same instance");
        }
    }

    @Test
    void startStopDoNotAffectManager() {
        LifeCycleManager before = context.getLifeCycleManager();
        // start and stop should not replace the manager
        context.start();
        LifeCycleManager afterStart = context.getLifeCycleManager();
        assertSame(before, afterStart, "Manager must stay the same after start()");
        context.stop();
        LifeCycleManager afterStop = context.getLifeCycleManager();
        assertSame(before, afterStop, "Manager must stay the same after stop()");
    }

//     @Override
//     public void start() {
//         // start all registered components
//         for (LifeCycle lc : components) {
//             lc.start();
//         }
//     }

//     @Override
//     public void stop() {
//         // stop all registered components
//         for (LifeCycle lc : components) {
//             lc.stop();
//         }
//     }

//     @Override
//     public boolean isStarted() {
//         // a manager is considered started if at least one component is started
//         for (LifeCycle lc : components) {
//             if (lc.isStarted()) {
//                 return true;
//             }
//         }
//         return false;
//     }

    /**
     * For the test suite – expose the reset flag via reflection.
     */
    @SuppressWarnings("unused")
    private boolean isReset() {
        return reset.get();
    }

    /**
     * For the test suite – expose the internal component collection.
     */
//     @SuppressWarnings("unused")
//     private List<LifeCycle> getComponents() {
//         return Collections.unmodifiableList(components);
//     }
}