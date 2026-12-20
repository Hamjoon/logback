package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Set;

import org.junit.Test;

/**
 * Comprehensive unit tests for {@link Loader}.
 */
public class LoaderTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /** Minimal {@link Context} implementation – all methods return {@code null}
     *  or simple defaults. */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** ClassLoader that deliberately throws an exception from {@code getResource}. */
    private static class ExplodingClassLoader extends ClassLoader {
        @Override public URL getResource(String name) {
            throw new RuntimeException("boom");
        }
        @Override public Enumeration<URL> getResources(String name) throws IOException {
            throw new IOException("boom");
        }
    }

    /** ClassLoader that returns a predefined URL enumeration. */
    private static class FixedResourceClassLoader extends ClassLoader {
        private final URL url;

        FixedResourceClassLoader(URL url) {
            this.url = url;
        }

        @Override public URL getResource(String name) {
            return url;
        }

        @Override public Enumeration<URL> getResources(String name) {
            return Collections.enumeration(Collections.singleton(url));
        }
    }

    // -------------------------------------------------------------------------
    // Tests for systemClassloaderIfNull
    // -------------------------------------------------------------------------

    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull(result);
        assertEquals(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader cl = this.getClass().getClassLoader();
        assertSame(cl, Loader.systemClassloaderIfNull(cl));
    }

    // -------------------------------------------------------------------------
    // Tests for getResources
    // -------------------------------------------------------------------------

    @Test
    public void testGetResources_Found() throws IOException {
        // Use the current classloader and request the Loader class file itself.
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        Set<URL> urls = Loader.getResources(resourceName, this.getClass().getClassLoader());
        assertNotNull(urls);
        assertFalse(urls.isEmpty());

        // At least one URL should end with the expected resource name.
        boolean found = false;
        for (URL u : urls) {
            if (u.toString().endsWith(resourceName)) {
                found = true;
                break;
            }
        }
        assertTrue("Expected to find resource " + resourceName, found);
    }

    // -------------------------------------------------------------------------
    // Tests for getResource
    // -------------------------------------------------------------------------

    @Test
    public void testGetResource_Found() {
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResource(resourceName, this.getClass().getClassLoader());
        assertNotNull(url);
        assertTrue(url.toString().endsWith(resourceName));
    }

    @Test
    public void testGetResource_ExceptionReturnsNull() {
        String anyName = "does/not/matter";
        URL url = Loader.getResource(anyName, new ExplodingClassLoader());
        assertNull(url);
    }

    // -------------------------------------------------------------------------
    // Tests for getResourceBySelfClassLoader
    // -------------------------------------------------------------------------

    @Test
    public void testGetResourceBySelfClassLoader() {
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        URL viaSelf = Loader.getResourceBySelfClassLoader(resourceName);
        URL viaExplicit = Loader.getResource(resourceName, Loader.getClassLoaderOfClass(Loader.class));
        assertEquals(viaExplicit, viaSelf);
    }

    // -------------------------------------------------------------------------
    // Tests for getTCL
    // -------------------------------------------------------------------------

    @Test
    public void testGetTCL() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        assertSame(expected, Loader.getTCL());
    }

    // -------------------------------------------------------------------------
    // Tests for loadClass(String, Context)
    // -------------------------------------------------------------------------

    @Test
    public void testLoadClassWithContext() throws ClassNotFoundException {
        Context ctx = new DummyContext();
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderOfObject
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    @Test
    public void testGetClassLoaderOfObject_ReturnsClassLoader() {
        Object o = new Object();
        ClassLoader cl = Loader.getClassLoaderOfObject(o);
        assertNotNull(cl);
        assertSame(o.getClass().getClassLoader(), cl);
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderAsPrivileged
    // -------------------------------------------------------------------------

    @Test
    public void testGetClassLoaderAsPrivileged_WithPermission() throws Exception {
        // Ensure the static flag indicates permission (the default environment does).
        Class<?> loaderClass = Loader.class;
        Field permField = loaderClass.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        permField.setAccessible(true);
        permField.setBoolean(null, true);

        ClassLoader cl = Loader.getClassLoaderAsPrivileged(LoaderTest.class);
        assertNotNull(cl);
        assertEquals(LoaderTest.class.getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderAsPrivileged_WithoutPermission() throws Exception {
        // Force the permission flag to false.
        Class<?> loaderClass = Loader.class;
        Field permField = loaderClass.getDeclaredField("HAS_GET_CLASS_LOADER_PERMISSION");
        permField.setAccessible(true);
        permField.setBoolean(null, false);

        ClassLoader cl = Loader.getClassLoaderAsPrivileged(LoaderTest.class);
        assertNull(cl);

        // Restore the original value for other tests.
        permField.setBoolean(null, true);
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderOfClass
    // -------------------------------------------------------------------------

    @Test
    public void testGetClassLoaderOfClass_BootstrapClass() {
        // java.lang.Object is loaded by the bootstrap classloader (null).
        ClassLoader cl = Loader.getClassLoaderOfClass(Object.class);
        assertNotNull(cl);
        assertEquals(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_UserClass() {
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader cl = Loader.getClassLoaderOfClass(this.getClass());
        assertSame(expected, cl);
    }

    // -------------------------------------------------------------------------
    // Tests for loadClass(String) – ignoreTCL flag manipulation
    // -------------------------------------------------------------------------

    @Test
    public void testLoadClass_IgnoreTCLTrue() throws Exception {
        setIgnoreTCL(true);
        Class<?> clazz = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    @Test
    public void testLoadClass_IgnoreTCLFalse_TCLCanLoad() throws Exception {
        // Ensure TCL points to the system classloader which can load java.lang.Double.
        setIgnoreTCL(false);
        Thread.currentThread().setContextClassLoader(ClassLoader.getSystemClassLoader());

        Class<?> clazz = Loader.loadClass("java.lang.Double");
        assertEquals(Double.class, clazz);
    }

    @Test
    public void testLoadClass_IgnoreTCLFalse_TCLNullFallback() throws Exception {
        // Set TCL to null so that the first attempt fails and the fallback (Class.forName) succeeds.
        setIgnoreTCL(false);
        Thread.currentThread().setContextClassLoader(null);

        Class<?> clazz = Loader.loadClass("java.lang.Long");
        assertEquals(Long.class, clazz);
    }

    // -------------------------------------------------------------------------
    // Helper to manipulate the private static ignoreTCL flag via reflection
    // -------------------------------------------------------------------------

    private void setIgnoreTCL(boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, value);
    }
}
