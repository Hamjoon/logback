package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLStreamHandler;
import java.net.MalformedURLException;
import java.security.AccessController;
import java.util.Enumeration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link Loader}.
 *
 * The suite follows the steps described in the task:
 *
 * 1. List public methods (see comments in the test class).
 * 2. Provide a basic test for each method.
 * 3. Identify edge‑cases / exception scenarios.
 * 4. Add dedicated tests for those scenarios.
 * 5. All tests are merged into this single file.
 */
public class LoaderTest {

    /* --------------------------------------------------------------------- *
     *  Helper / stub implementations                                          *
     * --------------------------------------------------------------------- */

    /**
     * Very small stub implementation of {@link Context}.  Only the methods
     * required for the tests are given meaningful behaviour; the rest are
     * no‑op or return dummy values.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objects = new HashMap<>();
        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * A ClassLoader that deliberately throws a {@link RuntimeException}
     * from {@code getResource(String)}.  Used to verify that {@link Loader#getResource}
     * swallows any {@code Throwable} and returns {@code null}.
     */
    private static class ExplodingClassLoader extends ClassLoader {
        @Override
        public URL getResource(String name) {
            throw new RuntimeException("boom");
        }

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new IOException("boom");
        }
    }

    /* --------------------------------------------------------------------- *
     *  Reflection utilities for manipulating private static fields          *
     * --------------------------------------------------------------------- */

    private static void setStaticField(Class<?> target, String name, Object value) throws Exception {
        Field f = target.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    private static Object getStaticField(Class<?> target, String name) throws Exception {
        Field f = target.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    /* --------------------------------------------------------------------- *
     *  Public methods of Loader (as required by the task)                    *
     * --------------------------------------------------------------------- *
     *
     * 1. public static ClassLoader systemClassloaderIfNull(ClassLoader)
     * 2. public static Set<URL> getResources(String, ClassLoader) throws IOException
     * 3. public static URL getResource(String, ClassLoader)
     * 4. public static URL getResourceBySelfClassLoader(String)
     * 5. public static ClassLoader getTCL()
     * 6. public static Class<?> loadClass(String, Context) throws ClassNotFoundException
     * 7. public static ClassLoader getClassLoaderOfObject(Object)
     * 8. public static ClassLoader getClassLoaderAsPrivileged(Class<?>)
     * 9. public static ClassLoader getClassLoaderOfClass(Class<?>)
     *10. public static Class<?> loadClass(String) throws ClassNotFoundException
     *
     */

    /* --------------------------------------------------------------------- *
     *  Basic tests – one per public method                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testSystemClassloaderIfNull_nullReturnsSystem() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull(result);
        // System class loader should be non‑null in normal JVMs
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_nonNullReturnsSame() {
        ClassLoader custom = new URLClassLoader(new URL[0]);
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame(custom, result);
    }

    @Test
    public void testGetResources_validResource_returnsSet() throws IOException {
        // Use Loader's own class file as a known resource.
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        Set<URL> urls = Loader.getResources(resourceName, Loader.class.getClassLoader());
        assertNotNull(urls);
        assertFalse(urls.isEmpty());
        // At least one URL should point to a .class file ending with Loader.class
        boolean found = false;
        for (URL u : urls) {
            if (u.getPath().endsWith("Loader.class")) {
                found = true;
                break;
            }
        }
        assertTrue("Expected to find Loader.class in resources", found);
    }

    @Test
    public void testGetResource_successfulLookup() {
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResource(resourceName, Loader.class.getClassLoader());
        assertNotNull(url);
        assertThat(url.getPath(), endsWith("Loader.class"));
    }

    @Test
    public void testGetResource_classLoaderThrows_returnsNull() {
        String any = "whatever";
        URL result = Loader.getResource(any, new ExplodingClassLoader());
        assertNull(result);
    }

    @Test
    public void testGetResourceBySelfClassLoader_returnsLoaderClass() {
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(resourceName);
        assertNotNull(url);
        assertThat(url.getPath(), endsWith("Loader.class"));
    }

    @Test
    public void testGetTCL_matchesThreadContextClassLoader() {
        ClassLoader threadCl = Thread.currentThread().getContextClassLoader();
        assertSame(threadCl, Loader.getTCL());
    }

    @Test
    public void testLoadClass_withContext_success() throws ClassNotFoundException {
        SimpleContext ctx = new SimpleContext();
        // The context's classloader will be the same as the test's classloader.
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_nullArgument_throwsNPE() {
        Loader.getClassLoaderOfObject(null);
    }

    @Test
    public void testGetClassLoaderOfObject_nonNull_returnsClassLoader() {
        ClassLoader cl = Loader.getClassLoaderOfObject(this);
        assertNotNull(cl);
        // For this test class the loader is the system (or application) loader.
        assertSame(this.getClass().getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderAsPrivileged_permissionTrue_returnsLoader() throws Exception {
        // The static flag is set during class initialization.  Most environments
        // have the permission, but we guard the assertion.
        Boolean hasPerm = (Boolean) getStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION");
        if (hasPerm) {
            ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNotNull(cl);
            assertSame(Loader.class.getClassLoader(), cl);
        } else {
            // When the permission is not granted the method must return null.
            assertNull(Loader.getClassLoaderAsPrivileged(Loader.class));
        }
    }

    @Test
    public void testGetClassLoaderOfClass_nullClassLoader_returnsSystem() {
        // java.lang.String is loaded by the bootstrap loader (null)
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertNotNull(cl);
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testLoadClass_ignoreTCLTrue_usesClassForName() throws Exception {
        // Force ignoreTCL = true via reflection
        setStaticField(Loader.class, "ignoreTCL", true);
        Class<?> clazz = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    @Test
    public void testLoadClass_ignoreTCLFalse_usesTCLFirst() throws Exception {
        // Ensure ignoreTCL = false
        setStaticField(Loader.class, "ignoreTCL", false);
        // Set a custom Thread Context ClassLoader that can load java.lang.Boolean
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(original);
            Class<?> clazz = Loader.loadClass("java.lang.Boolean");
            assertEquals(Boolean.class, clazz);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_nonExistentClass_throwsException() throws ClassNotFoundException {
        Loader.loadClass("non.existent.FooBarBaz");
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / exception specific tests                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetResources_ioException_propagated() {
        // Use ExplodingClassLoader which throws IOException from getResources
        String any = "anything";
        ClassLoader exploding = new ExplodingClassLoader();
        try {
            Loader.getResources(any, exploding);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("boom", e.getMessage());
        }
    }

    @Test
    public void testGetClassLoaderAsPrivileged_permissionFalse_returnsNull() throws Exception {
        // Temporarily flip the permission flag to false
        Boolean original = (Boolean) getStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION");
        try {
            setStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", false);
            ClassLoader result = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNull(result);
        } finally {
            // Restore original value
            setStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", original);
        }
    }

    @Test
    public void testLoadClass_ignoreTCLFalse_TCLIsNull_fallbackToClassForName() throws Exception {
        // Force ignoreTCL = false
        setStaticField(Loader.class, "ignoreTCL", false);
        // Set TCL to null for this thread (possible via reflection on Thread)
        Thread current = Thread.currentThread();
        ClassLoader saved = current.getContextClassLoader();
        try {
            // Hack: set the field via reflection (the field name is "contextClassLoader" in Thread)
            Field f = Thread.class.getDeclaredField("contextClassLoader");
            f.setAccessible(true);
            f.set(current, null);
            // Now load a class; the method must fall back to Class.forName
            Class<?> clazz = Loader.loadClass("java.lang.Long");
            assertEquals(Long.class, clazz);
        } finally {
            // Restore original TCL
            Field f = Thread.class.getDeclaredField("contextClassLoader");
            f.setAccessible(true);
            f.set(current, saved);
        }
    }

    @After
    public void restoreStaticFlags() throws Exception {
        // Ensure static flags are back to their default values so that tests
        // do not interfere with each other when run in a suite.
        // The default for ignoreTCL is based on system property; we reset it
        // to false (the most common default) and let the static block re‑evaluate
        // on next class load (which does not happen in the same JVM).  For safety,
        // we simply set it to false.
        setStaticField(Loader.class, "ignoreTCL", false);
    }
}
