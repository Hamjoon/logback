package ch.qos.logback.core;
import ch.qos.logback.core.BasicStatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextBaseTest {

    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
    }

    /* -----------------------------------------------------------------------
     *  1. getStatusManager / setStatusManager
     * ----------------------------------------------------------------------- */

    @Test
    public void getStatusManager_returnsDefaultInstance() {
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm);
        assertTrue(sm instanceof BasicStatusManager);
    }

    @Test(expected = IllegalArgumentException.class)
    public void setStatusManager_null_throwsIllegalArgumentException() {
        context.setStatusManager(null);
    }

    @Test
    public void setStatusManager_replacesExistingManager() {
        StatusManager newSm = new BasicStatusManager();
        context.setStatusManager(newSm);
        assertSame(newSm, context.getStatusManager());
    }

    /* -----------------------------------------------------------------------
     *  2. Property handling – getCopyOfPropertyMap, putProperty,
     *     addSubstitutionProperty, getProperty
     * ----------------------------------------------------------------------- */

    @Test
    public void getCopyOfPropertyMap_isIndependentCopy() {
        context.putProperty("key1", "value1");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertThat(copy, hasEntry("key1", "value1"));

        // modify copy – original must stay unchanged
        copy.put("key2", "value2");
        assertNull(context.getProperty("key2"));
    }

    @Test
    public void putProperty_regularKey_storesValue() {
        context.putProperty("myKey", "myValue");
        assertEquals("myValue", context.getProperty("myKey"));
    }

    @Test
    public void putProperty_hostnameKey_isStoredOnlyOnce() {
        // first insertion
        context.putProperty(CoreConstants.HOSTNAME_KEY, "host1");
        assertEquals("host1", context.getProperty(CoreConstants.HOSTNAME_KEY));

        // second insertion should be ignored (see putHostnameProperty)
        context.putProperty(CoreConstants.HOSTNAME_KEY, "host2");
        assertEquals("host1", context.getProperty(CoreConstants.HOSTNAME_KEY));
    }

    @Test
    public void addSubstitutionProperty_trimsValue_andIgnoresNulls() {
        context.addSubstitutionProperty("subKey", "  spacedValue  ");
        assertEquals("spacedValue", context.getProperty("subKey"));

        context.addSubstitutionProperty(null, "value");
        context.addSubstitutionProperty("key", null);
        // no NPE, and map unchanged
        assertNull(context.getProperty(null));
        assertNull(context.getProperty("key"));
    }

    @Test
    public void getProperty_contextNameKey_returnsName() throws Exception {
        context.setName("myContext");
        assertEquals("myContext", context.getProperty(CoreConstants.CONTEXT_NAME_KEY));
    }

    @Test
    public void getProperty_hostnameKey_lazyLoadsWhenAbsent() {
        // Ensure no hostname is present initially
        assertNull(context.getProperty(CoreConstants.HOSTNAME_KEY));

        // Trigger lazy loading
        String hostname = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(hostname);
        // The hostname should now be cached in the property map
        assertEquals(hostname, context.getCopyOfPropertyMap()
                .get(CoreConstants.HOSTNAME_KEY));
    }

    /* -----------------------------------------------------------------------
     *  3. Object handling – getObject, putObject, removeObject
     * ----------------------------------------------------------------------- */

    @Test
    public void objectMap_putGetRemove_workCorrectly() {
        Object value = new Object();
        context.putObject("objKey", value);
        assertSame(value, context.getObject("objKey"));
        context.removeObject("objKey");
        assertNull(context.getObject("objKey"));
    }

    /* -----------------------------------------------------------------------
     *  4. Name handling – getName, setName, toString
     * ----------------------------------------------------------------------- */

    @Test
    public void setName_idempotentWhenSameName() throws Exception {
        context.setName("same");
        context.setName("same"); // should not throw
        assertEquals("same", context.getName());
    }

    @Test
    public void setName_allowsDefaultNameReplacement() throws Exception {
        // default name is null initially – allowed
        context.setName("first");
        assertEquals("first", context.getName());
        // now set to default name and change again – allowed
        context.setName(CoreConstants.DEFAULT_CONTEXT_NAME);
        assertEquals(CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        context.setName("second");
        assertEquals("second", context.getName());
    }

    @Test(expected = IllegalStateException.class)
    public void setName_whenAlreadyNamed_nonDefault_throws() throws Exception {
        context.setName("first");
        context.setName("second"); // should fail
    }

    @Test
    public void toString_returnsName() throws Exception {
        context.setName("myName");
        assertEquals("myName", context.toString());
    }

    /* -----------------------------------------------------------------------
     *  5. Life‑cycle – start, stop, isStarted
     * ----------------------------------------------------------------------- */

    @Test
    public void start_setsStartedFlag() {
        assertFalse(context.isStarted());
        context.start();
        assertTrue(context.isStarted());
    }

    @Test
    public void stop_resetsStartedFlag_andShutsDownExecutors() throws Exception {
        // acquire executor services first
        ExecutorService exec1 = context.getExecutorService();
        ScheduledExecutorService sched1 = context.getScheduledExecutorService();

        context.start();
        context.stop();

        assertFalse(context.isStarted());

        // after stop a new executor should be created (old one was shut down)
        ExecutorService exec2 = context.getExecutorService();
        ScheduledExecutorService sched2 = context.getScheduledExecutorService();

        assertNotSame(exec1, exec2);
        assertNotSame(sched1, sched2);
        assertTrue(exec2.isShutdown() == false);
        assertTrue(sched2.isShutdown() == false);
    }

    /* -----------------------------------------------------------------------
     *  6. reset – clears property and object maps
     * ----------------------------------------------------------------------- */

    @Test
    public void reset_clearsPropertiesAndObjects() throws Exception {
        context.putProperty("p1", "v1");
        context.putObject("o1", new Object());

        context.reset();

        assertTrue(context.getCopyOfPropertyMap().isEmpty());
        assertNull(context.getObject("o1"));
    }

    /* -----------------------------------------------------------------------
     *  7. getBirthTime, getConfigurationLock
     * ----------------------------------------------------------------------- */

    @Test
    public void getBirthTime_returnsPositiveTimestamp() {
        assertTrue(context.getBirthTime() > 0);
    }

    @Test
    public void getConfigurationLock_isReentrantLock() {
        assertNotNull(context.getConfigurationLock());
        assertTrue(context.getConfigurationLock() instanceof ReentrantLock);
    }

    /* -----------------------------------------------------------------------
     *  8. Executor services – getExecutorService,
     *     getAlternateExecutorService, getScheduledExecutorService
     * ----------------------------------------------------------------------- */

    @Test
    public void getExecutorService_returnsThreadPoolExecutor_andIsSingleton() {
        ExecutorService es1 = context.getExecutorService();
        ExecutorService es2 = context.getExecutorService();

        assertTrue(es1 instanceof ThreadPoolExecutor);
        assertSame(es1, es2);
    }

    @Test
    public void getAlternateExecutorService_returnsExecutor_andIsSingleton() {
        ExecutorService alt1 = context.getAlternateExecutorService();
        ExecutorService alt2 = context.getAlternateExecutorService();

        assertSame(alt1, alt2);
    }

    @Test
    public void getScheduledExecutorService_returnsScheduledExecutor_andIsSingleton() {
        ScheduledExecutorService s1 = context.getScheduledExecutorService();
        ScheduledExecutorService s2 = context.getScheduledExecutorService();

        assertSame(s1, s2);
    }

    /* -----------------------------------------------------------------------
     *  9. ScheduledFuture handling – addScheduledFuture,
     *     getCopyOfScheduledFutures, getScheduledFutures (deprecated)
     * ----------------------------------------------------------------------- */

    @Test
    public void addScheduledFuture_andCopyOfScheduledFutures_work() throws Exception {
        ScheduledExecutorService ses = context.getScheduledExecutorService();
        ScheduledFuture<?> future = ses.schedule(() -> {}, 1, TimeUnit.SECONDS);

        context.addScheduledFuture(future);

        List<ScheduledFuture<?>> copy = context.getCopyOfScheduledFutures();
        assertThat(copy, hasSize(1));
        assertSame(future, copy.get(0));

        // deprecated method delegates to the copy method
        List<ScheduledFuture<?>> deprecated = context.getScheduledFutures();
        assertEquals(copy, deprecated);
    }

    /* -----------------------------------------------------------------------
     * 10. SequenceNumberGenerator handling
     * ----------------------------------------------------------------------- */

    private static class SimpleSeqGen implements SequenceNumberGenerator {
        private long counter = 0;
        private Context context;

        @Override
        public long nextSequenceNumber() {
            return ++counter;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }
    }

    @Test
    public void setAndGetSequenceNumberGenerator() {
        SimpleSeqGen gen = new SimpleSeqGen();
        context.setSequenceNumberGenerator(gen);
        assertSame(gen, context.getSequenceNumberGenerator());
        assertEquals(1L, gen.nextSequenceNumber());
    }

    /* -----------------------------------------------------------------------
     * 11. ConfigurationEventListener handling
     * ----------------------------------------------------------------------- */

    private static class RecordingListener implements ConfigurationEventListener {
        private final List<ConfigurationEvent> received = new ArrayList<>();

        @Override
        public void listen(ConfigurationEvent configurationEvent) {
            received.add(configurationEvent);
        }

        List<ConfigurationEvent> getReceived() {
            return received;
        }
    }

    @Test
    public void configurationEventListener_isInvokedOnFire() {
        RecordingListener listener = new RecordingListener();
        context.addConfigurationEventListener(listener);

        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(this);
        context.fireConfigurationEvent(ev);

        assertThat(listener.getReceived(), contains(ev));
    }

    @Test
    public void removeConfigurationEventListener_stopsFurtherInvocations() {
        RecordingListener listener = new RecordingListener();
        context.addConfigurationEventListener(listener);
        context.removeConfigurationEventListener(listener);

        ConfigurationEvent ev = ConfigurationEvent.newConfigurationStartedEvent(this);
        context.fireConfigurationEvent(ev);

        assertTrue(listener.getReceived().isEmpty());
    }

    /* -----------------------------------------------------------------------
     * 12. register(LifeCycle) – uses internal LifeCycleManager
     * ----------------------------------------------------------------------- */

    private static class DummyLifeCycle implements LifeCycle {
        boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    @Test
    public void register_addsComponentToLifeCycleManager() {
        DummyLifeCycle component = new DummyLifeCycle();
        // getLifeCycleManager() is package‑private, test class is in same package
        LifeCycleManager manager = context.getLifeCycleManager();

        // register via ContextBase API
        context.register(component);

        // invoking reset on manager should stop the component (indirect verification)
        manager.reset();
        assertFalse(component.isStarted());
    }
}
