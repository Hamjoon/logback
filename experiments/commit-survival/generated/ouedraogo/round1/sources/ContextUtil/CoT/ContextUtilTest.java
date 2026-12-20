package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /**
     * Minimal concrete implementation of {@link Context} used only for unit‑testing.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override public String getName() { return null; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return 0L; }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    // -----------------------------------------------------------------------
    //  List of public methods (extracted from ContextUtil)
    // -----------------------------------------------------------------------
    // 1. public ContextUtil(Context context)
    // 2. public void addProperties(Properties props)
    // 3. public static Map<String,String> getFilenameCollisionMap(Context context)
    // 4. public static Map<String,FileNamePattern> getFilenamePatternCollisionMap(Context context)
    // 5. public void addGroovyPackages(List<String> frameworkPackages)
    // 6. public void addFrameworkPackage(List<String> frameworkPackages, String packageName)

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testConstructor_setsContext() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        assertSame("Constructor must store the supplied Context", ctx, util.getContext());
    }

    @Test
    public void testAddProperties_nullArgumentDoesNothing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        // initial property map is empty
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());

        util.addProperties(null); // should be a no‑op, no exception
        assertTrue("Property map should stay empty after passing null", ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_populatesContext() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        util.addProperties(props);

        Map<String, String> copy = ctx.getCopyOfPropertyMap();
        assertEquals("Two entries must have been added", 2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));
    }

    @Test
    public void testGetFilenameCollisionMap_nullContextReturnsNull() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, String> expected = new HashMap<>();
        expected.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, expected);

        Map<String, String> actual = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("The map retrieved should be the same instance that was stored", expected, actual);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContextReturnsNull() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_returnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> expected = new HashMap<>();
        FileNamePattern pattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i", ctx);
        expected.put("test", pattern);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, expected);

        Map<String, FileNamePattern> actual = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("Should retrieve the exact map stored under the constant key", expected, actual);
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
    public void testAddGroovyPackages_doesNotDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(packages);
        // size must stay 1 – no duplicate entry added
        assertEquals(1, packages.size());
    }

    @Test(expected = NullPointerException.class)
    public void testAddGroovyPackages_nullListThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addGroovyPackages(null); // should throw NPE because we call contains() on null
    }

    @Test
    public void testAddFrameworkPackage_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        String pkg = "com.example.myframework";

        util.addFrameworkPackage(list, pkg);
        assertTrue(list.contains(pkg));
        assertEquals(1, list.size());
    }

    @Test
    public void testAddFrameworkPackage_noAddWhenAlreadyPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        String pkg = "com.example.myframework";
        list.add(pkg);

        util.addFrameworkPackage(list, pkg);
        assertEquals("List size must remain 1 when package already present", 1, list.size());
    }

    @Test(expected = NullPointerException.class)
    public void testAddFrameworkPackage_nullListThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addFrameworkPackage(null, "any.package");
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testAddProperties_withNonStringKeyOrValue_causesClassCastException() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        // Insert a non‑String key/value via the underlying Hashtable API
        props.put(123, "value"); // key is Integer
        try {
            util.addProperties(props);
            fail("Expected ClassCastException because key is not a String");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Ensure that no property was added
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testGetFilenameCollisionMap_whenStoredObjectIsWrongType_returnsNullCast() {
        SimpleContext ctx = new SimpleContext();
        // Store an object of the wrong generic type
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, "I am not a map");

        // The method performs an unchecked cast; a ClassCastException will be thrown.
        try {
            ContextUtil.getFilenameCollisionMap(ctx);
            fail("Expected ClassCastException due to wrong object type");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    @Test
    public void testGetFilenamePatternCollisionMap_whenStoredObjectIsWrongType_returnsNullCast() {
        SimpleContext ctx = new SimpleContext();
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, new ArrayList<>());

        try {
            ContextUtil.getFilenamePatternCollisionMap(ctx);
            fail("Expected ClassCastException because stored object is not Map<String,FileNamePattern>");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
