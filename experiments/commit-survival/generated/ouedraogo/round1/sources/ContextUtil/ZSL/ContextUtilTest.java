package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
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
     * Minimal in‑memory implementation of {@link Context} used only for the
     * unit tests.  It implements the few methods that {@link ContextUtil}
     * touches (property handling and object storage).  All other methods
     * either return {@code null} or a benign default value – they are not
     * exercised by the tests.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();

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
            return null;
        }

        @Override
        public void setName(String name) {
            // no‑op for test
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public Object getConfigurationLock() {
            return this;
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

    @Test
    public void testConstructorSetsContext() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        assertSame("Context passed to constructor should be stored", ctx, util.getContext());
    }

    @Test
    public void testAddPropertiesWithNullDoesNothing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        // No exception should be thrown
        util.addProperties(null);
        // Context should still have an empty property map
        assertTrue("Property map should stay empty when null is passed", ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddPropertiesCopiesAllEntries() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("alpha", "1");
        props.setProperty("beta", "2");

        util.addProperties(props);

        Map<String, String> result = ctx.getCopyOfPropertyMap();
        assertEquals("Two properties should have been added", 2, result.size());
        assertEquals("Value for 'alpha' should match", "1", result.get("alpha"));
        assertEquals("Value for 'beta' should match", "2", result.get("beta"));
    }

    @Test
    public void testGetFilenameCollisionMapNullContext() {
        assertNull("When context is null the method must return null",
                ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMapWhenAbsent() {
        SimpleContext ctx = new SimpleContext();
        // No object stored under the constant key
        assertNull("If the map has not been stored, null should be returned",
                ContextUtil.getFilenameCollisionMap(ctx));
    }

    @Test
    public void testGetFilenameCollisionMapWhenPresent() {
        SimpleContext ctx = new SimpleContext();
        Map<String, String> expected = new HashMap<>();
        expected.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, expected);

        Map<String, String> actual = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("Returned map should be the same instance stored in context", expected, actual);
    }

    @Test
    public void testGetFilenamePatternCollisionMapNullContext() {
        assertNull("When context is null the method must return null",
                ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMapWhenAbsent() {
        SimpleContext ctx = new SimpleContext();
        assertNull("If the map has not been stored, null should be returned",
                ContextUtil.getFilenamePatternCollisionMap(ctx));
    }

    @Test
    public void testGetFilenamePatternCollisionMapWhenPresent() {
        SimpleContext ctx = new SimpleContext();
        Map<String, FileNamePattern> expected = new HashMap<>();
        FileNamePattern pattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        expected.put("key", pattern);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, expected);

        Map<String, FileNamePattern> actual = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("Returned map should be the same instance stored in context", expected, actual);
        assertEquals("Stored pattern should be retrievable by key", pattern, actual.get("key"));
    }

    @Test
    public void testAddGroovyPackagesAddsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        util.addGroovyPackages(packages);

        assertTrue("Groovy runtime package must be added when missing",
                packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertEquals("Only one package should be added", 1, packages.size());
    }

    @Test
    public void testAddGroovyPackagesDoesNotDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(packages);

        // List should still contain exactly one occurrence
        assertEquals("Package list size should remain 1 when already present", 1, packages.size());
        assertEquals("The existing package must be the Groovy runtime one",
                ContextUtil.GROOVY_RUNTIME_PACKAGE, packages.get(0));
    }

    @Test
    public void testAddFrameworkPackageAddsNewPackage() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        String newPkg = "com.example.myframework";
        util.addFrameworkPackage(list, newPkg);

        assertTrue("The new package should be added to the list", list.contains(newPkg));
        assertEquals("List size should be 1 after adding a new package", 1, list.size());
    }

    @Test
    public void testAddFrameworkPackageDoesNotAddDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        String existingPkg = "org.example.existing";

        list.add(existingPkg);
        util.addFrameworkPackage(list, existingPkg); // attempt duplicate

        assertEquals("List size must remain 1 when duplicate is added", 1, list.size());
        assertEquals("The only element should be the original package", existingPkg, list.get(0));
    }

    @Test
    public void testAddFrameworkPackageWithGroovyConstantWorks() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        // Use the constant directly to ensure the method works with it as well
        util.addFrameworkPackage(list, ContextUtil.GROOVY_RUNTIME_PACKAGE);

        assertTrue("Groovy runtime package should be added via addFrameworkPackage",
                list.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertEquals("List should contain exactly one entry", 1, list.size());
    }
}
