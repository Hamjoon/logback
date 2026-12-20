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
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Enumeration;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LoaderTest {

    private ClassLoader originalTCL;
    private boolean originalIgnoreTCL;

    @Before
    public void setUp() throws Exception {
        // Preserve original Thread Context ClassLoader
        originalTCL = Thread.currentThread().getContextClassLoader();

        // Preserve original ignoreTCL flag (via reflection)
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        originalIgnoreTCL = f.getBoolean(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore Thread Context ClassLoader
        Thread.currentThread().setContextClassLoader(originalTCL);

        // Restore ignoreTCL flag
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, originalIgnoreTCL);
    }

    // -----------------------------------------------------------------------
    // Helper minimal Context implementation
    // -----------------------------------------------------------------------
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    // -----------------------------------------------------------------------
    // systemClassloaderIfNull
    // -----------------------------------------------------------------------
    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should never be null", result);
        assertEquals(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader cl = this.getClass().getClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(cl);
        assertSame("Should return the same classloader that was passed", cl, result);
    }

    // -----------------------------------------------------------------------
    // getResources
    // -----------------------------------------------------------------------
    @Test
    public void testGetResources_ExistingResource() throws IOException {
        // Use a resource that is guaranteed to exist: the Loader class file itself.
        String resource = "ch/qos/logback/core/util/Loader.class";
        Set<URL> urls = Loader.getResources(resource, Loader.class.getClassLoader());
        assertFalse("Should find at least one URL for existing resource", urls.isEmpty());
        for (URL url : urls) {
            assertNotNull(url);
            assertThat(url.toString(), containsString("Loader.class"));
        }
    }

    @Test
    public void testGetResources_NonExistingResource() throws IOException {
        String resource = "this/does/not/exist.xyz";
        Set<URL> urls = Loader.getResources(resource, Loader.class.getClassLoader());
        assertTrue("Should return empty set for non‑existing resource", urls.isEmpty());
    }

    // -----------------------------------------------------------------------
    // getResource
    // -----------------------------------------------------------------------
    @Test
    public void testGetResource_Found() {
        String resource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResource(resource, Loader.class.getClassLoader());
        assertNotNull("URL should be found", url);
        assertThat(url.toString(), containsString("Loader.class"));
    }

    @Test
    public void testGetResource_ExceptionHandled() {
        // Custom ClassLoader that throws an exception from getResource
        ClassLoader exploding = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                throw new RuntimeException("boom");
            }
        };
        URL result = Loader.getResource("any.name", exploding);
        assertNull("When an exception is thrown, result must be null", result);
    }

    // -----------------------------------------------------------------------
    // getResourceBySelfClassLoader
    // -----------------------------------------------------------------------
    @Test
    public void testGetResourceBySelfClassLoader() {
        String resource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(resource);
        assertNotNull("Should locate resource via self classloader", url);
        assertThat(url.toString(), containsString("Loader.class"));
    }

    // -----------------------------------------------------------------------
    // getTCL
    // -----------------------------------------------------------------------
    @Test
    public void testGetTCL() {
        ClassLoader tcl = Loader.getTCL();
        assertSame("Should be equal to thread's context class loader",
                Thread.currentThread().getContextClassLoader(), tcl);
    }

    // -----------------------------------------------------------------------
    // loadClass(String, Context)
    // -----------------------------------------------------------------------
    @Test
    public void testLoadClass_WithContext() throws ClassNotFoundException {
        Context ctx = new SimpleContext();
        Class<?> clazz = Loader.loadClass("java.lang.Integer", ctx);
        assertEquals(Integer.class, clazz);
    }

    // -----------------------------------------------------------------------
    // getClassLoaderOfObject
    // -----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    @Test
    public void testGetClassLoaderOfObject_ValidObject() {
        String sample = "sample";
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull(cl);
        // For ordinary classes the class loader is the system/application loader
        assertEquals(sample.getClass().getClassLoader(), cl);
    }

    // -----------------------------------------------------------------------
    // isClassLoadable
    // -----------------------------------------------------------------------
    @Test
    public void testIsClassLoadable_Existing() {
        Context ctx = new SimpleContext();
        assertTrue(Loader.isClassLoadable("java.lang.String", ctx));
    }

    @Test
    public void testIsClassLoadable_NonExisting() {
        Context ctx = new SimpleContext();
        assertFalse(Loader.isClassLoadable("com.this.does.NotExist", ctx));
    }

    // -----------------------------------------------------------------------
    // getClassLoaderOfClass
    // -----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfClass_WithAppClass() {
        ClassLoader cl = Loader.getClassLoaderOfClass(LoaderTest.class);
        assertEquals(LoaderTest.class.getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_WithBootstrapClass() {
        // java.lang.String is loaded by the bootstrap classloader (null)
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertNotNull("Bootstrap class should be mapped to system class loader", cl);
        assertEquals(ClassLoader.getSystemClassLoader(), cl);
    }

    // -----------------------------------------------------------------------
    // loadClass(String) – normal path (ignoreTCL = false)
    // -----------------------------------------------------------------------
    @Test
    public void testLoadClass_UsesTCLWhenAvailable() throws Exception {
        // Ensure TCL is the system class loader for this test
        Thread.currentThread().setContextClassLoader(ClassLoader.getSystemClassLoader());

        // reset ignoreTCL to false via reflection
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, false);

        Class<?> clazz = Loader.loadClass("java.lang.Long");
        assertEquals(Long.class, clazz);
    }

    @Test
    public void testLoadClass_FallbackWhenTCLIsNull() throws Exception {
        // Set TCL to null to force fallback
        Thread.currentThread().setContextClassLoader(null);

        // Ensure ignoreTCL is false
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, false);

        Class<?> clazz = Loader.loadClass("java.lang.Boolean");
        assertEquals(Boolean.class, clazz);
    }

    // -----------------------------------------------------------------------
    // loadClass(String) – ignoreTCL = true (force Class.forName)
    // -----------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCLForcesClassForName() throws Exception {
        // Force ignoreTCL = true
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, true);

        // Even if TCL is null, Class.forName should succeed
        Thread.currentThread().setContextClassLoader(null);

        Class<?> clazz = Loader.loadClass("java.util.ArrayList");
        assertEquals(java.util.ArrayList.class, clazz);
    }

    // -----------------------------------------------------------------------
    // Additional sanity check for getResources with Enumeration handling
    // -----------------------------------------------------------------------
    @Test
    public void testGetResources_EnumerationEdgeCase() throws IOException {
        // Use a custom ClassLoader that returns an empty Enumeration
        ClassLoader emptyEnumLoader = new ClassLoader() {
            @Override
            public Enumeration<URL> getResources(String name) {
                return new Enumeration<URL>() {
                    @Override public boolean hasMoreElements() { return false; }
                    @Override public URL nextElement() { throw new IllegalStateException(); }
                };
            }
        };
        Set<URL> result = Loader.getResources("any", emptyEnumLoader);
        assertTrue("Result should be empty when enumeration has no elements", result.isEmpty());
    }
}
