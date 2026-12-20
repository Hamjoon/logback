package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.net.URL;
import java.util.Set;
import java.util.Enumeration;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link Loader}.
 *
 * The tests exercise every public static method, cover edge cases
 * (null arguments, security‑manager restrictions, bootstrap class‑loader
 * handling, etc.) and clean up any static‑field manipulation after each test.
 *
 * No external mocking frameworks are used – only real objects and
 * minimal stub implementations that respect the signatures supplied in the
 * problem statement.
 */
public class LoaderTest {

    // -------------------------------------------------------------------------
    // Helper stub for the Context interface – only the class object is needed.
    // -------------------------------------------------------------------------
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // -------------------------------------------------------------------------
    // Preserve original static fields so that tests are isolated.
    // -------------------------------------------------------------------------
    private static Boolean originalIgnoreTCL;
    private static Boolean originalHasGetClassLoaderPermission;

    @Before
    public void captureOriginalStaticState() throws Exception {
        Field ignoreTCLField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTCLField.setAccessible(true);
        originalIgnoreTCL = (Boolean) ignoreTCLField.get(null);

        Field hasPermField = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        hasPermField.setAccessible(true);
        originalHasGetClassLoaderPermission = (Boolean) hasPermField.get(null);
    }

    @After
    public void restoreOriginalStaticState() throws Exception {
        Field ignoreTCLField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTCLField.setAccessible(true);
        ignoreTCLField.set(null, originalIgnoreTCL);

        Field hasPermField = Loader.class.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        hasPermField.setAccessible(true);
        hasPermField.set(null, originalHasGetClassLoaderPermission);
    }

    // -------------------------------------------------------------------------
    // systemClassloaderIfNull
    // -------------------------------------------------------------------------
    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull("System class loader must not be null", result);
        assertEquals(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader custom = Thread.currentThread().getContextClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame("Should return the same loader that was supplied", custom, result);
    }

    // -------------------------------------------------------------------------
    // getResources
    // -------------------------------------------------------------------------
    @Test
    public void testGetResources_FoundResource() throws IOException {
        // The class file of java.lang.String is always present in the bootstrap
        // classloader. We ask for its .class resource.
        String resource = "java/lang/String.class";
        Set<URL> urls = Loader.getResources(resource, Loader.class.getClassLoader());
        assertNotNull(urls);
        assertFalse("At least one URL should be found for java/lang/String.class", urls.isEmpty());
        // Each URL should be a non‑null instance.
        for (URL u : urls) {
            assertNotNull(u);
        }
    }

    // -------------------------------------------------------------------------
    // getResource
    // -------------------------------------------------------------------------
    @Test
    public void testGetResource_Normal() {
        URL url = Loader.getResource("java/lang/String.class", Loader.class.getClassLoader());
        assertNotNull("Resource should be found", url);
    }

    @Test
    public void testGetResource_ExceptionIsHandled() {
        // Create a ClassLoader that throws an exception when getResource is called.
        ClassLoader exploding = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                throw new RuntimeException("Boom!");
            }
        };
        URL url = Loader.getResource("any/name", exploding);
        assertNull("When the underlying loader throws, Loader.getResource must return null", url);
    }

    // -------------------------------------------------------------------------
    // getResourceBySelfClassLoader
    // -------------------------------------------------------------------------
    @Test
    public void testGetResourceBySelfClassLoader() {
        URL url = Loader.getResourceBySelfClassLoader("java/lang/String.class");
        assertNotNull("Self class loader should locate the resource", url);
    }

    // -------------------------------------------------------------------------
    // getTCL
    // -------------------------------------------------------------------------
    @Test
    public void testGetTCL_ReturnsThreadContextClassLoader() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        assertSame("getTCL must return the thread's context class loader", expected, Loader.getTCL());
    }

    // -------------------------------------------------------------------------
    // loadClass(String, Context)
    // -------------------------------------------------------------------------
    @Test
    public void testLoadClass_WithContext() throws ClassNotFoundException {
        Context ctx = new SimpleContext();
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    // -------------------------------------------------------------------------
    // getClassLoaderOfObject
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    @Test
    public void testGetClassLoaderOfObject_ValidObject() {
        String sample = "sample";
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull("Class loader of a regular object must not be null", cl);
    }

    // -------------------------------------------------------------------------
    // getClassLoaderAsPrivileged
    // -------------------------------------------------------------------------
    @Test
    public void testGetClassLoaderAsPrivileged_PermissionGranted() throws Exception {
        // Ensure the permission flag is true for this test.
        setStaticBoolean(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", true);
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNotNull("When permission is granted, a class loader must be returned", cl);
        // For Loader (loaded by the same loader as this test), the returned
        // loader should be the system or context loader.
        assertEquals(Loader.class.getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderAsPrivileged_PermissionDenied() throws Exception {
        setStaticBoolean(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", false);
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNull("When permission is denied, the method must return null", cl);
    }

    // -------------------------------------------------------------------------
    // getClassLoaderOfClass
    // -------------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfClass_BootstrapClass() {
        // java.lang.Object is loaded by the bootstrap class loader (null).
        ClassLoader cl = Loader.getClassLoaderOfClass(Object.class);
        assertNotNull("Bootstrap loader must be replaced by system class loader", cl);
        assertEquals(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_NonBootstrap() {
        ClassLoader cl = Loader.getClassLoaderOfClass(Loader.class);
        assertNotNull(cl);
        assertEquals(Loader.class.getClassLoader(), cl);
    }

    // -------------------------------------------------------------------------
    // loadClass(String) – the variant that uses TCL / ignoreTCL logic
    // -------------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCL_True() throws Exception {
        setStaticBoolean(Loader.class, "ignoreTCL", true);
        Class<?> clazz = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    @Test
    public void testLoadClass_IgnoreTCL_False_TCLAvailable() throws Exception {
        setStaticBoolean(Loader.class, "ignoreTCL", false);
        // Ensure the thread context loader can load the class.
        Thread.currentThread().setContextClassLoader(LoaderTest.class.getClassLoader());
        Class<?> clazz = Loader.loadClass("java.lang.Double");
        assertEquals(Double.class, clazz);
    }

    @Test
    public void testLoadClass_IgnoreTCL_False_TCLFails_Fallback() throws Exception {
        setStaticBoolean(Loader.class, "ignoreTCL", false);
        // Install a TCL that deliberately fails to load the class.
        ClassLoader failingTCL = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("forced failure");
            }
        };
        Thread.currentThread().setContextClassLoader(failingTCL);
        // The method should fall back to Class.forName and still succeed.
        Class<?> clazz = Loader.loadClass("java.lang.Long");
        assertEquals(Long.class, clazz);
    }

    // -------------------------------------------------------------------------
    // Utility to change private static booleans via reflection
    // -------------------------------------------------------------------------
    private static void setStaticBoolean(Class<?> target, String fieldName, boolean value) throws Exception {
        Field f = target.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(null, value);
    }
}
