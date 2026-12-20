package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link ContextUtil}.
 *
 * The tests use a minimal in‑house {@link SimpleContext} implementation
 * instead of mocks because the task forbids mocking or subclassing library
 * interfaces/abstract classes.
 *
 * Each public method of {@link ContextUtil} is exercised with typical,
 * edge and error scenarios.
 */
public class ContextUtilTest {

    /**
     * Very small concrete implementation of {@link Context} that stores
     * properties and generic objects in maps. All other methods are
     * no‑ops or return simple defaults sufficient for the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "simpleContext";
        private long birthTime = System.currentTimeMillis();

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

        @Override
        public long getBirthTime() {
            return birthTime;
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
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
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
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
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    // -----------------------------------------------------------------
    // Tests for addProperties(Properties)
    // -----------------------------------------------------------------

    @Test
    public void testAddProperties_NullArgumentDoesNothing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        util.addProperties(null); // should be a no‑op, no exception

        assertTrue("Context should contain no properties after null input", ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_ValidPropertiesAreAdded() {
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
    public void testAddProperties_ExistingPropertyIsOverwritten() {
        SimpleContext ctx = new SimpleContext();
        ctx.putProperty("duplicate", "oldValue");
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("duplicate", "newValue");

        util.addProperties(props);

        assertEquals("newValue", ctx.getProperty("duplicate"));
    }

    // -----------------------------------------------------------------
    // Tests for getFilenameCollisionMap(Context)
    // -----------------------------------------------------------------

    @Test
    public void testGetFilenameCollisionMap_NullContextReturnsNull() {
        assertNull("Method should return null when context is null",
                ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_ReturnsStoredMap() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("a", "A");
        expectedMap.put("b", "B");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, expectedMap);

        Map<String, String> actualMap = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("Returned map should be the same instance stored in context", expectedMap, actualMap);
    }

    @Test
    public void testGetFilenameCollisionMap_ReturnsNullWhenNoEntry() {
        SimpleContext ctx = new SimpleContext();
        assertNull("Should return null when the key is not present in the context",
                ContextUtil.getFilenameCollisionMap(ctx));
    }

    // -----------------------------------------------------------------
    // Tests for getFilenamePatternCollisionMap(Context)
    // -----------------------------------------------------------------

    @Test
    public void testGetFilenamePatternCollisionMap_NullContextReturnsNull() {
        assertNull("Method should return null when context is null",
                ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_ReturnsStoredMap() {
        SimpleContext ctx = new SimpleContext();

        FileNamePattern pattern1 = new FileNamePattern("file-%d{yyyy-MM-dd}.log", ctx);
        FileNamePattern pattern2 = new FileNamePattern("archive-%i.log", ctx);
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put("daily", pattern1);
        map.put("indexed", pattern2);

        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("Returned map should be the same instance stored in context", map, result);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_ReturnsNullWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        assertNull("Should return null when the pattern map key is absent", 
                ContextUtil.getFilenamePatternCollisionMap(ctx));
    }

    // -----------------------------------------------------------------
    // Tests for addGroovyPackages(List<String>)
    // -----------------------------------------------------------------

    @Test
    public void testAddGroovyPackages_AddsWhenMissing() {
        ContextUtil util = new ContextUtil(new SimpleContext());
        List<String> packages = new ArrayList<>();

        util.addGroovyPackages(packages);

        assertTrue("Groovy runtime package should have been added",
                packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertEquals("List size should be exactly 1 after addition", 1, packages.size());
    }

    @Test
    public void testAddGroovyPackages_DoesNotAddDuplicate() {
        ContextUtil util = new ContextUtil(new SimpleContext());
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(packages);

        assertEquals("Package list should remain size 1 (no duplicate)", 1, packages.size());
    }

    // -----------------------------------------------------------------
    // Tests for addFrameworkPackage(List<String>, String)
    // -----------------------------------------------------------------

    @Test
    public void testAddFrameworkPackage_AddsWhenMissing() {
        ContextUtil util = new ContextUtil(new SimpleContext());
        List<String> packages = new ArrayList<>();
        String newPackage = "com.example.myframework";

        util.addFrameworkPackage(packages, newPackage);

        assertTrue("The new package should be added to the list", packages.contains(newPackage));
        assertEquals(1, packages.size());
    }

    @Test
    public void testAddFrameworkPackage_DoesNotAddDuplicate() {
        ContextUtil util = new ContextUtil(new SimpleContext());
        List<String> packages = new ArrayList<>();
        String existingPackage = "com.example.existing";
        packages.add(existingPackage);

        util.addFrameworkPackage(packages, existingPackage);

        assertEquals("List size should stay 1 when package already present", 1, packages.size());
    }

    @Test(expected = NullPointerException.class)
    public void testAddFrameworkPackage_NullListThrowsNPE() {
        ContextUtil util = new ContextUtil(new SimpleContext());
        util.addFrameworkPackage(null, "any.package");
    }
}
