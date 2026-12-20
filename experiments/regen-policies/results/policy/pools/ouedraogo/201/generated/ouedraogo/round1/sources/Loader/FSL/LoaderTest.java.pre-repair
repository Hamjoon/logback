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
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Enumeration;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link Loader}.
 *
 * The tests cover:
 * <ul>
 *   <li>systemClassloaderIfNull</li>
 *   <li>getResources</li>
 *   <li>getResource (normal and exceptional paths)</li>
 *   <li>getResourceBySelfClassLoader</li>
 *   <li>getTCL</li>
 *   <li>loadClass(String, Context)</li>
 *   <li>getClassLoaderOfObject</li>
 *   <li>isClassLoadable</li>
 *   <li>getClassLoaderOfClass</li>
 *   <li>loadClass(String) – both ignore‑TCL and TCL‑use branches</li>
 * </ul>
 *
 * No external mocking frameworks are used; all required objects are created
 * with real implementations or simple test‑specific subclasses.
 */
public class LoaderTest {

    /** --------------------------------------------------------------------
     *  Helper: a very small {@link Context} implementation used only for the
     *  {@code loadClass(String, Context)} and {@code getClassLoaderOfObject}
     *  tests.
     * -------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  systemClassloaderIfNull
     * -------------------------------------------------------------------- */
    @Test
    public void testSystemClassloaderIfNull() {
        // null argument → system class loader
        ClassLoader sys = ClassLoader.getSystemClassLoader();
        assertSame(sys, Loader.systemClassloaderIfNull(null));

        // non‑null argument → same instance back
        ClassLoader custom = new ClassLoader() {};
        assertSame(custom, Loader.systemClassloaderIfNull(custom));
    }

    /** --------------------------------------------------------------------
     *  getResources – uses the system class loader to locate its own .class file
     * -------------------------------------------------------------------- */
    @Test
    public void testGetResources() throws IOException {
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        Set<URL> urls = Loader.getResources(resourceName, Loader.class.getClassLoader());

        assertNotNull(urls);
        assertFalse("At least one URL must be found for the class file", urls.isEmpty());

        // All URLs must point to a resource that ends with the expected name
        for (URL u : urls) {
            assertThat(u.toString(), endsWith(resourceName));
        }
    }

    /** --------------------------------------------------------------------
     *  getResource – happy path
     * -------------------------------------------------------------------- */
    @Test
    public void testGetResourceFound() {
        String resource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResource(resource, Loader.class.getClassLoader());
        assertNotNull("Resource should be found", url);
        assertThat(url.toString(), endsWith(resource));
    }

    /** --------------------------------------------------------------------
     *  getResource – resource not present → null
     * -------------------------------------------------------------------- */
    @Test
    public void testGetResourceNotFound() {
        String bogus = "non/existent/ResourceXYZ.xyz";
        URL url = Loader.getResource(bogus, Loader.class.getClassLoader());
        assertNull("Non‑existent resource must yield null", url);
    }

    /** --------------------------------------------------------------------
     *  getResource – class loader throws an exception → null (exception path)
     * -------------------------------------------------------------------- */
    @Test
    public void testGetResourceExceptionPath() {
        ClassLoader exploding = new ClassLoader() {
            @Override
            public URL getResource(String name) {
                throw new RuntimeException("boom");
            }
        };
        URL url = Loader.getResource("any", exploding);
        assertNull("When the loader throws, Loader.getResource must return null", url);
    }

    /** --------------------------------------------------------------------
     *  getResourceBySelfClassLoader – should locate the same resource as above
     * -------------------------------------------------------------------- */
    @Test
    public void testGetResourceBySelfClassLoader() {
        String resource = "ch/qos/logback/core/util/Loader.class";
        URL viaSelf = Loader.getResourceBySelfClassLoader(resource);
        URL viaExplicit = Loader.getResource(resource, Loader.class.getClassLoader());

        assertNotNull(viaSelf);
        assertEquals(viaExplicit, viaSelf);
    }

    /** --------------------------------------------------------------------
     *  getTCL – thread context class loader is never null in normal JDKs
     * -------------------------------------------------------------------- */
    @Test
    public void testGetTCL() {
        ClassLoader tcl = Loader.getTCL();
        assertNotNull("Thread Context ClassLoader should be non‑null", tcl);
    }

    /** --------------------------------------------------------------------
     *  loadClass(String, Context) – loads a known class using the Context's
     *  class loader.
     * -------------------------------------------------------------------- */
    @Test
    public void testLoadClassWithContext() throws ClassNotFoundException {
        Context ctx = new SimpleContext();
        Class<?> clazz = Loader.loadClass("java.lang.Integer", ctx);
        assertEquals(Integer.class, clazz);
    }

    /** --------------------------------------------------------------------
     *  getClassLoaderOfObject – normal object
     * -------------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderOfObject() {
        Context ctx = new SimpleContext();
        ClassLoader cl = Loader.getClassLoaderOfObject(ctx);
        assertNotNull(cl);
        // The loader of the test class (i.e. system) should be the same as the one
        // returned for the Context instance.
        assertSame(Loader.class.getClassLoader(), cl);
    }

    /** --------------------------------------------------------------------
     *  getClassLoaderOfObject – null argument must throw NPE
     * -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    /** --------------------------------------------------------------------
     *  isClassLoadable – present and absent class names
     * -------------------------------------------------------------------- */
    @Test
    public void testIsClassLoadable() {
        Context ctx = new SimpleContext();

        assertTrue("java.lang.String must be loadable", Loader.isClassLoadable("java.lang.String", ctx));
        assertFalse("com.this.does.not.Exist must not be loadable", Loader.isClassLoadable("com.this.does.not.Exist", ctx));
    }

    /** --------------------------------------------------------------------
     *  getClassLoaderOfClass – bootstrap class (null loader) -> system loader
     * -------------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderOfClass_Bootstrap() {
        ClassLoader cl = Loader.getClassLoaderOfClass(Object.class); // Object is loaded by bootstrap => null
        assertNotNull("Bootstrap class should be mapped to system class loader", cl);
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    /** --------------------------------------------------------------------
     *  getClassLoaderOfClass – regular class retains its own loader
     * -------------------------------------------------------------------- */
    @Test
    public void testGetClassLoaderOfClass_Regular() {
        ClassLoader expected = Loader.class.getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(Loader.class);
        assertSame(expected, actual);
    }

    /** --------------------------------------------------------------------
     *  loadClass(String) – normal path (ignoreTCL == false, TCL can load)
     * -------------------------------------------------------------------- */
    @Test
    public void testLoadClass_UsesTCLWhenAllowed() throws ClassNotFoundException {
        // Ensure the static flag is false for this test
        setIgnoreTCL(false);

        Class<?> loaded = Loader.loadClass("java.lang.String");
        assertEquals(String.class, loaded);
    }

    /** --------------------------------------------------------------------
     *  loadClass(String) – ignoreTCL == true forces Class.forName()
     * -------------------------------------------------------------------- */
    @Test
    public void testLoadClass_IgnoreTCL() throws Exception {
        // Flip the private static flag to true via reflection
        setIgnoreTCL(true);

        // Even with a broken TCL we should still get the class because we bypass TCL
        ClassLoader originalTCL = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(new ClassLoader() {
                @Override
                public Class<?> loadClass(String name) throws ClassNotFoundException {
                    throw new SecurityException("TCL disabled");
                }
            });
            Class<?> loaded = Loader.loadClass("java.lang.Integer");
            assertEquals(Integer.class, loaded);
        } finally {
            Thread.currentThread().setContextClassLoader(originalTCL);
            // Restore default flag for other tests
            setIgnoreTCL(false);
        }
    }

    /** --------------------------------------------------------------------
     *  loadClass(String) – when TCL fails, fallback to Class.forName()
     * -------------------------------------------------------------------- */
    @Test
    public void testLoadClass_TCLFailsFallback() throws Exception {
        setIgnoreTCL(false);

        // Install a TCL that throws an exception for every load attempt
        ClassLoader badTCL = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new RuntimeException("simulated failure");
            }
        };
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(badTCL);
            Class<?> loaded = Loader.loadClass("java.lang.Boolean");
            assertEquals(Boolean.class, loaded);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
            setIgnoreTCL(false);
        }
    }

    /** --------------------------------------------------------------------
     *  loadClass(String) – non‑existent class propagates ClassNotFoundException
     * -------------------------------------------------------------------- */
    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_NonExistent() throws ClassNotFoundException {
        setIgnoreTCL(false);
        Loader.loadClass("com.does.not.Exist");
    }

    /** --------------------------------------------------------------------
     *  Helper to manipulate the private static {@code ignoreTCL} flag.
     * -------------------------------------------------------------------- */
    private static void setIgnoreTCL(boolean value) {
        try {
            Field f = Loader.class.getDeclaredField("ignoreTCL");
            f.setAccessible(true);
            f.setBoolean(null, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set ignoreTCL flag via reflection", e);
        }
    }
}
