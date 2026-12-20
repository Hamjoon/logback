package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /**
     * Minimal in‑memory implementation of {@link Context} used only for the
     * purposes of these unit tests.  It stores objects and properties in simple
     * {@link HashMap}s and supplies no‑op implementations for the remaining
     * methods of the interface.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        // The remaining methods are not needed for the tests – they return harmless defaults.
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    @Test
    public void testAddProperties_nullArgument() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        // No exception should be thrown and the property map stays empty
        util.addProperties(null);
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_multipleEntries() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("host", "localhost");
        props.setProperty("port", "8080");
        props.setProperty("user", "admin");

        util.addProperties(props);

        assertEquals("localhost", ctx.getProperty("host"));
        assertEquals("8080", ctx.getProperty("port"));
        assertEquals("admin", ctx.getProperty("user"));
        assertEquals(3, ctx.getCopyOfPropertyMap().size());
    }

    @Test
    public void testGetFilenameCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_present() {
        SimpleContext ctx = new SimpleContext();

        Map<String, String> expected = new HashMap<>();
        expected.put("a.log", "a.0.log");
        expected.put("b.log", "b.0.log");

        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, expected);

        Map<String, String> actual = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("The map returned should be the same instance stored in the context",
                expected, actual);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_present() {
        SimpleContext ctx = new SimpleContext();

        // Create a couple of FileNamePattern objects – they need a Context for construction.
        FileNamePattern pattern1 = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.txt", ctx);
        FileNamePattern pattern2 = new FileNamePattern("audit-%d{yyyy-MM}.log", ctx);

        Map<String, FileNamePattern> expected = new HashMap<>();
        expected.put("log", pattern1);
        expected.put("audit", pattern2);

        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, expected);

        Map<String, FileNamePattern> actual = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("Returned map should be the exact instance stored in the context",
                expected, actual);
        // Verify that the contained patterns are the ones we put in.
        assertEquals(pattern1, actual.get("log"));
        assertEquals(pattern2, actual.get("audit"));
    }

    @Test
    public void testAddGroovyPackages_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        List<String> packages = new ArrayList<>();
        packages.add("some.other.package");

        util.addGroovyPackages(packages);

        assertTrue("Groovy runtime package should be added", packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertEquals(2, packages.size());
    }

    @Test
    public void testAddGroovyPackages_noDuplicate() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(packages);

        // The list should still contain only one entry
        assertEquals(1, packages.size());
        assertEquals(ContextUtil.GROOVY_RUNTIME_PACKAGE, packages.get(0));
    }

    @Test
    public void testAddFrameworkPackage_addsWhenMissing() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        List<String> packages = new ArrayList<>();
        packages.add("org.example");

        String newPkg = "com.example.new";
        util.addFrameworkPackage(packages, newPkg);

        assertTrue(packages.contains(newPkg));
        assertEquals(2, packages.size());
    }

    @Test
    public void testAddFrameworkPackage_noAddWhenExists() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);

        List<String> packages = new ArrayList<>();
        String existingPkg = "com.example.already";
        packages.add(existingPkg);

        util.addFrameworkPackage(packages, existingPkg);

        // Size must stay unchanged and the list must still contain the original element only once.
        assertEquals(1, packages.size());
        assertEquals(existingPkg, packages.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddFrameworkPackage_nullListThrowsNPE() {
        SimpleContext ctx = new SimpleContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addFrameworkPackage(null, "any.package");
    }
}
