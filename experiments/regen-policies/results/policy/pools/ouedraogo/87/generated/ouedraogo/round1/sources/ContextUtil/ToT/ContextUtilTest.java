package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /**
     * Minimal, in‑memory implementation of {@link Context}.  It only
     * implements the methods that are exercised by {@link ContextUtil}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "simpleContext";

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

        @Override public ScheduledExecutorService getScheduledExecutorService() {
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // default methods from the interface are fine as‑is
    }

    /**
     * Simple {@link ShutdownHook} implementation that delegates
     * {@link ContextAwareBase} for the {@link ContextAware} contract.
     */
    private static class SimpleShutdownHook extends ContextAwareBase implements ShutdownHook {
        private final String id;

        SimpleShutdownHook(String id) {
            this.id = id;
        }

        @Override public void run() {
            // No behaviour needed for the tests
        }

        @Override public String toString() {
            return "SimpleShutdownHook{" + id + '}';
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for addProperties()                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void addProperties_nullArgument_isNoOp() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addProperties(null);                     // should not throw
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void addProperties_populatesContextProperties() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("alpha", "1");
        props.setProperty("beta", "2");

        util.addProperties(props);

        assertEquals("1", ctx.getProperty("alpha"));
        assertEquals("2", ctx.getProperty("beta"));
        assertEquals(2, ctx.getCopyOfPropertyMap().size());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getFilenameCollisionMap()                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void getFilenameCollisionMap_nullContext_returnsNull() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void getFilenameCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> collisionMap = new HashMap<>();
        collisionMap.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, collisionMap);

        Map<String, String> result = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame(collisionMap, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getFilenamePatternCollisionMap()                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void getFilenamePatternCollisionMap_nullContext_returnsNull() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void getFilenamePatternCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, FileNamePattern> patternMap = new HashMap<>();
        patternMap.put("key", new FileNamePattern("%d{yyyy-MM-dd}.log", ctx));
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, patternMap);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame(patternMap, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for addGroovyPackages() and addFrameworkPackage()              */
    /* --------------------------------------------------------------------- */

    @Test
    public void addGroovyPackages_addsGroovyRuntimePackageWhenAbsent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        util.addGroovyPackages(list);
        assertEquals(1, list.size());
        assertTrue(list.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    @Test
    public void addGroovyPackages_doesNotAddDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        list.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(list);
        assertEquals(1, list.size()); // unchanged
    }

    @Test
    public void addFrameworkPackage_addsWhenAbsent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        util.addFrameworkPackage(list, "my.custom.pkg");
        assertEquals(1, list.size());
        assertTrue(list.contains("my.custom.pkg"));
    }

    @Test
    public void addFrameworkPackage_noDuplicateWhenAlreadyPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        list.add("my.custom.pkg");

        util.addFrameworkPackage(list, "my.custom.pkg");
        assertEquals(1, list.size()); // still one entry
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for addOrReplaceShutdownHook()                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void addOrReplaceShutdownHook_registersFirstHook() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("testContext");
        ContextUtil util = new ContextUtil(ctx);

        SimpleShutdownHook hook = new SimpleShutdownHook("hook1");
        util.addOrReplaceShutdownHook(hook);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread must be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread thread = (Thread) stored;
        assertEquals("Logback shutdown hook [testContext]", thread.getName());
        assertSame(hook, thread.getRunnable());
    }

    @Test
    public void addOrReplaceShutdownHook_replacesExistingHook() throws InterruptedException {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("replaceTest");
        ContextUtil util = new ContextUtil(ctx);

        SimpleShutdownHook first = new SimpleShutdownHook("first");
        util.addOrReplaceShutdownHook(first);
        Thread firstThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(firstThread);

        // second registration – the old thread should be removed from Runtime
        SimpleShutdownHook second = new SimpleShutdownHook("second");
        util.addOrReplaceShutdownHook(second);
        Thread secondThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(secondThread);
        assertNotSame("A new thread must replace the old one", firstThread, secondThread);
        assertEquals("Logback shutdown hook [replaceTest]", secondThread.getName());
        assertSame(second, secondThread.getRunnable());

        // clean‑up: remove the hook we added to avoid affecting other tests
        Runtime.getRuntime().removeShutdownHook(secondThread);
        // also try to remove the first thread if it is still registered (it shouldn't be)
        try {
            Runtime.getRuntime().removeShutdownHook(firstThread);
        } catch (IllegalArgumentException ignored) {
            // expected when the hook was already removed
        }
    }
}
