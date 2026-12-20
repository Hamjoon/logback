package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Enumeration;
import java.util.Set;
import java.util.Collections;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Comprehensive unit tests for {@link Loader}.
 *
 * The tests avoid any external mocking frameworks and rely only on real
 * implementations (or simple test doubles) that are defined in this file.
 */
public class LoaderTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods return benign defaults because the {@link Loader}
     * only needs the object's class loader.
     */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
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
     * A {@link ClassLoader} that deliberately throws an exception from
     * {@code getResource} and {@code loadClass}. Used to verify that
     * {@link Loader#getResource(String, ClassLoader)} and
     * {@link Loader#loadClass(String)} correctly handle thrown {@link Throwable}s.
     */
    private static class ExplodingClassLoader extends ClassLoader {
        @Override public URL getResource(String name) {
            throw new RuntimeException("boom");
        }
        @Override public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new ClassNotFoundException("cannot load");
        }
    }

    // ----------------------------------------------------------------------
    // systemClassloaderIfNull
    // ----------------------------------------------------------------------
    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull(result);
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader custom = this.getClass().getClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame(custom, result);
    }

    // ----------------------------------------------------------------------
    // getResources
    // ----------------------------------------------------------------------
    @Test
    public void testGetResources_ReturnsAllFoundUrls() throws IOException {
        // Use the current classloader and a well‑known resource.
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        String resource = "java/lang/String.class";

        Set<URL> urls = Loader.getResources(resource, cl);
        assertNotNull(urls);
        assertFalse("At least one URL should be found for String.class", urls.isEmpty());

        // Every element must be a URL and must point to a .class file.
        for (URL url : urls) {
            assertThat(url.toString(), endsWith("String.class"));
        }
    }

    // ----------------------------------------------------------------------
    // getResource
    // ----------------------------------------------------------------------
    @Test
    public void testGetResource_Found() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        String resource = "java/lang/String.class";

        URL url = Loader.getResource(resource, cl);
        assertNotNull("Resource should be found", url);
        assertThat(url.toString(), endsWith("String.class"));
    }

    @Test
    public void testGetResource_ThrowableHandled() {
        ClassLoader exploding = new ExplodingClassLoader();
        URL url = Loader.getResource("any/resource.txt", exploding);
        assertNull("When the loader throws, Loader#getResource must return null", url);
    }

    // ----------------------------------------------------------------------
    // getResourceBySelfClassLoader
    // ----------------------------------------------------------------------
    @Test
    public void testGetResourceBySelfClassLoader() {
        // The Loader class itself resides in the same classpath as the test.
        String resource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(resource);
        assertNotNull("Self class loader should locate Loader.class", url);
        assertThat(url.toString(), endsWith("Loader.class"));
    }

    // ----------------------------------------------------------------------
    // getTCL
    // ----------------------------------------------------------------------
    @Test
    public void testGetTCL_MatchesThreadContext() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        ClassLoader actual = Loader.getTCL();
        assertSame("TCL should be identical to Thread.currentThread().getContextClassLoader()", expected, actual);
    }

    // ----------------------------------------------------------------------
    // loadClass(String, Context)
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_WithContext() throws ClassNotFoundException {
        Context ctx = new DummyContext();
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    // ----------------------------------------------------------------------
    // getClassLoaderOfObject
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfObject_NonNull() {
        Object obj = new Object();
        ClassLoader cl = Loader.getClassLoaderOfObject(obj);
        assertNotNull(cl);
        // The object class is loaded by the system (or test) class loader.
        assertSame(obj.getClass().getClassLoader(), cl);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    // ----------------------------------------------------------------------
    // getClassLoaderAsPrivileged
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderAsPrivileged_WithPermission() throws Exception {
        // By default the static flag should be true in a normal test JVM.
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNotNull("When permission is granted, a ClassLoader must be returned", cl);
        assertSame(Loader.class.getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderAsPrivileged_WithoutPermission() throws Exception {
        // Flip the private static flag using reflection.
        setStaticBooleanField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", false);

        try {
            ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
            assertNull("When permission is denied, should return null", cl);
        } finally {
            // Restore original value for other tests.
            setStaticBooleanField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", true);
        }
    }

    // ----------------------------------------------------------------------
    // getClassLoaderOfClass
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfClass_BootstrapClassLoader() {
        // java.lang.String is loaded by the bootstrap class loader (null).
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertNotNull("Bootstrap loader should be replaced by system class loader", cl);
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_UserClass() {
        ClassLoader cl = Loader.getClassLoaderOfClass(this.getClass());
        assertNotNull(cl);
        // The test class is loaded by the same class loader as this test.
        assertSame(this.getClass().getClassLoader(), cl);
    }

    // ----------------------------------------------------------------------
    // loadClass(String) – ignoreTCL true / false
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCL_True() throws Exception {
        // Force ignoreTCL = true via reflection.
        setStaticBooleanField(Loader.class, "ignoreTCL", true);
        try {
            Class<?> clazz = Loader.loadClass("java.lang.Integer");
            assertEquals(Integer.class, clazz);
        } finally {
            setStaticBooleanField(Loader.class, "ignoreTCL", false);
        }
    }

    @Test
    public void testLoadClass_IgnoreTCL_False_TCLFails_Fallback() throws Exception {
        // Ensure ignoreTCL is false.
        setStaticBooleanField(Loader.class, "ignoreTCL", false);

        // Install a TCL that throws on loadClass.
        ClassLoader exploding = new ExplodingClassLoader();
        Thread.currentThread().setContextClassLoader(exploding);
        try {
            Class<?> clazz = Loader.loadClass("java.lang.Boolean");
            // Should fall back to Class.forName and succeed.
            assertEquals(Boolean.class, clazz);
        } finally {
            // Restore original context class loader.
            Thread.currentThread().setContextClassLoader(ClassLoader.getSystemClassLoader());
        }
    }

    // ----------------------------------------------------------------------
    // Helper to modify private static fields via reflection.
    // ----------------------------------------------------------------------
    private static void setStaticBooleanField(Class<?> targetClass, String fieldName, boolean value) throws Exception {
        Field f = targetClass.getDeclaredField(fieldName);
        f.setAccessible(true);
        // Remove final modifier if present (the fields in Loader are not final but we keep it generic).
        java.lang.reflect.Modifier mod = java.lang.reflect.Modifier.class.getDeclaredField("modifiers");
        mod.setAccessible(true);
        mod.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.setBoolean(null, value);
    }
}
