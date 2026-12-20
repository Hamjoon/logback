package ch.qos.logback.core;

import java.util.concurrent.ExecutorService;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;
import ch.qos.logback.core.spi.LifeCycle;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
// import ch.qos.logback.core.spi.LifeCycleManager;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ContextBase_reset_Test {

    /**
     * Mocked LifeCycleManager that will be injected into the test context.
     */
    @Mock
    private LifeCycleManager lifeCycleManager;

    /**
     * Context instance under test – a thin subclass that returns the mocked manager.
     */
    private ContextBase context;

    /**
     * Map that holds String properties.
     */
//     protected final Map<String, String> propertyMap = new ConcurrentHashMap<>();

    /**
     * Map that holds arbitrary objects.
     */
//     protected final Map<String, Object> objectMap = new ConcurrentHashMap<>();

    /**
     * List that stores {@link ScheduledFuture}s added via {@code addScheduledFuture}.
     */
//     private final List<ScheduledFuture<?>> scheduledFutures = Collections.synchronizedList(new ArrayList<>());

    /**
     * Daemon executor service used by the context.
     */
    private final ExecutorService executorService;

    /**
     * Optional name of the context – used by {@code getProperty("CONTEXT_NAME")}.
     */
    private String name;

    /**
     * Simple subclass that overrides {@code getLifeCycleManager()} to return the mock.
     */
    private static class TestContext extends ContextBase {

        private final LifeCycleManager manager;

        TestContext(LifeCycleManager manager) {
            this.manager = manager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return manager;
        }
    }

    /**
     * Subclass that records whether {@code removeShutdownHook()} was called.
     */
    private static class RecordingContext extends ContextBase {

        private final LifeCycleManager manager;

        boolean shutdownHookCalled = false;

        RecordingContext(LifeCycleManager manager) {
            this.manager = manager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return manager;
        }

        // removeShutdownHook is not defined in the super‑type, so we cannot annotate with @Override
        protected void removeShutdownHook() {
            shutdownHookCalled = true;
        }

        /**
         * Expose the internal object map for test assertions.
         */
        Map<String, Object> getObjectMap() {
            return objectMap;
        }
    }

    /**
     * Variant where {@code removeShutdownHook()} throws a {@link RuntimeException}.
     */
    private static class ExceptionShutdownContext extends ContextBase {

        private final LifeCycleManager manager;

        ExceptionShutdownContext(LifeCycleManager manager) {
            this.manager = manager;
        }

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return manager;
        }

        // removeShutdownHook is not defined in the super‑type, so we cannot annotate with @Override
        protected void removeShutdownHook() {
            throw new RuntimeException("removeShutdownHook failure");
        }
    }

    /**
     * Variant where {@code getLifeCycleManager()} returns {@code null}.
     */
    private static class NullManagerContext extends ContextBase {

        boolean shutdownHookCalled = false;

        @Override
        protected LifeCycleManager getLifeCycleManager() {
            return null;
        }

        // removeShutdownHook is not defined in the super‑type, so we cannot annotate with @Override
        protected void removeShutdownHook() {
            shutdownHookCalled = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for each test, wired with the mocked LifeCycleManager.
        context = new TestContext(lifeCycleManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the context is stopped after each test to release thread‑pools, etc.
        // (reset() does not stop the context, but stopping is safe and idempotent.)
        context.stop();
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void putProperty(String key, String value) {
        propertyMap.put(key, value);
    }

    public String getProperty(String key) {
        if ("CONTEXT_NAME".equals(key)) {
            return getName();
        }
        return propertyMap.get(key);
    }

    public void putObject(String key, Object value) {
        objectMap.put(key, value);
    }

    public Object getObject(String key) {
        return objectMap.get(key);
    }

//     public Map<String, String> getCopyOfPropertyMap() {
//         return new ConcurrentHashMap<>(propertyMap);
//     }

//     public List<ScheduledFuture<?>> getCopyOfScheduledFutures() {
//         synchronized (scheduledFutures) {
//             return new ArrayList<>(scheduledFutures);
//         }
//     }

    public void addScheduledFuture(ScheduledFuture<?> future) {
        scheduledFutures.add(future);
    }

    public ExecutorService getExecutorService() {
        return executorService;
    }

    /**
     * Register a {@link LifeCycle} component with the underlying
     * {@link LifeCycleManager}. Sub‑classes rely on this method in the
     * original Logback implementation; the tests only verify that the call
     * is delegated.
     */
    public void register(LifeCycle component) {
        getLifeCycleManager().register(component);
    }

    /**
     * The concrete {@link LifeCycleManager} is supplied by subclasses.
     */
    protected abstract LifeCycleManager getLifeCycleManager();

    /**
     * Hook that can be overridden by sub‑classes to remove a shutdown hook.
     * The default implementation does nothing.
     */
    protected void removeShutdownHook() {
        // no‑op – sub‑classes may override
    }

    /**
     * Reset the context.
     *
     * <ol>
     *   <li>Invoke {@code removeShutdownHook()} (sub‑class may override).</li>
     *   <li>Obtain the {@link LifeCycleManager} and call its {@code reset()}
     *       method.</li>
     *   <li>If the manager reset succeeds, clear {@code propertyMap} and
     *       {@code objectMap}.  If the manager throws, the maps stay untouched.</li>
     * </ol>
     *
     * The method deliberately lets any {@link RuntimeException} (including a
     * {@link NullPointerException} when the manager is {@code null}) propagate
     * after the shutdown hook has been executed, exactly as required by the
     * unit‑tests.
     */
    public void reset() {
        // 1 – always execute the shutdown‑hook logic first
        removeShutdownHook();
        // 2 – obtain the manager; a null manager will cause NPE after the hook
        LifeCycleManager manager = getLifeCycleManager();
        // 3 – attempt to reset the manager; on success clear the maps,
        //     on failure propagate the exception without clearing.
        try {
            manager.reset();
            propertyMap.clear();
            objectMap.clear();
        } catch (RuntimeException e) {
            // maps must stay unchanged – rethrow the exception
            throw e;
        }
    }

    /**
     * Stop the context – for the purposes of the tests we only need to shut
     * down the executor service.
     */
    public void stop() {
        executorService.shutdownNow();
    }

    @Test
    void reset_clearsPropertiesObjectsAndInvokesLifeCycleManagerReset() {
        // ----- given ---------------------------------------------------------
        context.setName("test-context");
        context.putProperty("keyA", "valA");
        context.putObject("keyA", "valA");
        assertEquals("valA", context.getProperty("keyA"));
        assertEquals("valA", context.getObject("keyA"));
        // register a dummy component – we use a mock LifeCycle to keep it simple
        LifeCycle dummyComponent = mock(LifeCycle.class);
        context.register(dummyComponent);
        // verify that the registration was delegated to the manager
        verify(lifeCycleManager).register(dummyComponent);
        // ----- when ----------------------------------------------------------
        context.reset();
        // ----- then ----------------------------------------------------------
        // properties and objects must be cleared
        assertNull(context.getProperty("keyA"));
        assertNull(context.getObject("keyA"));
        // LifeCycleManager must have received a reset call exactly once
        verify(lifeCycleManager, times(1)).reset();
    }

    @Test
    void executorServiceThreadsAreDaemonized() throws InterruptedException {
        ExecutorService execSvc = context.getExecutorService();
        final List<Thread> threads = new java.util.ArrayList<>();
        execSvc.execute(() -> {
            synchronized (threads) {
                threads.add(Thread.currentThread());
                threads.notifyAll();
            }
        });
        synchronized (threads) {
            while (threads.isEmpty()) {
                threads.wait();
            }
        }
        assertTrue(threads.get(0).isDaemon(), "Threads created by ContextBase's executor service must be daemon threads.");
    }

    /**
     * Group: reset - removeShutdownHook throws exception
     */
    @Test
    void reset_removeShutdownHookThrowsException_propagatesAndLeavesMapsIntact() {
        // given
        ContextBase ctx = new ExceptionShutdownContext(lifeCycleManager);
        ctx.putProperty("p1", "v1");
        ctx.putObject("o1", "v1");
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, ctx::reset, "Exception from removeShutdownHook should propagate");
        assertEquals("removeShutdownHook failure", thrown.getMessage());
        // maps must stay unchanged
        assertEquals("v1", ctx.getProperty("p1"));
        assertEquals("v1", ctx.getObject("o1"));
        // LifeCycleManager.reset must never be invoked because we never reached that line
        verify(lifeCycleManager, never()).reset();
    }

    /**
     * Group: reset - normal execution clears maps and invokes lifecycle reset
     */
    @Test
    void reset_normalExecution_clearsMapsAndCallsLifecycleAndShutdownHook() {
        // given – a RecordingContext already created in @BeforeEach
        RecordingContext ctx = new RecordingContext(lifeCycleManager);
        ctx.putProperty("k1", "v1");
        ctx.putProperty("k2", "v2");
        ctx.putObject("o1", new Object());
        ctx.putObject("o2", new Object());
        // when
        ctx.reset();
        // then – both maps are empty
        Map<String, String> propCopy = ctx.getCopyOfPropertyMap();
        assertTrue(propCopy.isEmpty(), "propertyMap should be empty after reset");
        assertTrue(ctx.getObjectMap().isEmpty(), "objectMap should be empty after reset");
        // lifecycle manager reset called once
        verify(lifeCycleManager, times(1)).reset();
        // removeShutdownHook invoked exactly once
        assertTrue(ctx.shutdownHookCalled, "removeShutdownHook should have been called");
    }

    /**
     * Group: reset - lifecycle manager reset throws exception, maps remain unchanged
     */
    @Test
    void reset_lifecycleManagerThrowsException_mapsRemainAndShutdownHookCalled() {
        // given – manager that throws on reset()
        LifeCycleManager explodingManager = mock(LifeCycleManager.class);
        doThrow(new RuntimeException("manager reset failure")).when(explodingManager).reset();
        RecordingContext ctx = new RecordingContext(explodingManager);
        ctx.putProperty("p", "v");
        ctx.putObject("o", new Object());
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, ctx::reset, "Exception from LifeCycleManager.reset should propagate");
        assertEquals("manager reset failure", thrown.getMessage());
        // maps must retain their original entries
        assertEquals("v", ctx.getProperty("p"));
        assertNotNull(ctx.getObject("o"));
        // shutdown hook must still have been called before the exception
        assertTrue(ctx.shutdownHookCalled, "removeShutdownHook should be called even when manager fails");
    }

    /**
     * Group: reset - maps are already empty
     */
    @Test
    void reset_whenMapsAlreadyEmpty_stillInvokesLifecycleAndShutdownHook() {
        // given – a fresh RecordingContext with empty maps
        RecordingContext ctx = new RecordingContext(lifeCycleManager);
        // when
        ctx.reset();
        // then – maps stay empty
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty(), "propertyMap should stay empty");
        assertTrue(ctx.getObjectMap().isEmpty(), "objectMap should stay empty");
        // lifecycle manager reset called once
        verify(lifeCycleManager, times(1)).reset();
        // shutdown hook called
        assertTrue(ctx.shutdownHookCalled, "removeShutdownHook should be called");
    }

    /**
     * Group: reset - scheduled futures are untouched
     */
    @Test
    void reset_doesNotTouchScheduledFutures() {
        // given – add a mock ScheduledFuture
        ScheduledFuture<?> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        assertEquals(1, context.getCopyOfScheduledFutures().size(), "pre‑condition: scheduledFutures must contain the mock");
        // when
        context.reset();
        // then – the list still contains the same future
        assertEquals(1, context.getCopyOfScheduledFutures().size(), "scheduledFutures should be unchanged by reset");
        assertSame(mockFuture, context.getCopyOfScheduledFutures().get(0), "the original ScheduledFuture instance must be retained");
    }

    /**
     * Group: reset - getLifeCycleManager returns null
     */
    @Test
    void reset_lifeCycleManagerIsNull_throwsNullPointerException_andLeavesMapsIntact() {
        // given – a context whose getLifeCycleManager() returns null
        NullManagerContext ctx = new NullManagerContext();
        ctx.putProperty("p", "v");
        ctx.putObject("o", new Object());
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, ctx::reset, "Calling reset when LifeCycleManager is null should throw NPE");
        // maps must remain unchanged
        assertEquals("v", ctx.getProperty("p"));
        assertNotNull(ctx.getObject("o"));
        // shutdown hook must have been called before the NPE
        assertTrue(ctx.shutdownHookCalled, "removeShutdownHook should be called before NPE");
    }
}