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
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ContextUtilTest {

    /**
     * Minimal in‑memory implementation of {@link Context}. It stores properties and
     * generic objects in simple {@link HashMap}s. Only the methods required by the
     * tests are fully implemented; the rest throw {@link UnsupportedOperationException}
     * to keep the implementation focused.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "testContext";

        @Override
        public StatusManager getStatusManager() {
            return null;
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

        // The remaining methods are not needed for the current test suite.
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Simple {@link ShutdownHook} implementation that records whether its {@code run}
     * method has been invoked. It also implements {@link ContextAware} via inheritance
     * from {@link ContextAwareBase}.
     */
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

    @Test
    public void testAddProperties_nullPropertiesIsNoOp() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addProperties(null); // should not throw
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_populatesContextProperties() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        util.addProperties(props);

        assertEquals("value1", ctx.getProperty("key1"));
        assertEquals("value2", ctx.getProperty("key2"));
        assertThat(ctx.getCopyOfPropertyMap().keySet(), containsInAnyOrder("key1", "key2"));
    }

    @Test
    public void testGetFilenameCollisionMap_nullContextReturnsNull() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        Map<String, String> result = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame(map, result);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContextReturnsNull() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, FileNamePattern> map = new HashMap<>();
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        map.put("key", pattern);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame(map, result);
    }

    @Test
    public void testAddGroovyPackages_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        util.addGroovyPackages(packages);
        assertTrue(packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddGroovyPackages_noDuplicateWhenAlreadyPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(packages);
        // Still only one entry
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddFrameworkPackage_addsWhenAbsent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        String pkg = "com.example.framework";

        util.addFrameworkPackage(list, pkg);
        assertTrue(list.contains(pkg));
        assertEquals(1, list.size());
    }

    @Test
    public void testAddFrameworkPackage_doesNotAddWhenPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        String pkg = "com.example.framework";
        list.add(pkg);

        util.addFrameworkPackage(list, pkg);
        assertEquals(1, list.size()); // unchanged
    }

    @Test
    public void testAddOrReplaceShutdownHook_firstRegistration() {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("FirstCtx");
        ContextUtil util = new ContextUtil(ctx);

        SimpleShutdownHook hook = new SimpleShutdownHook();
        hook.setContext(ctx);

        util.addOrReplaceShutdownHook(hook);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread should be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread hookThread = (Thread) stored;
        assertEquals("Logback shutdown hook [FirstCtx]", hookThread.getName());
        assertSame(hook, hookThread.getRunnable());
    }

    @Test
    public void testAddOrReplaceShutdownHook_replacesExistingHook() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("ReplaceCtx");
        ContextUtil util = new ContextUtil(ctx);

        // First hook registration
        SimpleShutdownHook firstHook = new SimpleShutdownHook();
        firstHook.setContext(ctx);
        util.addOrReplaceShutdownHook(firstHook);
        Thread firstThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(firstThread);

        // Second hook registration (should replace the first)
        SimpleShutdownHook secondHook = new SimpleShutdownHook();
        secondHook.setContext(ctx);
        util.addOrReplaceShutdownHook(secondHook);
        Thread secondThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(secondThread);

        // Verify that the thread instance has changed
        assertNotSame("A new thread should be created for the second hook", firstThread, secondThread);
        assertEquals("Logback shutdown hook [ReplaceCtx]", secondThread.getName());
        assertSame(secondHook, secondThread.getRunnable());

        // The old thread should have been deregistered from the JVM runtime.
        // Unfortunately Runtime does not expose its hook list, but we can assert that
        // removing the old thread again would throw IllegalArgumentException, indicating it
        // is no longer registered.
        try {
            Runtime.getRuntime().removeShutdownHook(firstThread);
            fail("Expected IllegalArgumentException because the first thread should have been removed");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
    }
}
