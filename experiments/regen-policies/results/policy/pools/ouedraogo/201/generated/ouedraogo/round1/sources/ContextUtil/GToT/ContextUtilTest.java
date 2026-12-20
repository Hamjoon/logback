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
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /* -----------------------------------------------------------
     * Simple in‑memory Context implementation used by all tests.
     * ----------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Properties properties = new Properties();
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
            return properties.getProperty(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.setProperty(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            Map<String, String> copy = new HashMap<>();
            for (String name : properties.stringPropertyNames()) {
                copy.put(name, properties.getProperty(name));
            }
            return copy;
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
        public java.util.concurrent.locks.ReentrantLock getConfigurationLock() {
            return new java.util.concurrent.locks.ReentrantLock();
        }

        @Override
        public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public java.util.concurrent.ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /* -----------------------------------------------------------
     * Minimal ShutdownHook implementation.
     * ----------------------------------------------------------- */
    private static class SimpleShutdownHook extends ContextAwareBase implements ShutdownHook {

        private boolean runCalled = false;

        @Override
        public void run() {
            runCalled = true;
        }

        public boolean isRunCalled() {
            return runCalled;
        }
    }

    /* -----------------------------------------------------------
     * 1. Constructor + basic sanity check
     * ----------------------------------------------------------- */
    @Test
    public void testConstructorSetsContext() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);
        assertSame("Context should be stored inside ContextUtil", ctx, cu.getContext());
    }

    /* -----------------------------------------------------------
     * 2. addProperties – normal case
     * ----------------------------------------------------------- */
    @Test
    public void testAddPropertiesNormal() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        cu.addProperties(props);

        assertEquals("value1", ctx.getProperty("key1"));
        assertEquals("value2", ctx.getProperty("key2"));
    }

    /* -----------------------------------------------------------
     * 2b. addProperties – null argument (edge case)
     * ----------------------------------------------------------- */
    @Test
    public void testAddPropertiesNull() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);
        // Should simply return without NPE
        cu.addProperties(null);
        // No property should be added
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    /* -----------------------------------------------------------
     * 3. getFilenameCollisionMap – null context
     * ----------------------------------------------------------- */
    @Test
    public void testGetFilenameCollisionMapNullContext() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    /* -----------------------------------------------------------
     * 3b. getFilenameCollisionMap – proper map retrieval
     * ----------------------------------------------------------- */
    @Test
    public void testGetFilenameCollisionMapSuccess() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        Map<String, String> retrieved = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("Should return the exact map stored in the context", map, retrieved);
    }

    /* -----------------------------------------------------------
     * 4. getFilenamePatternCollisionMap – null context
     * ----------------------------------------------------------- */
    @Test
    public void testGetFilenamePatternCollisionMapNullContext() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    /* -----------------------------------------------------------
     * 4b. getFilenamePatternCollisionMap – proper map retrieval
     * ----------------------------------------------------------- */
    @Test
    public void testGetFilenamePatternCollisionMapSuccess() {
        SimpleContext ctx = new SimpleContext();
        Map<String, FileNamePattern> map = new HashMap<>();
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        map.put("pattern", fnp);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> retrieved = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame(map, retrieved);
    }

    /* -----------------------------------------------------------
     * 5. addGroovyPackages – adds the default Groovy runtime package
     * ----------------------------------------------------------- */
    @Test
    public void testAddGroovyPackagesAddsDefault() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        cu.addGroovyPackages(packages);
        assertTrue(packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    /* -----------------------------------------------------------
     * 5b. addGroovyPackages – does not duplicate if already present
     * ----------------------------------------------------------- */
    @Test
    public void testAddGroovyPackagesNoDuplication() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        cu.addGroovyPackages(packages);
        // Still only one occurrence
        assertEquals(1, packages.stream()
                .filter(p -> p.equals(ContextUtil.GROOVY_RUNTIME_PACKAGE))
                .count());
    }

    /* -----------------------------------------------------------
     * 6. addFrameworkPackage – normal addition
     * ----------------------------------------------------------- */
    @Test
    public void testAddFrameworkPackageAddsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        cu.addFrameworkPackage(packages, "com.example.framework");
        assertTrue(packages.contains("com.example.framework"));
    }

    /* -----------------------------------------------------------
     * 6b. addFrameworkPackage – does not add duplicate
     * ----------------------------------------------------------- */
    @Test
    public void testAddFrameworkPackageNoDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add("com.example.framework");

        cu.addFrameworkPackage(packages, "com.example.framework");
        // list size should stay 1
        assertEquals(1, packages.size());
    }

    /* -----------------------------------------------------------
     * 7. addOrReplaceShutdownHook – first registration
     * ----------------------------------------------------------- */
    @Test
    public void testAddOrReplaceShutdownHookFirstRegistration() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("myContext");
        ContextUtil cu = new ContextUtil(ctx);
        SimpleShutdownHook hook = new SimpleShutdownHook();

        cu.addOrReplaceShutdownHook(hook);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread should be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread thread = (Thread) stored;
        assertEquals("Logback shutdown hook [myContext]", thread.getName());
        assertSame(hook, thread.getRunnable());
    }

    /* -----------------------------------------------------------
     * 7b. addOrReplaceShutdownHook – replacement of existing hook
     * ----------------------------------------------------------- */
    @Test
    public void testAddOrReplaceShutdownHookReplacesExisting() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("replaceTest");
        ContextUtil cu = new ContextUtil(ctx);
        SimpleShutdownHook firstHook = new SimpleShutdownHook();
        SimpleShutdownHook secondHook = new SimpleShutdownHook();

        // first registration
        cu.addOrReplaceShutdownHook(firstHook);
        Thread firstThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(firstThread);

        // second registration – should replace
        cu.addOrReplaceShutdownHook(secondHook);
        Thread secondThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(secondThread);
        assertNotSame("Thread instance should be replaced", firstThread, secondThread);
        assertEquals("Logback shutdown hook [replaceTest]", secondThread.getName());
        assertSame(secondHook, secondThread.getRunnable());
    }

    /* -----------------------------------------------------------
     * 7c. addOrReplaceShutdownHook – null hook (exception scenario)
     * ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddOrReplaceShutdownHookNullHook() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil cu = new ContextUtil(ctx);
        // Passing null should cause NPE when Thread constructor is invoked
        cu.addOrReplaceShutdownHook(null);
    }
}
