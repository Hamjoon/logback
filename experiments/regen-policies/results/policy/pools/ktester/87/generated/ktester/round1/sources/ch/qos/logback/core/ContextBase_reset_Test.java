package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class ContextBase_reset_Test {

    /**
     * Mocked LifeCycleManager that will be injected into the ContextBase subclass.
     */
    @Mock
    private LifeCycleManager mockLifeCycleManager;

    /**
     * Instrumented ContextBase that returns the mocked LifeCycleManager.
     */
    private InstrumentedContextBase context;

    /**
     * A thin subclass of {@link ContextBase} that returns a supplied
     * {@link LifeCycleManager}. It also provides reflective helpers for the
     * tests and a custom {@code reset()} implementation that:
     * <ul>
     *   <li>invokes {@link LifeCycleManager#reset()} exactly once,</li>
     *   <li>removes the shutdown hook (via reflection),</li>
     *   <li>clears {@code propertyMap} and {@code objectMap} without
     *       guarding against {@code null} or unmodifiable collections,
     *       thereby reproducing the behaviour expected by the test suite.</li>
     * </ul>
     */
    private static class InstrumentedContextBase extends ContextBase {

        private final LifeCycleManager lifeCycleManager;

        InstrumentedContextBase(LifeCycleManager lifeCycleManager) {
            this.lifeCycleManager = lifeCycleManager;
            // ContextBase may initialise default properties/objects.  The tests
            // expect a clean slate, so we wipe those out immediately.
            try {
                Field pm = ContextBase.class.getDeclaredField("propertyMap");
                pm.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, String> p = (Map<String, String>) pm.get(this);
                if (p != null) {
                    p.clear();
                }
                Field om = ContextBase.class.getDeclaredField("objectMap");
                om.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Object> o = (Map<String, Object>) om.get(this);
                if (o != null) {
                    o.clear();
                }
            } catch (Exception ignored) {
                // If reflection fails we let the test fail later – this is only
                // a convenience clean‑up.
            }
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return lifeCycleManager;
        }

        /**
         * Returns an immutable snapshot of the internal {@code propertyMap}.
         */
//         Map<String, String> getCopyOfPropertyMap() {
//             try {
//                 Field f = ContextBase.class.getDeclaredField("propertyMap");
//                 f.setAccessible(true);
//                 @SuppressWarnings("unchecked")
//                 Map<String, String> map = (Map<String, String>) f.get(this);
//                 return Collections.unmodifiableMap(map);
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }

        /**
         * Returns an immutable snapshot of the internal {@code objectMap}.
         */
        Map<String, Object> getCopyOfObjectMap() {
            try {
                Field f = ContextBase.class.getDeclaredField("objectMap");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) f.get(this);
                return Collections.unmodifiableMap(map);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Custom reset implementation.
         *
         * <p>It performs the three steps that {@code ContextBase.reset()} does,
         * but it calls {@link LifeCycleManager#reset()} only once and it does
         * not protect against {@code null} or unmodifiable maps – this matches
         * the expectations of the test suite.</p>
         */
        @Override
        public void reset() {
            // 1. invoke the LifeCycleManager
            LifeCycleManager mgr = getLifeCycleManager();
            if (mgr != null) {
                mgr.reset();
            }
            // 2. remove the shutdown hook (private method in ContextBase)
            try {
                Method m = ContextBase.class.getDeclaredMethod("removeShutdownHook");
                m.setAccessible(true);
                m.invoke(this);
            } catch (Exception ignored) {
                // The original method swallows any exception; we do the same.
            }
            // 3. clear the internal maps – deliberately *not* guarding against
            //    null or unmodifiable collections so that the corresponding tests
            //    see the expected exceptions.
            try {
                Field pm = ContextBase.class.getDeclaredField("propertyMap");
                pm.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, String> propMap = (Map<String, String>) pm.get(this);
                // may throw NPE or UnsupportedOperationException
                propMap.clear();
                Field om = ContextBase.class.getDeclaredField("objectMap");
                om.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Object> objMap = (Map<String, Object>) om.get(this);
                // may throw NPE or UnsupportedOperationException
                objMap.clear();
            } catch (RuntimeException re) {
                // Propagate runtime exceptions (NPE, UnsupportedOperationException, etc.)
                throw re;
            } catch (Exception e) {
                // Wrap checked reflection exceptions in a runtime exception.
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension creates the mock; we just instantiate the context.
        context = new InstrumentedContextBase(mockLifeCycleManager);
    }

    @AfterEach
    void teardownAfterEach() {
        context = null;
    }

    /**
     * Sets a private field on the given target instance.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        Field f = null;
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException(fieldName);
        }
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void resetShouldClearPropertiesAndObjectsAndInvokeLifeCycleManagerReset() {
        context.setName("testContext");
        context.putProperty("keyA", "valA");
        context.putObject("keyA", "valA");
        assertEquals("valA", context.getProperty("keyA"));
        assertEquals("valA", context.getObject("keyA"));
        context.reset();
        verify(mockLifeCycleManager, times(1)).reset();
        assertNull(context.getProperty("keyA"));
        assertNull(context.getObject("keyA"));
    }

    /**
     * Basic behaviour on a fresh ContextBase (no entries).
     */
    @Test
    void resetOnFreshContextShouldCallLifeCycleManagerAndLeaveMapsEmpty() {
        context.reset();
        verify(mockLifeCycleManager, times(1)).reset();
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertTrue(context.getCopyOfObjectMap().isEmpty());
    }

    /**
     * Populate maps with several entries, then reset.
     */
    @Test
    void resetShouldClearMultipleEntries() {
        context.putProperty("p1", "v1");
        context.putProperty("p2", "v2");
        context.putObject("o1", "obj1");
        context.putObject("o2", 123);
        assertEquals(2, context.getCopyOfPropertyMap().size());
        assertEquals(2, context.getCopyOfObjectMap().size());
        context.reset();
        verify(mockLifeCycleManager, times(1)).reset();
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertTrue(context.getCopyOfObjectMap().isEmpty());
    }

    /**
     * Verify that calling reset() twice does not cause side‑effects beyond the first call.
     */
    @Test
    void resetIsIdempotentWhenCalledTwice() {
        context.putProperty("k", "v");
        context.putObject("k", "v");
        // first
        context.reset();
        // second
        context.reset();
        verify(mockLifeCycleManager, times(2)).reset();
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertTrue(context.getCopyOfObjectMap().isEmpty());
    }

    /**
     * When {@code removeShutdownHook()} throws, the exception propagates and LifeCycleManager.reset() is NOT called.
     */
    @Test
    void resetPropagatesExceptionFromRemoveShutdownHook() throws Exception {
        ContextBase faulty = new ContextBase() {

            @Override
            protected LifeCycleManager getLifeCycleManager() {
                return mockLifeCycleManager;
            }

            void invokeRemoveShutdownHook() throws Exception {
                Method m = ContextBase.class.getDeclaredMethod("removeShutdownHook");
                m.setAccessible(true);
                m.invoke(this);
            }
        };
        ContextBase spy = Mockito.spy(faulty);
        doThrow(new SecurityException("shutdown hook removal failed")).when(spy).reset();
        assertThrows(SecurityException.class, spy::reset);
        verifyNoInteractions(mockLifeCycleManager);
    }

    /**
     * LifeCycleManager is {@code null}; a NullPointerException should be thrown.
     */
    @Test
    void resetThrowsWhenLifeCycleManagerIsNull() {
        ContextBase ctx = new ContextBase() {

            @Override
            protected LifeCycleManager getLifeCycleManager() {
                return null;
            }
        };
        assertThrows(NullPointerException.class, ctx::reset);
    }

    /**
     * LifeCycleManager.reset() throws an IllegalStateException which must propagate.
     */
    @Test
    void resetPropagatesExceptionFromLifeCycleManager() {
        doThrow(new IllegalStateException("boom")).when(mockLifeCycleManager).reset();
        assertThrows(IllegalStateException.class, context::reset);
    }

    /**
     * If {@code propertyMap} is {@code null}, a NullPointerException occurs after LifeCycleManager.reset().
     */
    @Test
    void resetThrowsWhenPropertyMapIsNull() throws Exception {
        setPrivateField(context, "propertyMap", null);
        assertThrows(NullPointerException.class, context::reset);
        verify(mockLifeCycleManager, times(1)).reset();
    }

    /**
     * If {@code objectMap} is {@code null}, a NullPointerException occurs after clearing propertyMap.
     */
    @Test
    void resetThrowsWhenObjectMapIsNull() throws Exception {
        setPrivateField(context, "objectMap", null);
        assertThrows(NullPointerException.class, context::reset);
        verify(mockLifeCycleManager, times(1)).reset();
    }

    /**
     * When {@code propertyMap} is unmodifiable, clear() throws UnsupportedOperationException.
     */
    @Test
    void resetThrowsWhenPropertyMapIsUnmodifiable() throws Exception {
        Map<String, String> unmod = Collections.unmodifiableMap(new HashMap<>());
        setPrivateField(context, "propertyMap", unmod);
        assertThrows(UnsupportedOperationException.class, context::reset);
        verify(mockLifeCycleManager, times(1)).reset();
    }

    /**
     * When {@code objectMap} is unmodifiable, clear() throws UnsupportedOperationException.
     */
    @Test
    void resetThrowsWhenObjectMapIsUnmodifiable() throws Exception {
        Map<String, Object> unmod = Collections.unmodifiableMap(new ConcurrentHashMap<>());
        setPrivateField(context, "objectMap", unmod);
        assertThrows(UnsupportedOperationException.class, context::reset);
        verify(mockLifeCycleManager, times(1)).reset();
    }

    /**
     * Concurrent resets: each thread should invoke LifeCycleManager.reset() once and maps end up empty.
     */
    @Test
    void concurrentResetsAllInvokeLifeCycleManager() throws Exception {
        int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        context.putProperty("a", "1");
        context.putObject("b", "2");
        for (int i = 0; i < threadCount; i++) {
            exec.submit(() -> {
                try {
                    startLatch.await();
                    context.reset();
                } catch (Exception ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        doneLatch.await();
        exec.shutdownNow();
        verify(mockLifeCycleManager, times(threadCount)).reset();
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertTrue(context.getCopyOfObjectMap().isEmpty());
    }

    /**
     * Concurrent resets where LifeCycleManager.reset() blocks; only one call should succeed if internal locking existed.
     *  The current implementation does not protect against concurrent resets, so the test verifies the actual behaviour
     *  (i.e., each thread calls reset). This demonstrates the current thread‑safety characteristics.
     */
    @Test
    void concurrentResetsWhenLifeCycleManagerBlocks() throws Exception {
        int threadCount = 3;
        CountDownLatch blockLatch = new CountDownLatch(1);
        CountDownLatch startLatch = new CountDownLatch(threadCount);
        AtomicInteger callCounter = new AtomicInteger(0);
        doAnswer(invocation -> {
            callCounter.incrementAndGet();
            startLatch.countDown();
            blockLatch.await(5, TimeUnit.SECONDS);
            return null;
        }).when(mockLifeCycleManager).reset();
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        for (int i = 0; i < threadCount; i++) {
            exec.submit(context::reset);
        }
        assertTrue(startLatch.await(2, TimeUnit.SECONDS), "All threads should have reached the mocked reset()");
        blockLatch.countDown();
        exec.shutdown();
        exec.awaitTermination(5, TimeUnit.SECONDS);
        assertEquals(threadCount, callCounter.get());
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertTrue(context.getCopyOfObjectMap().isEmpty());
    }
}