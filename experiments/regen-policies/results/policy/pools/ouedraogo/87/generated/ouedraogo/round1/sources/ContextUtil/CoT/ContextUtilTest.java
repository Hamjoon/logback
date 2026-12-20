package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /** Simple in‑memory implementation of {@link Context} used only for testing. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Properties properties = new Properties();
        private String name = "testContext";

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return properties.getProperty(key); }
        @Override public void putProperty(String key, String value) { properties.setProperty(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() {
            Map<String, String> copy = new HashMap<>();
            for (String name : properties.stringPropertyNames()) {
                copy.put(name, properties.getProperty(name));
            }
            return copy;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the current tests.
        // They are implemented as “unsupported” to keep the stub minimal.
        // -----------------------------------------------------------------
        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link ShutdownHook} implementation used for the shutdown‑hook tests. */
    private static class SimpleShutdownHook extends ContextAwareBase implements ShutdownHook {
        private boolean runCalled = false;

        @Override public void run() {
            runCalled = true;
        }

        public boolean isRunCalled() {
            return runCalled;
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
        // Clean any shutdown‑hook that might have been registered during a test.
        Thread hookThread = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        if (hookThread != null) {
            Runtime.getRuntime().removeShutdownHook(hookThread);
        }
    }

    // -----------------------------------------------------------------
    // 1.  addProperties(...)
    // -----------------------------------------------------------------
    @Test
    public void addProperties_nullProperties_isNoOp() {
        util.addProperties(null);
        // No exception and no properties added.
        assertTrue(context.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void addProperties_multipleEntries_areStoredInContext() {
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        util.addProperties(props);

        assertEquals("value1", context.getProperty("key1"));
        assertEquals("value2", context.getProperty("key2"));
    }

    @Test(expected = ClassCastException.class)
    public void addProperties_nonStringKey_throwsClassCastException() {
        Properties props = new Properties();
        props.put(123, "value"); // key is Integer, not String
        util.addProperties(props);
    }

    @Test(expected = ClassCastException.class)
    public void addProperties_nonStringValue_throwsClassCastException() {
        Properties props = new Properties();
        props.put("key", 456); // value is Integer, not String
        util.addProperties(props);
    }

    // -----------------------------------------------------------------
    // 2.  getFilenameCollisionMap(...)
    // -----------------------------------------------------------------
    @Test
    public void getFilenameCollisionMap_nullContext_returnsNull() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void getFilenameCollisionMap_present_returnsSameMap() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        Map<String, String> result = ContextUtil.getFilenameCollisionMap(context);
        assertSame(map, result);
    }

    // -----------------------------------------------------------------
    // 3.  getFilenamePatternCollisionMap(...)
    // -----------------------------------------------------------------
    @Test
    public void getFilenamePatternCollisionMap_nullContext_returnsNull() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void getFilenamePatternCollisionMap_present_returnsSameMap() {
        Map<String, FileNamePattern> map = new HashMap<>();
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", context);
        map.put("pattern1", fnp);
        context.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(context);
        assertSame(map, result);
    }

    // -----------------------------------------------------------------
    // 4.  addFrameworkPackage(...)
    // -----------------------------------------------------------------
    @Test
    public void addFrameworkPackage_missingPackage_isAdded() {
        List<String> list = new ArrayList<>(Arrays.asList("org.example"));
        util.addFrameworkPackage(list, "org.newpkg");
        assertTrue(list.contains("org.newpkg"));
        assertEquals(2, list.size());
    }

    @Test
    public void addFrameworkPackage_existingPackage_isNotDuplicated() {
        List<String> list = new ArrayList<>(Arrays.asList("org.example", "org.already"));
        util.addFrameworkPackage(list, "org.already");
        // Still only one occurrence
        long count = list.stream().filter(s -> s.equals("org.already")).count();
        assertEquals(1, count);
        assertEquals(2, list.size());
    }

    @Test(expected = NullPointerException.class)
    public void addFrameworkPackage_nullList_throwsNPE() {
        util.addFrameworkPackage(null, "some.pkg");
    }

    // -----------------------------------------------------------------
    // 5.  addGroovyPackages(...)
    // -----------------------------------------------------------------
    @Test
    public void addGroovyPackages_addsGroovyRuntimePackage() {
        List<String> list = new ArrayList<>();
        util.addGroovyPackages(list);
        assertTrue(list.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    // -----------------------------------------------------------------
    // 6.  addOrReplaceShutdownHook(...)
    // -----------------------------------------------------------------
    @Test
    public void addOrReplaceShutdownHook_registersHookAndStoresThread() {
        SimpleShutdownHook hook = new SimpleShutdownHook();
        hook.setContext(context);

        util.addOrReplaceShutdownHook(hook);

        Object stored = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Thread should be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread storedThread = (Thread) stored;
        assertEquals("Logback shutdown hook [testContext]", storedThread.getName());
        // The Runnable attached to the thread should be the same hook instance.
        assertSame(hook, getRunnableFromThread(storedThread));
    }

    @Test
    public void addOrReplaceShutdownHook_replacesExistingHook() {
        // First registration
        SimpleShutdownHook firstHook = new SimpleShutdownHook();
        firstHook.setContext(context);
        util.addOrReplaceShutdownHook(firstHook);
        Thread firstThread = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(firstThread);

        // Second registration – should replace the first one
        SimpleShutdownHook secondHook = new SimpleShutdownHook();
        secondHook.setContext(context);
        util.addOrReplaceShutdownHook(secondHook);
        Thread secondThread = (Thread) context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(secondThread);
        assertNotSame("A new thread should be created", firstThread, secondThread);
        assertSame(secondHook, getRunnableFromThread(secondThread));
    }

    // -----------------------------------------------------------------
    // Helper – reflection to obtain the Runnable stored inside a Thread.
    // -----------------------------------------------------------------
    private static Runnable getRunnableFromThread(Thread thread) {
        try {
            java.lang.reflect.Field target = Thread.class.getDeclaredField("target");
            target.setAccessible(true);
            return (Runnable) target.get(thread);
        } catch (Exception e) {
            throw new RuntimeException("Unable to extract Runnable from Thread", e);
        }
    }

    // -----------------------------------------------------------------
    // 7.  Public method signatures (documented for completeness)
    // -----------------------------------------------------------------
    //   ContextUtil(Context context)
    //   void addProperties(Properties props)
    //   static Map<String,String> getFilenameCollisionMap(Context context)
    //   static Map<String,FileNamePattern> getFilenamePatternCollisionMap(Context context)
    //   void addGroovyPackages(List<String> frameworkPackages)
    //   void addFrameworkPackage(List<String> frameworkPackages, String packageName)
    //   void addOrReplaceShutdownHook(ShutdownHook hook)
}
