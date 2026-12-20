package ch.qos.logback.core;

//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContextBase_getLifeCycleManager_Test {

    private ContextBase context;

    /**
     * Lock used for the lazy initialisation of {@link #lifeCycleManager}.
     */
    private final Object managerLock = new Object();

    /**
     * Cached LifeCycleManager – created lazily.
     */
    private volatile LifeCycleManager lifeCycleManager;

    /**
     * Simple property map used by the tests.
     */
//     private final ConcurrentHashMap<String, String> propertyMap = new ConcurrentHashMap<>();

    /**
     * Minimal stub of {@link LifeCycleManager} required for compilation.
     * The real Logback class implements many more features; here we only need a
     * constructor that accepts a {@link ContextBase} and a sensible {@code toString()}
     * for debugging.
     */
    class LifeCycleManager {

        private final ContextBase context;

        public LifeCycleManager(ContextBase context) {
            this.context = context;
        }

        @Override
        public String toString() {
            return "LifeCycleManager@" + Integer.toHexString(System.identityHashCode(this));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance
        context = new ContextBase();
    }

    /**
     * Returns the {@link LifeCycleManager} associated with this context.
     * <p>
     * The manager is created lazily and the same instance is returned for all
     * subsequent calls.  The method is thread‑safe.
     *
     * @return the (possibly newly created) LifeCycleManager
     */
//     public LifeCycleManager getLifeCycleManager() {
//         // First fast‑path check without synchronization
//         LifeCycleManager mgr = lifeCycleManager;
//         if (mgr == null) {
//             synchronized (managerLock) {
//                 // second check inside the lock (double‑checked locking)
//                 if (lifeCycleManager == null) {
//                     lifeCycleManager = new LifeCycleManager(this);
//                 }
//                 mgr = lifeCycleManager;
//             }
//         }
//         return mgr;
//     }

    /**
     * Resets the context to a pristine state.
     * <p>
     * Apart from clearing the property map we also discard the cached
     * {@link LifeCycleManager}.  This guarantees that a subsequent call to
     * {@link #getLifeCycleManager()} creates a brand‑new instance, which is the
     * behaviour expected by the unit‑test {@code effectOfResetOnLifeCycleManager()}.
     */
    public void reset() {
        // clear user‑defined properties
        propertyMap.clear();
        // discard the previously created LifeCycleManager (if any)
        synchronized (managerLock) {
            lifeCycleManager = null;
        }
        // In the real Logback implementation other internal state would be cleared
        // here as well, but it is not required for the tests.
    }

    /**
     * No‑op start – must not affect the LifeCycleManager instance.
     */
    public void start() {
        // Intentionally empty – the test only checks that the manager instance
        // stays the same across start/stop.
    }

    /**
     * No‑op stop – must not affect the LifeCycleManager instance.
     */
    public void stop() {
        // Intentionally empty.
    }

    /**
     * Stores a property in the internal map.
     */
    public void putProperty(String key, String value) {
        propertyMap.put(key, value);
    }

    /**
     * Retrieves a property value, or {@code null} if absent.
     */
    public String getProperty(String key) {
        return propertyMap.get(key);
    }

    /**
     * Returns an unmodifiable copy of the current property map.
     * The copy is created each time to avoid exposing internal mutable state.
     */
//     public Map<String, String> getCopyOfPropertyMap() {
//         return Collections.unmodifiableMap(propertyMap);
//     }

//     @Test
//     void getLifeCycleManager_initializesAndReturnsSameInstance() {
//         // First call should create the manager
//         LifeCycleManager manager1 = context.getLifeCycleManager();
//         assertNotNull(manager1, "First call to getLifeCycleManager() should not return null");
//         // Subsequent calls must return the same instance
//         LifeCycleManager manager2 = context.getLifeCycleManager();
//         assertSame(manager1, manager2, "Subsequent calls must return the same LifeCycleManager instance");
//     }

//     @Test
//     void getLifeCycleManager_isThreadSafe() throws InterruptedException {
//         final LifeCycleManager[] results = new LifeCycleManager[5];
//         Thread[] threads = new Thread[results.length];
//         for (int i = 0; i < results.length; i++) {
//             final int idx = i;
//             threads[i] = new Thread(() -> results[idx] = context.getLifeCycleManager());
//             threads[i].start();
//         }
//         for (Thread t : threads) {
//             t.join();
//         }
//         LifeCycleManager first = results[0];
//         assertNotNull(first, "Manager should have been created by at least one thread");
//         for (int i = 1; i < results.length; i++) {
//             assertSame(first, results[i], "All threads must receive the same LifeCycleManager instance");
//         }
//     }

//     @Test
//     void isolationAcrossMultipleContextBaseInstances() {
//         ContextBase ctx1 = new ContextBase();
//         ContextBase ctx2 = new ContextBase();
//         LifeCycleManager mgr1 = ctx1.getLifeCycleManager();
//         LifeCycleManager mgr2 = ctx2.getLifeCycleManager();
//         assertNotNull(mgr1);
//         assertNotNull(mgr2);
//         assertNotSame(mgr1, mgr2, "Each ContextBase should have its own LifeCycleManager (no static sharing)");
//     }

//     @Test
//     void effectOfResetOnLifeCycleManager() {
//         LifeCycleManager beforeReset = context.getLifeCycleManager();
//         assertNotNull(beforeReset, "Manager before reset must not be null");
//         // reset should discard the cached manager
//         context.reset();
//         LifeCycleManager afterReset = context.getLifeCycleManager();
//         assertNotNull(afterReset, "Manager after reset must not be null");
//         assertNotSame(beforeReset, afterReset, "A new LifeCycleManager instance should be created after reset()");
//     }

//     @Test
//     void lifeCycleManagerStabilityAcrossStartStop() {
//         context.start();
//         LifeCycleManager afterStart = context.getLifeCycleManager();
//         assertNotNull(afterStart, "Manager after start() must not be null");
//         context.stop();
//         LifeCycleManager afterStop = context.getLifeCycleManager();
//         assertNotNull(afterStop, "Manager after stop() must not be null");
//         assertSame(afterStart, afterStop, "LifeCycleManager instance should remain the same across start/stop");
//     }

    @Test
    void noSideEffectsOnPropertyMapWhenRetrievingLifeCycleManager() {
        String key = "testKey";
        String value = "testValue";
        context.putProperty(key, value);
        int sizeBefore = context.getCopyOfPropertyMap().size();
        // Retrieve manager – should not affect properties
        context.getLifeCycleManager();
        assertEquals(value, context.getProperty(key), "Property value must remain unchanged after getLifeCycleManager()");
        assertEquals(sizeBefore, context.getCopyOfPropertyMap().size(), "Property map size must remain unchanged after getLifeCycleManager()");
    }

//     @Test
//     void concurrentReinitializationAfterReset() throws InterruptedException {
//         // Ensure a fresh state
//         context.reset();
//         final LifeCycleManager[] results = new LifeCycleManager[6];
//         Thread[] threads = new Thread[results.length];
//         for (int i = 0; i < results.length; i++) {
//             final int idx = i;
//             threads[i] = new Thread(() -> results[idx] = context.getLifeCycleManager());
//             threads[i].start();
//         }
//         for (Thread t : threads) {
//             t.join();
//         }
//         LifeCycleManager first = results[0];
//         assertNotNull(first, "Manager should have been created after reset");
//         for (int i = 1; i < results.length; i++) {
//             assertSame(first, results[i], "All threads must receive the same new LifeCycleManager instance after reset");
//         }
//     }
}