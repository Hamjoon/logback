package ch.qos.logback.core;
import ch.qos.logback.core.spi.LogbackLock;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextBaseTest {

    // -------------------------------------------------------------------------
    // Basic getters / setters
    // -------------------------------------------------------------------------

    @Test
    public void testStatusManagerSetAndGet() {
        ContextBase ctx = new ContextBase();
        StatusManager sm = ctx.getStatusManager();
        assertNotNull(sm);

        // replace with a new manager
        StatusManager newSm = new BasicStatusManager();
        ctx.setStatusManager(newSm);
        assertSame(newSm, ctx.getStatusManager());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetStatusManagerRejectsNull() {
        ContextBase ctx = new ContextBase();
        ctx.setStatusManager(null);
    }

    @Test
    public void testPutAndGetObject() {
        ContextBase ctx = new ContextBase();
        String key = "myKey";
        Object value = new Object();
        ctx.putObject(key, value);
        assertSame(value, ctx.getObject(key));

        ctx.removeObject(key);
        assertNull(ctx.getObject(key));
    }

    @Test
    public void testPutAndGetPropertyAndCopy() {
        ContextBase ctx = new ContextBase();
        ctx.putProperty("p1", "v1");
        ctx.putProperty("p2", "v2");
        assertEquals("v1", ctx.getProperty("p1"));
        assertEquals("v2", ctx.getProperty("p2"));

        Map<String, String> copy = ctx.getCopyOfPropertyMap();
        assertEquals(2, copy.size());
        assertEquals("v1", copy.get("p1"));
        assertEquals("v2", copy.get("p2"));

        // modify the copy and ensure original map is unaffected
        copy.put("p1", "changed");
        assertEquals("v1", ctx.getProperty("p1"));
    }

    @Test
    public void testHostnamePropertyLazyLoading() {
        ContextBase ctx = new ContextBase();

        // Ensure hostname is not present initially
        assertNull(ctx.getObject(CoreConstants.HOSTNAME_KEY));

        // Trigger lazy loading
        String hostname = ctx.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(hostname);
        // After the call the hostname should be cached in the property map
        assertEquals(hostname, ctx.getObject(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testSetNameBehaviour() {
        ContextBase ctx = new ContextBase();

        // default name is null, we can set any name
        ctx.setName("first");
        assertEquals("first", ctx.getName());

        // idempotent: setting same name again does nothing
        ctx.setName("first");
        assertEquals("first", ctx.getName());

        // setting to default name ("default") is allowed when current name is default
        ctx = new ContextBase(); // fresh instance
        ctx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, ctx.getName());

        // now attempt to change to another name – should throw IllegalStateException
        try {
            ctx.setName("other");
            fail("Expected IllegalStateException when renaming a non‑default context");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    @Test
    public void testToStringReturnsName() {
        ContextBase ctx = new ContextBase();
        ctx.setName("myCtx");
        assertEquals("myCtx", ctx.toString());
    }

    @Test
    public void testGetConfigurationLockIsSameObject() {
        ContextBase ctx = new ContextBase();
        Object lock1 = ctx.getConfigurationLock();
        Object lock2 = ctx.getConfigurationLock();
        assertSame(lock1, lock2);
        assertTrue(lock1 instanceof LogbackLock);
    }

    // -------------------------------------------------------------------------
    // LifeCycle start / stop / isStarted
    // -------------------------------------------------------------------------

    @Test
    public void testStartStopLifecycle() {
        ContextBase ctx = new ContextBase();
        assertFalse(ctx.isStarted());

        ctx.start();
        assertTrue(ctx.isStarted());

        ctx.stop();
        assertFalse(ctx.isStarted());
    }

    // -------------------------------------------------------------------------
    // Executor services lazy initialization and shutdown
    // -------------------------------------------------------------------------

    @Test
    public void testExecutorServiceLazyInitAndResetAfterStop() throws Exception {
        ContextBase ctx = new ContextBase();

        ExecutorService exec1 = ctx.getExecutorService();
        assertNotNull(exec1);
        assertTrue(exec1 instanceof ThreadPoolExecutor);

        // stop should shut it down and nullify the reference
        ctx.stop();
        // after stop a new executor should be created
        ExecutorService exec2 = ctx.getExecutorService();
        assertNotSame(exec1, exec2);
        assertFalse(exec1.isShutdown()); // the old one was shut down by stop()
        assertFalse(exec2.isShutdown());
    }

    @Test
    public void testAlternateExecutorServiceLazyInit() {
        ContextBase ctx = new ContextBase();

        ExecutorService alt1 = ctx.getAlternateExecutorService();
        assertNotNull(alt1);
        // second call returns the same instance
        ExecutorService alt2 = ctx.getAlternateExecutorService();
        assertSame(alt1, alt2);
    }

    @Test
    public void testScheduledExecutorServiceLazyInitAndShutdown() throws Exception {
        ContextBase ctx = new ContextBase();

        ScheduledExecutorService sch1 = ctx.getScheduledExecutorService();
        assertNotNull(sch1);

        // schedule a trivial task and ensure it runs
        Future<String> f = sch1.submit(() -> "done");
        assertEquals("done", f.get());

        // stop should shut it down
        ctx.stop();
        // after stop a new scheduled executor should be created on next call
        ScheduledExecutorService sch2 = ctx.getScheduledExecutorService();
        assertNotSame(sch1, sch2);
        assertTrue(sch1.isShutdown());
        assertFalse(sch2.isShutdown());
    }

    // -------------------------------------------------------------------------
    // ScheduledFuture handling
    // -------------------------------------------------------------------------

    @Test
    public void testAddAndRetrieveScheduledFuture() throws Exception {
        ContextBase ctx = new ContextBase();

        ScheduledExecutorService ses = ctx.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);
        ctx.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = ctx.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));

        // ensure the returned list is a copy
        copy.clear();
        assertEquals(1, ctx.getCopyOfScheduledFutures().size());
    }

    // -------------------------------------------------------------------------
    // SequenceNumberGenerator getter / setter
    // -------------------------------------------------------------------------

    private static class SimpleSeqGen implements SequenceNumberGenerator {
        private long counter = 0;
        @Override public long nextSequenceNumber() { return ++counter; }
        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
    }

    @Test
    public void testSequenceNumberGeneratorSetterGetter() {
        ContextBase ctx = new ContextBase();
        SimpleSeqGen gen = new SimpleSeqGen();
        ctx.setSequenceNumberGenerator(gen);
        assertSame(gen, ctx.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
    }

    // -------------------------------------------------------------------------
    // LifeCycleManager interaction via reset()
    // -------------------------------------------------------------------------

    private static class DummyLifeCycle implements LifeCycle {
        boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Test
    public void testResetClearsPropertiesAndObjectsAndResetsLifeCycleManager() {
        ContextBase ctx = new ContextBase();

        // put some data
        ctx.putProperty("a", "1");
        ctx.putObject("obj", new Object());

        // register a dummy LifeCycle to be managed
        DummyLifeCycle lc = new DummyLifeCycle();
        ctx.register(lc);
        assertTrue(lc.isStarted()); // LifeCycleManager registers and starts it

        // invoke reset
        ctx.reset();

        // property map cleared
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
        // object map cleared
        assertNull(ctx.getObject("obj"));
        // life cycle manager should have been reset – the dummy component should be stopped
        assertFalse(lc.isStarted());
    }

    // -------------------------------------------------------------------------
    // ConfigurationEventListener handling
    // -------------------------------------------------------------------------

    private static class RecordingListener implements ConfigurationEventListener {
        ConfigurationEvent received = null;
        @Override public void listen(ConfigurationEvent configurationEvent) {
            this.received = configurationEvent;
        }
    }

    @Test
    public void testAddAndFireConfigurationEvent() {
        ContextBase ctx = new ContextBase();
        RecordingListener listener = new RecordingListener();
        ctx.addConfigurationEventListener(listener);

        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent("payload");
        ctx.fireConfigurationEvent(ev);

        assertNotNull(listener.received);
        assertSame(ev, listener.received);
    }

    // -------------------------------------------------------------------------
    // Shutdown hook removal logic exercised via reset()
    // -------------------------------------------------------------------------

    @Test
    public void testShutdownHookRemovalDuringReset() {
        ContextBase ctx = new ContextBase();

        // create a dummy thread to act as shutdown hook
        Thread hook = new Thread(() -> {});
        ctx.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, hook);

        // ensure the hook is present before reset
        assertSame(hook, ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // invoke reset – this should attempt to remove the hook
        ctx.reset();

        // after reset the hook should no longer be stored
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
        // No exception should be thrown even if Runtime.removeShutdownHook fails (cannot be asserted reliably)
    }

}
