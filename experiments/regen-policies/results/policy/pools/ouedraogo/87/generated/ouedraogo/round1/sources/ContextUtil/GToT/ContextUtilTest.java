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

/**
 * Comprehensive JUnit‑4 test suite for {@link ContextUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>Extraction of all public methods.</li>
 *   <li>Basic functional tests for each method.</li>
 *   <li>Edge‑case and exception handling tests.</li>
 * </ul>
 *
 * A minimal {@link SimpleContext} implementation is provided so that the
 * tests can work with real {@link Context} objects without using a mocking
 * framework (as required by the task description).
 */
public class ContextUtilTest {

    /* -------------------------------------------------------------
     *  Helper classes – simple concrete implementations of the
     *  library interfaces needed for testing.
     * ------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that stores objects
     * and properties in {@link HashMap}s.  Only the methods used by
     * {@link ContextUtil} are fully implemented; the rest throw
     * {@link UnsupportedOperationException}.
     */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            throw new UnsupportedOperationException();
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
            return Collections.unmodifiableMap(new HashMap<>(propertyMap));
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
            throw new UnsupportedOperationException();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ExecutorService getExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void register(LifeCycle component) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Simple {@link ShutdownHook} implementation that records whether
     * {@link #run()} has been invoked.
     */
    static class SimpleShutdownHook extends ContextAwareBase implements ShutdownHook {

        private boolean runInvoked = false;

        @Override
        public void run() {
            runInvoked = true;
        }

        public boolean isRunInvoked() {
            return runInvoked;
        }
    }

    /* -------------------------------------------------------------
     *  1.  Extraction of public methods (signatures)
     * ------------------------------------------------------------- */

    // The signatures are listed here for documentation purposes.
    // They are not used programmatically in the tests.
    //
    // public ContextUtil(Context context)
    // public void addProperties(Properties props)
    // public static Map<String,String> getFilenameCollisionMap(Context context)
    // public static Map<String,FileNamePattern> getFilenamePatternCollisionMap(Context context)
    // public void addGroovyPackages(List<String> frameworkPackages)
    // public void addFrameworkPackage(List<String> frameworkPackages, String packageName)
    // public void addOrReplaceShutdownHook(ShutdownHook hook)

    /* -------------------------------------------------------------
     *  2.  Basic functional tests for each method
     * ------------------------------------------------------------- */

    @Test
    public void testConstructor_setsContext() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        assertSame("Context should be stored inside ContextUtil", ctx, util.getContext());
    }

    @Test
    public void testAddProperties_nullDoesNothing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addProperties(null); // should simply return
        assertTrue("No properties should have been added", ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_nonNullAddsAllEntries() {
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
    public void testAddProperties_overwritesExistingProperty() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("existing", "old");
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("existing", "new");

        util.addProperties(props);
        assertEquals("new", ctx.getProperty("existing"));
    }

    @Test
    public void testGetFilenameCollisionMap_nullContextReturnsNull() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_noMapStoredReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        assertNull(ContextUtil.getFilenameCollisionMap(ctx));
    }

    @Test
    public void testGetFilenameCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        Map<String, String> retrieved = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("Should return the exact map stored in the context", map, retrieved);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContextReturnsNull() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_noMapStoredReturnsNull() {
        SimpleContext ctx = new SimpleContext();
        assertNull(ContextUtil.getFilenamePatternCollisionMap(ctx));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, FileNamePattern> map = new HashMap<>();
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}", ctx);
        map.put("daily", fnp);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> retrieved = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame(map, retrieved);
        assertEquals(fnp, retrieved.get("daily"));
    }

    @Test
    public void testAddGroovyPackages_addsIfMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        util.addGroovyPackages(packages);
        assertTrue(packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    @Test
    public void testAddGroovyPackages_doesNotDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);
        util.addGroovyPackages(packages);
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddFrameworkPackage_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        util.addFrameworkPackage(packages, "com.example");
        assertTrue(packages.contains("com.example"));
    }

    @Test
    public void testAddFrameworkPackage_doesNotAddWhenPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add("com.example");
        util.addFrameworkPackage(packages, "com.example");
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddOrReplaceShutdownHook_registersHookThread() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        SimpleShutdownHook hook = new SimpleShutdownHook();
        hook.setContext(ctx);

        util.addOrReplaceShutdownHook(hook);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread should be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread t = (Thread) stored;
        assertEquals("Logback shutdown hook [" + ctx.getName() + "]", t.getName());
        // The thread should wrap our hook – we cannot directly access the Runnable,
        // but we can start it and verify the hook runs.
        t.start();
        try {
            t.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        assertTrue("Hook's run() method should have been invoked", hook.isRunInvoked());
    }

    @Test
    public void testAddOrReplaceShutdownHook_replacesExistingThread() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        // First hook
        SimpleShutdownHook firstHook = new SimpleShutdownHook();
        firstHook.setContext(ctx);
        util.addOrReplaceShutdownHook(firstHook);
        Thread firstThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(firstThread);

        // Second hook – should replace the first
        SimpleShutdownHook secondHook = new SimpleShutdownHook();
        secondHook.setContext(ctx);
        util.addOrReplaceShutdownHook(secondHook);
        Thread secondThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull(secondThread);
        assertNotSame("A new thread should replace the old one", firstThread, secondThread);
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testAddProperties_emptyPropertiesDoesNotFail() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addProperties(new Properties()); // empty – should be a no‑op
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testAddFrameworkPackage_nullListThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addFrameworkPackage(null, "any.package");
    }

    @Test(expected = NullPointerException.class)
    public void testAddOrReplaceShutdownHook_nullHookThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addOrReplaceShutdownHook(null);
    }

    @Test
    public void testAddOrReplaceShutdownHook_nonThreadObjectInContextThrowsClassCastException() {
        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.SHUTDOWN_HOOK_THREAD, "I am not a thread");
        ContextUtil util = new ContextUtil(ctx);
        SimpleShutdownHook hook = new SimpleShutdownHook();
        hook.setContext(ctx);
        try {
            util.addOrReplaceShutdownHook(hook);
            fail("Expected ClassCastException because stored object is not a Thread");
        } catch (ClassCastException e) {
            // Expected – test passes
        }
    }

    @Test
    public void testGetFilenameCollisionMap_contextHasWrongTypeReturnsNullViaCast() {
        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, "not a map");
        // The method performs an unchecked cast; a ClassCastException would be thrown.
        try {
            ContextUtil.getFilenameCollisionMap(ctx);
            fail("Expected ClassCastException due to wrong object type");
        } catch (ClassCastException e) {
            // Expected
        }
    }

    @Test
    public void testGetFilenamePatternCollisionMap_contextHasWrongTypeReturnsNullViaCast() {
        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, "not a map");
        try {
            ContextUtil.getFilenamePatternCollisionMap(ctx);
            fail("Expected ClassCastException due to wrong object type");
        } catch (ClassCastException e) {
            // Expected
        }
    }
}
