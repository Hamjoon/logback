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
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.URL;
import java.util.Enumeration;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link Loader}.
 *
 * The test class deliberately avoids any third‑party mocking frameworks for
 * Logback interfaces – it provides a minimal concrete implementation of
 * {@link Context} that satisfies the contract required by the methods under
 * test.
 *
 * All static fields that influence behaviour (e.g. {@code ignoreTCL} and
 * {@code HAS_GET_CLASS_LOADER_PERMISSION}) are restored after each test to
 * avoid side‑effects.
 */
public class LoaderTest {

    // -------------------------------------------------------------------------
    // Helper – a very small concrete Context implementation
    // -------------------------------------------------------------------------
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "dummy"; }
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

    // -------------------------------------------------------------------------
    // Preserve original static fields so that tests are isolated
    // -------------------------------------------------------------------------
    private Boolean originalIgnoreTCL;
    private Boolean originalHasGetClassLoaderPermission;

    @Before
    public void captureStaticState() throws Exception {
        originalIgnoreTCL = (Boolean) getStaticField(Loader.class, "ignoreTCL");
        originalHasGetClassLoaderPermission = (Boolean) getStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION");
    }

    @After
    public void restoreStaticState() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", originalIgnoreTCL);
        setStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", originalHasGetClassLoaderPermission);
    }

    // -------------------------------------------------------------------------
    // Reflection utilities for private static fields
    // -------------------------------------------------------------------------
    private static Object getStaticField(Class<?> clazz, String name) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    private static void setStaticField(Class<?> clazz, String name, Object value) throws Exception {
        Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    // -------------------------------------------------------------------------
    // Tests for systemClassloaderIfNull
    // -------------------------------------------------------------------------
    @Test
    public void systemClassloaderIfNull_returnsSystemWhenNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull(result);
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void systemClassloaderIfNull_returnsArgumentWhenNotNull() {
        ClassLoader custom = this.getClass().getClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame(custom, result);
    }

    // -------------------------------------------------------------------------
    // Tests for getResources
    // -------------------------------------------------------------------------
    @Test
    public void getResources_findsKnownResource() throws IOException {
        // The manifest is guaranteed to exist in every JAR / class‑path entry.
        String resource = "META-INF/MANIFEST.MF";
        Set<URL> urls = Loader.getResources(resource, this.getClass().getClassLoader());
        assertNotNull(urls);
        assertThat(urls.size(), greaterThanOrEqualTo(1));
        for (URL u : urls) {
            assertNotNull(u);
            assertTrue(u.toString().endsWith(resource));
        }
    }

    @Test(expected = IOException.class)
    public void getResources_propagatesIOExceptionFromBrokenLoader() throws IOException {
        // Create a ClassLoader that deliberately throws IOException
        ClassLoader broken = new ClassLoader() {
            @Override public Enumeration<URL> getResources(String name) throws IOException {
                throw new IOException("boom");
            }
        };
        Loader.getResources("any", broken);
    }

    // -------------------------------------------------------------------------
    // Tests for getResource & getResourceBySelfClassLoader
    // -------------------------------------------------------------------------
    @Test
    public void getResource_returnsUrlWhenPresent() {
        URL url = Loader.getResource("META-INF/MANIFEST.MF", this.getClass().getClassLoader());
        assertNotNull(url);
        assertTrue(url.toString().endsWith("META-INF/MANIFEST.MF"));
    }

    @Test
    public void getResource_returnsNullWhenAbsent() {
        URL url = Loader.getResource("nonexistent.resource.12345", this.getClass().getClassLoader());
        assertNull(url);
    }

    @Test
    public void getResourceBySelfClassLoader_behavesLikeGetResource() {
        URL viaSelf = Loader.getResourceBySelfClassLoader("META-INF/MANIFEST.MF");
        URL direct = Loader.getResource("META-INF/MANIFEST.MF", Loader.getClassLoaderOfClass(Loader.class));
        assertEquals(direct, viaSelf);
    }

    // -------------------------------------------------------------------------
    // Tests for getTCL
    // -------------------------------------------------------------------------
    @Test
    public void getTCL_returnsThreadContextClassLoader() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            ClassLoader custom = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(custom);
            assertSame(custom, Loader.getTCL());
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderOfObject
    // -------------------------------------------------------------------------
    @Test
    public void getClassLoaderOfObject_returnsClassLoaderOfObjectClass() {
        Object obj = new Object();
        ClassLoader cl = Loader.getClassLoaderOfObject(obj);
        assertNotNull(cl);
        // For most applications the system class loader loads Object
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test(expected = NullPointerException.class)
    public void getClassLoaderOfObject_throwsNPEWhenNull() {
        Loader.getClassLoaderOfObject(null);
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderOfClass (including bootstrap class handling)
    // -------------------------------------------------------------------------
    @Test
    public void getClassLoaderOfClass_returnsSystemWhenBootstrapClass() {
        // java.lang.String is loaded by the bootstrap class loader (null)
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void getClassLoaderOfClass_returnsActualWhenNotBootstrap() {
        ClassLoader cl = Loader.getClassLoaderOfClass(LoaderTest.class);
        assertNotNull(cl);
        assertSame(LoaderTest.class.getClassLoader(), cl);
    }

    // -------------------------------------------------------------------------
    // Tests for getClassLoaderAsPrivileged
    // -------------------------------------------------------------------------
    @Test
    public void getClassLoaderAsPrivileged_returnsLoaderWhenPermissionGranted() throws Exception {
        // By default the JVM usually grants "getClassLoader" permission.
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNotNull(cl);
        assertSame(Loader.class.getClassLoader(), cl);
    }

    @Test
    public void getClassLoaderAsPrivileged_returnsNullWhenPermissionDenied() throws Exception {
        // Simulate a security environment where permission is denied.
        setStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", false);
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNull(cl);
    }

    // -------------------------------------------------------------------------
    // Tests for loadClass(String clazz) – both ignoreTCL true & false
    // -------------------------------------------------------------------------
    @Test
    public void loadClass_usesClassForNameWhenIgnoreTCLTrue() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", true);
        Class<?> c = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, c);
    }

    @Test
    public void loadClass_fallsBackToClassForNameWhenTCLIsNull() throws Exception {
        // Ensure ignoreTCL is false so the TCL path is taken.
        setStaticField(Loader.class, "ignoreTCL", false);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            Class<?> c = Loader.loadClass("java.lang.Double");
            assertEquals(Double.class, c);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for loadClass(String clazz, Context) – uses the Context's class loader
    // -------------------------------------------------------------------------
    @Test
    public void loadClassWithContext_usesContextClassLoader() throws Exception {
        DummyContext ctx = new DummyContext();
        // The loader used inside the method is obtained via getClassLoaderOfObject,
        // which delegates to the object's class loader (here: system class loader).
        Class<?> c = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, c);
    }

    // -------------------------------------------------------------------------
    // Additional sanity test for getResources with an empty enumeration
    // -------------------------------------------------------------------------
    @Test
    public void getResources_returnsEmptySetWhenNoMatch() throws IOException {
        ClassLoader emptyEnumCL = new ClassLoader() {
            @Override public Enumeration<URL> getResources(String name) {
                return new Enumeration<URL>() {
                    public boolean hasMoreElements() { return false; }
                    public URL nextElement() { return null; }
                };
            }
        };
        Set<URL> result = Loader.getResources("com.acme.DoesNotExist", emptyEnumCL);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
