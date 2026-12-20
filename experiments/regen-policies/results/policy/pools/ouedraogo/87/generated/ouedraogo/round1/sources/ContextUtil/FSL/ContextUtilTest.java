package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /**
     * A very small {@link Context} implementation that stores properties
     * and generic objects in maps. Only the methods required by
     * {@link ContextUtil} are fully implemented; the rest throw
     * {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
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

        // ----- The rest of the Context API is not needed for the tests -----
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Minimal {@link ShutdownHook} implementation used for the shutdown‑hook tests.
     */
    private static class SimpleShutdownHook extends ContextAwareBase implements ShutdownHook {
        @Override
        public void run() {
            // No‑op
        }
    }

    @Test
    public void testAddProperties_nullAndEmpty() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        // null argument – should be a no‑op and not throw
        util.addProperties(null);
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());

        // empty Properties – also a no‑op
        Properties empty = new Properties();
        util.addProperties(empty);
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_multipleEntries() {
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
    public void testGetFilenameCollisionMap_present() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        Map<String, String> result = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame(collisionMap, result);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_present() {
        SimpleContext ctx = new SimpleContext();
        Map<String, FileNamePattern> patternMap = new HashMap<>();
        FileNamePattern fnp = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", ctx);
        patternMap.put("key", fnp);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, patternMap);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame(patternMap, result);
    }

    @Test
    public void testAddGroovyPackages_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        // package not present – should be added
        util.addGroovyPackages(packages);
        assertTrue(packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertEquals(1, packages.size());

        // calling again – should not duplicate
        util.addGroovyPackages(packages);
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddFrameworkPackage_behaviour() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        // add a custom package
        util.addFrameworkPackage(list, "com.example.myPkg");
        assertTrue(list.contains("com.example.myPkg"));
        assertEquals(1, list.size());

        // adding the same package again must not duplicate
        util.addFrameworkPackage(list, "com.example.myPkg");
        assertEquals(1, list.size());

        // adding a different package
        util.addFrameworkPackage(list, "org.other.pkg");
        assertEquals(2, list.size());
        assertTrue(list.contains("org.other.pkg"));
    }

    @Test
    public void testAddOrReplaceShutdownHook_registersHook() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("test-context");
        ContextUtil util = new ContextUtil(ctx);

        SimpleShutdownHook hook1 = new SimpleShutdownHook();
        hook1.setContext(ctx);
        util.addOrReplaceShutdownHook(hook1);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread should be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread firstThread = (Thread) stored;

        // Register a second hook – the previous one must be removed and replaced
        SimpleShutdownHook hook2 = new SimpleShutdownHook();
        hook2.setContext(ctx);
        util.addOrReplaceShutdownHook(hook2);

        Object stored2 = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(stored2);
        assertTrue(stored2 instanceof Thread);
        Thread secondThread = (Thread) stored2;

        // The stored thread must be a new instance (different from the first)
        assertNotSame("A new shutdown hook thread should replace the old one", firstThread, secondThread);
    }

    @Test
    public void testConstructor_setsContext() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        assertSame("Context should be stored inside ContextUtil", ctx, util.getContext());
    }
}
