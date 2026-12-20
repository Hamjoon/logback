package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ContextUtilTest {

    /*--------------------------------------------------------------------
     * Helper classes
     *--------------------------------------------------------------------*/

    /** Simple {@link ShutdownHook} implementation used for the tests. */
    private static class SimpleShutdownHook extends ContextAwareBase implements ShutdownHook {
        @Override
        public void run() {
            // no‑op – we only need a concrete instance
        }
    }

    /*--------------------------------------------------------------------
     * 1. Public methods of ContextUtil (extracted)
     *--------------------------------------------------------------------
     *
     *  public ContextUtil(Context context)
     *  public void addProperties(Properties props)
     *  public static Map<String,String> getFilenameCollisionMap(Context context)
     *  public static Map<String,FileNamePattern> getFilenamePatternCollisionMap(Context context)
     *  public void addGroovyPackages(List<String> frameworkPackages)
     *  public void addFrameworkPackage(List<String> frameworkPackages, String packageName)
     *  public void addOrReplaceShutdownHook(ShutdownHook hook)
     *
     */

    /*--------------------------------------------------------------------
     * 2. Basic functionality tests
     *--------------------------------------------------------------------*/

    @Test
    public void testConstructor_setsContext() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);
        assertSame("Context should be stored inside ContextUtil", ctx, cu.getContext());
    }

    @Test
    public void testAddProperties_nullDoesNothing() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);

        cu.addProperties(null); // should safely return

        // No property must be added
        assertTrue("Property map should be empty after adding null", ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testAddProperties_regularProperties() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);

        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        cu.addProperties(props);

        assertEquals("value1", ctx.getProperty("key1"));
        assertEquals("value2", ctx.getProperty("key2"));
    }

    @Test
    public void testGetFilenameCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenameCollisionMap(null));
    }

    @Test
    public void testGetFilenameCollisionMap_present() {
        Context ctx = new ContextBase();
        Map<String, String> map = new HashMap<>();
        map.put("a", "b");
        ctx.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, map);

        Map<String, String> result = ContextUtil.getFilenameCollisionMap(ctx);
        assertSame("Returned map should be the one stored in the context", map, result);
    }

    @Test
    public void testGetFilenamePatternCollisionMap_nullContext() {
        assertNull(ContextUtil.getFilenamePatternCollisionMap(null));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_present() {
        Context ctx = new ContextBase();
        FileNamePattern fnp = new FileNamePattern("test-%d{yyyy-MM-dd}.log", ctx);
        Map<String, FileNamePattern> map = new HashMap<>();
        map.put("p", fnp);
        ctx.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, map);

        Map<String, FileNamePattern> result = ContextUtil.getFilenamePatternCollisionMap(ctx);
        assertSame("Returned map should be the one stored in the context", map, result);
    }

    @Test
    public void testAddGroovyPackages_addsWhenMissing() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        cu.addGroovyPackages(packages);

        assertTrue("Groovy runtime package must be added",
                packages.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));
    }

    @Test
    public void testAddGroovyPackages_doesNotDuplicate() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add(ContextUtil.GROOVY_RUNTIME_PACKAGE);

        cu.addGroovyPackages(packages);

        // Still only one occurrence
        long count = packages.stream()
                .filter(p -> p.equals(ContextUtil.GROOVY_RUNTIME_PACKAGE))
                .count();
        assertEquals("Package must not be duplicated", 1, count);
    }

    @Test
    public void testAddFrameworkPackage_addsWhenAbsent() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        cu.addFrameworkPackage(packages, "com.example.myframework");

        assertTrue(packages.contains("com.example.myframework"));
    }

    @Test
    public void testAddFrameworkPackage_doesNotAddWhenPresent() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();
        packages.add("com.example.myframework");

        cu.addFrameworkPackage(packages, "com.example.myframework");

        // Ensure still only one entry
        long count = packages.stream()
                .filter(p -> p.equals("com.example.myframework"))
                .count();
        assertEquals(1, count);
    }

    @Test
    public void testAddOrReplaceShutdownHook_registersHook() {
        Context ctx = new ContextBase();
        ctx.setName("testContext");
        ContextUtil cu = new ContextUtil(ctx);

        SimpleShutdownHook hook = new SimpleShutdownHook();
        hook.setContext(ctx);

        cu.addOrReplaceShutdownHook(hook);

        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread must be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread thread = (Thread) stored;
        assertTrue(thread.getName().contains("testContext"));
    }

    @Test
    public void testAddOrReplaceShutdownHook_replacesExistingHook() {
        Context ctx = new ContextBase();
        ctx.setName("replaceTest");
        ContextUtil cu = new ContextUtil(ctx);

        SimpleShutdownHook firstHook = new SimpleShutdownHook();
        firstHook.setContext(ctx);
        cu.addOrReplaceShutdownHook(firstHook);
        Thread firstThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);

        SimpleShutdownHook secondHook = new SimpleShutdownHook();
        secondHook.setContext(ctx);
        cu.addOrReplaceShutdownHook(secondHook);
        Thread secondThread = (Thread) ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);

        assertNotSame("A new thread must replace the old one", firstThread, secondThread);
    }

    /*--------------------------------------------------------------------
     * 3. Edge‑case and exception tests
     *--------------------------------------------------------------------*/

    @Test
    public void testAddProperties_emptyPropertiesDoesNotFail() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);

        Properties empty = new Properties();
        cu.addProperties(empty);

        // No properties should be present
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testAddOrReplaceShutdownHook_nullHookThrowsNPE() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);
        cu.addOrReplaceShutdownHook(null); // expected NPE because Thread(Runnable) requires non‑null
    }

    @Test
    public void testGetFilenameCollisionMap_withoutMapReturnsNull() {
        Context ctx = new ContextBase(); // no object stored under the key
        assertNull(ContextUtil.getFilenameCollisionMap(ctx));
    }

    @Test
    public void testGetFilenamePatternCollisionMap_withoutMapReturnsNull() {
        Context ctx = new ContextBase(); // no object stored under the key
        assertNull(ContextUtil.getFilenamePatternCollisionMap(ctx));
    }

    @Test
    public void testAddFrameworkPackage_nullPackageNameAddsNullAsString() {
        Context ctx = new ContextBase();
        ContextUtil cu = new ContextUtil(ctx);
        List<String> packages = new ArrayList<>();

        cu.addFrameworkPackage(packages, null);

        assertTrue(packages.contains(null));
    }
}
