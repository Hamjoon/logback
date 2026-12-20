package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /*** Helper to create a fresh Context for each test ***/
    private Context createContext() {
        return new ContextBase();
    }

    /*** 1. Constructor – basic sanity check ***/
    @Test
    public void testConstructorSetsContext() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        assertSame("Context should be stored in the util instance", ctx, util.getContext());
    }

    /*** 2. addProperties – normal usage ***/
    @Test
    public void testAddPropertiesNormal() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        util.addProperties(props);

        assertEquals("value1", ctx.getProperty("key1"));
        assertEquals("value2", ctx.getProperty("key2"));
    }

    /*** 2a. addProperties – null argument (edge case) ***/
    @Test
    public void testAddPropertiesNull() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        // Should not throw and should leave context unchanged
        util.addProperties(null);
        assertTrue("No properties should be added", ctx.getCopyOfPropertyMap().isEmpty());
    }

    /*** 2b. addProperties – empty Properties ***/
    @Test
    public void testAddPropertiesEmpty() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addProperties(new Properties());
        assertTrue("Context property map should stay empty", ctx.getCopyOfPropertyMap().isEmpty());
    }

    /*** 3. getFilenameCollisionMap – null context ***/
    @Test
    public void testGetFilenameCollisionMapNullContext() {
        assertNull("Should return null when context is null",
                ContextUtil.getFilenameCollisionMap(null));
    }

    /*** 3a. getFilenameCollisionMap – map not present ***/
    @Test
    public void testGetFilenameCollisionMapAbsent() {
        Context ctx = createContext();
        assertNull("Should return null when no map is stored under the key",
                ContextUtil.getFilenameCollisionMap(ctx));
    }

    /*** 3b. getFilenameCollisionMap – map present ***/
    @Test
    public void testGetFilenameCollisionMapPresent() {
        Context ctx = createContext();
        Map<String, String> expected = new HashMap<>();
        expected.put("a", "1");
        expected.put("b", "2");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, expected);

        Map<String, String> actual = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("Returned map should be the same instance stored in context", expected, actual);
        assertEquals("Map content must match", expected, actual);
    }

    /*** 4. getFilenamePatternCollisionMap – null context ***/
    @Test
    public void testGetFilenamePatternCollisionMapNullContext() {
        assertNull("Should return null when context is null",
                ContextUtil.getFilenamePatternCollisionMap(null));
    }

    /*** 4a. getFilenamePatternCollisionMap – map not present ***/
    @Test
    public void testGetFilenamePatternCollisionMapAbsent() {
        Context ctx = createContext();
        assertNull("Should return null when no map is stored under the key",
                ContextUtil.getFilenamePatternCollisionMap(ctx));
    }

    /*** 4b. getFilenamePatternCollisionMap – map present ***/
    @Test
    public void testGetFilenamePatternCollisionMapPresent() {
        Context ctx = createContext();
        Map<String, FileNamePattern> map = new HashMap<>();
        FileNamePattern fnp = new FileNamePattern("%d{yyyy-MM-dd}.log", ctx);
        map.put("pattern1", fnp);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> actual = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("Returned map should be the same instance stored in context", map, actual);
        assertEquals("Map content must match", map, actual);
        assertSame("Stored FileNamePattern must be identical", fnp, actual.get("pattern1"));
    }

    /*** 5. addGroovyPackages – adds Groovy runtime package when missing ***/
    @Test
    public void testAddGroovyPackagesAddsWhenMissing() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        util.addGroovyPackages(list);
        assertTrue("List should contain Groovy runtime package after call",
                list.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    /*** 5a. addGroovyPackages – does not duplicate if already present ***/
    @Test
    public void testAddGroovyPackagesNoDuplicate() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        list.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        util.addGroovyPackages(list);
        // Still only one occurrence
        assertEquals("Groovy package should not be added twice", 1, Collections.frequency(list, ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    /*** 6. addFrameworkPackage – generic addition ***/
    @Test
    public void testAddFrameworkPackageAddsWhenMissing() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        String pkg = "com.example.myframework";

        util.addFrameworkPackage(list, pkg);
        assertTrue("Package should be added", list.contains(pkg));
    }

    /*** 6a. addFrameworkPackage – does not add duplicate ***/
    @Test
    public void testAddFrameworkPackageNoDuplicate() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();
        String pkg = "com.example.myframework";
        list.add(pkg);

        util.addFrameworkPackage(list, pkg);
        assertEquals("Package should not be duplicated", 1, Collections.frequency(list, pkg));
    }

    /*** 6b. addFrameworkPackage – null package name (edge case) ***/
    @Test
    public void testAddFrameworkPackageNullName() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        List<String> list = new ArrayList<>();

        util.addFrameworkPackage(list, null);
        assertTrue("List should contain a null entry after adding null package name", list.contains(null));
    }

    /*** 6c. addFrameworkPackage – null list (should throw NPE) ***/
    @Test(expected = NullPointerException.class)
    public void testAddFrameworkPackageNullList() {
        Context ctx = createContext();
        ContextUtil util = new ContextUtil(ctx);
        util.addFrameworkPackage(null, "some.pkg");
    }
}
