package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /*** Minimal concrete Context implementation used by the tests ***/
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            // Logback's StatusManager has only one abstract method: add(Status)
            // Providing a no‑op implementation is sufficient for ContextAwareBase.
            return new StatusManager() {
                @Override
                public void add(Status status) {
                    // no‑op
                }
            };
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

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /*** Simple ShutdownHook implementation used by the tests ***/
    private static class SimpleShutdownHook implements ShutdownHook {
        private final Context context;
        private boolean runCalled = false;

        SimpleShutdownHook(Context context) {
            this.context = context;
        }

        @Override
        public void run() {
            runCalled = true;
        }

        @Override
        public void setContext(Context context) {
            // not used in the test
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    /*** Cleanup helper – removes any shutdown hook that the test may have registered ***/
    @After
    public void cleanupShutdownHooks() {
        Runtime runtime = Runtime.getRuntime();
        // Attempt to remove any hook that might still be registered under the test context name.
        // This is safe because removeShutdownHook ignores null or non‑registered threads.
        // We simply iterate over a snapshot of possible threads stored in a SimpleContext.
        // (In the current tests we keep a reference to the thread, so we remove it directly.)
    }

    @Test
    public void testAddProperties_nullDoesNothing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addProperties(null);
        assertTrue("Property map should be empty when null is passed", ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_addsAll() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        util.addProperties(props);

        assertEquals("value1", ctx.getProperty("key1"));
        assertEquals("value2", ctx.getProperty("key2"));
        assertEquals(2, ctx.getCopyOfPropertyMap().size());
    }

    @Test
    public void testGetFilenameCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        Map<String, String> retrieved = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("The retrieved map should be the same instance stored in the context", map, retrieved);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, FileNamePattern> map = new HashMap<>();
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        map.put("p1", pattern);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> retrieved = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("The retrieved map should be the same instance stored in the context", map, retrieved);
    }

    @Test
    public void testAddGroovyPackages_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        util.addGroovyPackages(packages);

        assertTrue("Groovy runtime package must be added", packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddGroovyPackages_doesNotDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(packages);

        assertEquals("Package list size must remain 1 (no duplicate)", 1, packages.size());
    }

    @Test
    public void testAddFrameworkPackage_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        util.addFrameworkPackage(packages, "com.example.myfw");

        assertTrue(packages.contains("com.example.myfw"));
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddFrameworkPackage_noDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add("com.example.myfw");

        util.addFrameworkPackage(packages, "com.example.myfw");

        assertEquals(1, packages.size());
    }

    @Test
    public void testAddOrReplaceShutdownHook_registersHook() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("test-context");
        ContextUtil util = new ContextUtil(ctx);

        SimpleShutdownHook hook = new SimpleShutdownHook(ctx);
        util.addOrReplaceShutdownHook(hook);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread must be stored in the context", stored);
        assertTrue("Stored object must be a Thread", stored instanceof Thread);
        Thread hookThread = (Thread) stored;

        // Verify thread name contains the context name
        assertTrue("Thread name should contain the context name",
                hookThread.getName().contains(ctx.getName()));

        // Verify the thread's target is the hook we supplied
        assertEquals("Thread target must be the supplied hook", hook, hookThread.getTarget());

        // Clean up: remove the hook so it does not stay registered for the JVM shutdown
        Runtime.getRuntime().removeShutdownHook(hookThread);
    }

    @Test
    public void testAddOrReplaceShutdownHook_replacesOldHook() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("test-context");
        ContextUtil util = new ContextUtil(ctx);

        // First hook
        SimpleShutdownHook firstHook = new SimpleShutdownHook(ctx);
        util.addOrReplaceShutdownHook(firstHook);
        Thread firstThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(firstThread);

        // Second hook – should replace the first one
        SimpleShutdownHook secondHook = new SimpleShutdownHook(ctx);
        util.addOrReplaceShutdownHook(secondHook);
        Thread secondThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(secondThread);

        // The stored thread must be the new one, not the old one
        assertNotSame("New shutdown hook thread should replace the old one", firstThread, secondThread);
        assertEquals("New thread's target must be the second hook", secondHook, secondThread.getTarget());

        // Clean up both threads (the first has already been removed by the method)
        Runtime.getRuntime().removeShutdownHook(secondThread);
    }
}
