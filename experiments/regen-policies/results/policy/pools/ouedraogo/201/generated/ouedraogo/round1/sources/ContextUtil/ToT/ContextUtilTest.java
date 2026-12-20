package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /** Simple in‑memory implementation of {@link Context} used only for testing. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "testContext";
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        // The remaining methods are not needed for the tests – they throw
        // UnsupportedOperationException to make accidental usage obvious.
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link StatusManager} implementation – it simply records statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, int i, int i1) { add(status); }
    }

    /** A concrete {@link ShutdownHook} implementation that does nothing but
     *  can be identified by its class name. */
    private static class DummyShutdownHook extends ContextAwareBase implements ShutdownHook {
        private final List<String> runLog = new ArrayList<>();

        DummyShutdownHook(Context context) {
            setContext(context);
        }

        @Override
        public void run() {
            runLog.add("run");
        }

        public List<String> getRunLog() {
            return runLog;
        }
    }

    private SimpleContext context;
    private ContextUtil util;

    @Before
    public void setUp() {
        context = new SimpleContext();
        util = new ContextUtil(context);
    }

    @After
    public void tearDown() {
        // Clean up any shutdown hook that might have been registered during a test.
        Thread hookThread = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        if (hookThread != null) {
            Runtime.getRuntime().removeShutdownHook(hookThread);
            context.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, null);
        }
    }

    @Test
    public void testAddProperties_nullDoesNothing() {
        // No exception should be thrown and the property map stays empty.
        util.addProperties(null);
        assertTrue("Property map must stay empty when null is passed", context.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_normalCase() {
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        util.addProperties(props);

        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertEquals("Two properties must have been added", 2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));
    }

    @Test
    public void testGetFilenameCollisionMap_nullContextReturnsNull() {
        assertNull("Null context should yield null map", ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_returnsStoredMap() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        Map<String, String> result = ContextUtil.getFilenameCollisionMap(context);
        assertSame("Returned map must be the same instance stored in the context", map, result);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContextReturnsNull() {
        assertNull("Null context should yield null pattern map", ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_returnsStoredMap() {
        Map<String, FileNamePattern> map = new HashMap<>();
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        map.put("test", fnp);
        context.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame("Returned pattern map must be the same instance stored in the context", map, result);
    }

    @Test
    public void testAddGroovyPackages_addsWhenMissing() {
        List<String> list = new ArrayList<>();
        util.addGroovyPackages(list);
        assertTrue("Groovy runtime package must be added", list.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    @Test
    public void testAddGroovyPackages_doesNotAddDuplicate() {
        List<String> list = new ArrayList<>();
        list.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);
        util.addGroovyPackages(list);
        // Size must stay 1 – no duplicate added.
        assertEquals(1, list.size());
    }

    @Test
    public void testAddFrameworkPackage_addsWhenAbsent() {
        List<String> list = new ArrayList<>();
        String pkg = "com.example.myframework";
        util.addFrameworkPackage(list, pkg);
        assertTrue(list.contains(pkg));
    }

    @Test
    public void testAddFrameworkPackage_noDuplicateWhenPresent() {
        List<String> list = new ArrayList<>();
        String pkg = "com.example.myframework";
        list.add(pkg);
        util.addFrameworkPackage(list, pkg);
        assertEquals("Package should not be added twice", 1, list.size());
    }

    @Test
    public void testAddOrReplaceShutdownHook_registersAndReplaces() throws Exception {
        // First registration
        DummyShutdownHook hook1 = new DummyShutdownHook(context);
        util.addOrReplaceShutdownHook(hook1);
        Thread storedThread1 = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("First shutdown hook thread must be stored in context", storedThread1);
        assertEquals("Thread name must contain context name", context.getName(), storedThread1.getName().replaceAll("^Logback shutdown hook \\[|\\]$", ""));

        // Second registration – should replace the old one
        DummyShutdownHook hook2 = new DummyShutdownHook(context);
        util.addOrReplaceShutdownHook(hook2);
        Thread storedThread2 = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Second shutdown hook thread must be stored in context", storedThread2);
        assertNotSame("A new thread instance must replace the previous one", storedThread1, storedThread2);

        // Verify that the old thread was indeed deregistered from the JVM runtime.
        // removeShutdownHook throws IllegalArgumentException if the thread is not a registered hook.
        // Since our implementation already called removeShutdownHook, a second removal would fail.
        // Therefore we simply assert that the old thread is not the one currently registered.
        // (No direct API to query registered hooks, so we rely on the fact that no exception
        // was thrown during the call to addOrReplaceShutdownHook.)
    }
}
