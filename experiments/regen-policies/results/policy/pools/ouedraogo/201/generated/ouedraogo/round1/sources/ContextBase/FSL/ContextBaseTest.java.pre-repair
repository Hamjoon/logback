package ch.qos.logback.core;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextBaseTest {

    /** ------------------------------------------------------------
     *  Basic getters / setters and property handling
     *  ------------------------------------------------------------ */
    @Test
    public void testDefaultStatusManagerAndSetter() {
        ContextBase ctx = new ContextBase();
        // default should be a BasicStatusManager (concrete class in the same package)
        assertNotNull("Default StatusManager must not be null", ctx.getStatusManager());
        assertEquals("Default StatusManager class name", "ch.qos.logback.core.BasicStatusManager",
                ctx.getStatusManager().getClass().getName());

        // setting a custom (real) StatusManager works
        StatusManager custom = new BasicStatusManager();
        ctx.setStatusManager(custom);
        assertSame("Custom StatusManager should be stored", custom, ctx.getStatusManager());

        // null is illegal
        try {
            ctx.setStatusManager(null);
            fail("Setting null StatusManager must throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testPropertyMapCopyIsIndependent() {
        ContextBase ctx = new ContextBase();
        ctx.putProperty("key1", "value1");
        ctx.putProperty("key2", "value2");

        Map<String, String> copy = ctx.getCopyOfPropertyMap();
        assertEquals(2, copy.size());
        assertEquals("value1", copy.get("key1"));

        // modify copy – original must stay unchanged
        copy.put("key3", "value3");
        assertNull("Original map must not contain newly added key", ctx.getProperty("key3"));
        assertEquals(2, ctx.getCopyOfPropertyMap().size());
    }

    @Test
    public void testPutAndGetPropertyIncludingHostname() {
        ContextBase ctx = new ContextBase();

        // ordinary property
        ctx.putProperty("myProp", "myVal");
        assertEquals("myVal", ctx.getProperty("myProp"));

        // hostname handling – first call triggers lazy lookup
        String hostname = ctx.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull("Hostname must be resolved", hostname);
        // second call must return the same cached value
        assertEquals(hostname, ctx.getProperty(CoreConstants.HOSTNAME_KEY));

        // explicit hostname set via putProperty (case‑insensitive)
        ctx.putProperty(CoreConstants.HOSTNAME_KEY, "myHost");
        assertEquals("myHost", ctx.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void testAddSubstitutionPropertyTrimsAndIgnoresNulls() {
        ContextBase ctx = new ContextBase();
        ctx.addSubstitutionProperty("trimKey", "  spaced  ");
        assertEquals("spaced", ctx.getProperty("trimKey"));

        ctx.addSubstitutionProperty(null, "value");
        ctx.addSubstitutionProperty("key", null);
        // neither should have been added
        assertNull(ctx.getProperty(null));
        assertNull(ctx.getProperty("key"));
    }

    @Test
    public void testContextNameSpecialProperty() {
        ContextBase ctx = new ContextBase();
        ctx.setName("myContext");
        assertEquals("myContext", ctx.getProperty(CoreConstants.CONTEXT_NAME_KEY));
        assertEquals("myContext", ctx.getName());
        assertEquals("myContext", ctx.toString());
    }

    @Test
    public void testSetNameIdempotentAndIllegalState() {
        ContextBase ctx = new ContextBase();

        // first set – allowed
        ctx.setName("first");
        assertEquals("first", ctx.getName());

        // same name again – no exception
        ctx.setName("first");
        assertEquals("first", ctx.getName());

        // different name – illegal state
        try {
            ctx.setName("second");
            fail("Changing name after it has been set must throw IllegalStateException");
        } catch (IllegalStateException ignored) {
        }

        // reset name to default and set a new one (simulating default context)
        ctx = new ContextBase(); // new instance, name == null
        ctx.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        ctx.setName("newName"); // allowed because previous name was default
        assertEquals("newName", ctx.getName());
    }

    /** ------------------------------------------------------------
     *  Object map handling
     *  ------------------------------------------------------------ */
    @Test
    public void testObjectMapPutGetRemove() {
        ContextBase ctx = new ContextBase();
        Object value = new Object();
        ctx.putObject("objKey", value);
        assertSame(value, ctx.getObject("objKey"));

        ctx.removeObject("objKey");
        assertNull(ctx.getObject("objKey"));
    }

    @Test
    public void testInitCollisionMapsPresence() {
        ContextBase ctx = new ContextBase();
        assertTrue("FA_FILENAME_COLLISION_MAP must be present",
                ctx.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP) instanceof Map);
        assertTrue("RFA_FILENAME_PATTERN_COLLISION_MAP must be present",
                ctx.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP) instanceof Map);
    }

    /** ------------------------------------------------------------
     *  Life‑cycle handling
     *  ------------------------------------------------------------ */
    @Test
    public void testStartStopAndIsStarted() {
        ContextBase ctx = new ContextBase();
        assertFalse(ctx.isStarted());

        ctx.start();
        assertTrue(ctx.isStarted());

        ctx.stop();
        assertFalse(ctx.isStarted());
    }

    @Test
    public void testExecutorServicesLifecycle() throws Exception {
        ContextBase ctx = new ContextBase();

        ExecutorService exec1 = ctx.getExecutorService();
        ExecutorService exec2 = ctx.getExecutorService();
        assertSame("ExecutorService must be cached", exec1, exec2);

        ExecutorService alt1 = ctx.getAlternateExecutorService();
        ExecutorService alt2 = ctx.getAlternateExecutorService();
        assertSame("Alternate ExecutorService must be cached", alt1, alt2);
        assertNotSame("Alternate and main executor must be different", exec1, alt1);

        ScheduledExecutorService sched1 = ctx.getScheduledExecutorService();
        ScheduledExecutorService sched2 = ctx.getScheduledExecutorService();
        assertSame("ScheduledExecutorService must be cached", sched1, sched2);

        // after stop the cached services are shutdown and cleared – new instances should be created
        ctx.stop();

        ExecutorService execAfterStop = ctx.getExecutorService();
        assertNotSame("ExecutorService after stop must be a new instance", exec1, execAfterStop);

        ScheduledExecutorService schedAfterStop = ctx.getScheduledExecutorService();
        assertNotSame("ScheduledExecutorService after stop must be a new instance", sched1, schedAfterStop);
    }

    @Test
    public void testAddAndFireConfigurationEventListener() {
        ContextBase ctx = new ContextBase();
        List<ConfigurationEvent> received = new ArrayList<>();

        ConfigurationEventListener listener = new ConfigurationEventListener() {
            @Override
            public void listen(ConfigurationEvent configurationEvent) {
                received.add(configurationEvent);
            }
        };

        ctx.addConfigurationEventListener(listener);
        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(this);
        ctx.fireConfigurationEvent(ev);

        assertEquals(1, received.size());
        assertSame(ev, received.get(0));
    }

    /** ------------------------------------------------------------
     *  Scheduled futures handling
     *  ------------------------------------------------------------ */
    @Test
    public void testAddScheduledFutureAndCopy() throws Exception {
        ContextBase ctx = new ContextBase();
        ScheduledExecutorService ses = ctx.getScheduledExecutorService();

        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);
        ctx.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = ctx.getCopyOfScheduledFutures();
        assertEquals(1, copy.size());
        assertSame(future, copy.get(0));

        // ensure returned list is a copy – modifying it does not affect internal list
        copy.clear();
        assertEquals(1, ctx.getCopyOfScheduledFutures().size());
    }

    /** ------------------------------------------------------------
     *  Configuration lock
     *  ------------------------------------------------------------ */
    @Test
    public void testConfigurationLockIsReentrant() {
        ContextBase ctx = new ContextBase();
        ReentrantLock lock = ctx.getConfigurationLock();
        assertNotNull(lock);
        assertTrue(lock.isFair() == false); // default is non‑fair; we just check it's a ReentrantLock

        // lock / unlock sequence should work
        lock.lock();
        try {
            assertTrue(lock.isHeldByCurrentThread());
        } finally {
            lock.unlock();
        }
    }

    /** ------------------------------------------------------------
     *  Birth time
     *  ------------------------------------------------------------ */
    @Test
    public void testBirthTimeIsSetAtConstruction() {
        long before = System.currentTimeMillis();
        ContextBase ctx = new ContextBase();
        long after = System.currentTimeMillis();

        long birth = ctx.getBirthTime();
        assertTrue("Birth time must be between construction timestamps", birth >= before && birth <= after);
    }

    /** ------------------------------------------------------------
     *  SequenceNumberGenerator getter / setter
     *  ------------------------------------------------------------ */
    @Test
    public void testSequenceNumberGeneratorSetAndGet() {
        ContextBase ctx = new ContextBase();

        // simple implementation for testing
        class SimpleSeqGen implements SequenceNumberGenerator {
            private long counter = 0;
            @Override public long nextSequenceNumber() { return ++counter; }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return ctx; }
        }

        SimpleSeqGen gen = new SimpleSeqGen();
        ctx.setSequenceNumberGenerator(gen);
        assertSame(gen, ctx.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
        assertEquals(2L, gen.nextSequenceNumber());
    }

    /** ------------------------------------------------------------
     *  Reset clears maps and removes shutdown hook
     *  ------------------------------------------------------------ */
    @Test
    public void testResetClearsStateAndRemovesShutdownHook() {
        ContextBase ctx = new ContextBase();

        // put some data
        ctx.putProperty("p", "v");
        ctx.putObject("obj", new Object());

        // install a dummy shutdown hook
        Thread hook = new Thread(() -> {});
        ctx.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, hook);
        assertSame(hook, ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // invoke reset
        ctx.reset();

        // property and object maps must be empty
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
        assertNull(ctx.getObject("obj"));
        // shutdown hook must be removed
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // status manager should have received two InfoStatus entries about hook removal
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        boolean foundInfo = statuses.stream()
                .anyMatch(s -> s instanceof InfoStatus && ((InfoStatus) s).getMessage().contains("Removing shutdownHook"));
        assertTrue("InfoStatus about shutdownHook removal should be present", foundInfo);
    }

    /** ------------------------------------------------------------
     *  Additional sanity checks
     *  ------------------------------------------------------------ */
    @Test
    public void testToStringReflectsName() {
        ContextBase ctx = new ContextBase();
        ctx.setName("testCtx");
        assertEquals("testCtx", ctx.toString());
    }
}
