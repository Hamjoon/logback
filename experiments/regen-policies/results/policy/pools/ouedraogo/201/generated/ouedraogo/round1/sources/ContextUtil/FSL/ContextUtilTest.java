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
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /* -------------------------------------------------------------
     * Minimal concrete Context implementation used only for the tests
     * ------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /* -------------------------------------------------------------
     * Simple ShutdownHook implementation used for testing
     * ------------------------------------------------------------- */
    private static class TestShutdownHook extends ContextAwareBase implements ShutdownHook {
        volatile boolean runCalled = false;

        @Override
        public void run() {
            runCalled = true;
        }
    }

    /* -------------------- addProperties ----------------------- */

    @Test
    public void testAddProperties_nullDoesNothing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        util.addProperties(null);

        assertTrue("No properties should have been added", ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_addsAllEntries() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        util.addProperties(props);

        Map<String, String> map = ctx.getCopyOfPropertyMap();
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
        assertEquals(2, map.size());
    }

    /* --------------- getFilenameCollisionMap ------------------ */

    @Test
    public void testGetFilenameCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_present() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        Map<String, String> result = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("Should return the same map instance stored in the context", collisionMap, result);
    }

    /* ----------- getFilenamePatternCollisionMap ---------------- */

    @Test
    public void testGetFilenamePatternCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_present() {
        SimpleContext ctx = new SimpleContext();
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put("key", pattern);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("Should return the same map instance stored in the context", map, result);
    }

    /* ------------------- addGroovyPackages -------------------- */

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
    public void testAddGroovyPackages_notAddedWhenAlreadyPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(packages);

        assertEquals("Package list size must stay unchanged", 1, packages.size());
    }

    /* ------------------- addFrameworkPackage ------------------- */

    @Test
    public void testAddFrameworkPackage_addsIfAbsent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        util.addFrameworkPackage(list, "com.example.foo");

        assertTrue(list.contains("com.example.foo"));
        assertEquals(1, list.size());
    }

    @Test
    public void testAddFrameworkPackage_noDuplicateWhenPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        list.add("com.example.foo");

        util.addFrameworkPackage(list, "com.example.foo");

        assertEquals("List must not contain duplicates", 1, list.size());
    }

    /* ------------------- addOrReplaceShutdownHook -------------- */

    @Test
    public void testAddOrReplaceShutdownHook_firstRegistration() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("myCtx");
        ContextUtil util = new ContextUtil(ctx);
        TestShutdownHook hook = new TestShutdownHook();

        util.addOrReplaceShutdownHook(hook);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread must be stored in the context", stored);
        assertTrue("Stored object must be a Thread", stored instanceof Thread);
        Thread thread = (Thread) stored;
        assertTrue("Thread name must contain context name", thread.getName().contains("myCtx"));
    }

    @Test
    public void testAddOrReplaceShutdownHook_replacesExistingHook() throws InterruptedException {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("replaceCtx");
        ContextUtil util = new ContextUtil(ctx);

        TestShutdownHook firstHook = new TestShutdownHook();
        util.addOrReplaceShutdownHook(firstHook);
        Thread firstThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(firstThread);

        // Give the runtime a moment to register the first hook (non‑essential but defensive)
        Thread.sleep(10);

        TestShutdownHook secondHook = new TestShutdownHook();
        util.addOrReplaceShutdownHook(secondHook);
        Thread secondThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(secondThread);

        assertNotSame("A new thread must replace the old one", firstThread, secondThread);
        assertTrue("New thread name must contain the context name", secondThread.getName().contains("replaceCtx"));
    }
}
