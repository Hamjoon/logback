package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class LoaderTest {

    /** -----------------------------------------------------------------------
     *  Minimal in‑memory implementation of the {@link Context} interface.
     *  Only the methods needed by the tests are meaningfully implemented.
     *  --------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
    }

    @After
    public void tearDown() throws Exception {
        // Reset the private static ignoreTCL flag to its default (false) after each test
        Field ignoreTclField = Loader.class.getDeclaredField("ignoreTCL");
        ignoreTclField.setAccessible(true);
        ignoreTclField.setBoolean(null, false);
    }

    /** --------------------------------------------------------------
     *  systemClassloaderIfNull – null argument should return the system
     *  class loader, non‑null argument should be returned unchanged.
     *  ------------------------------------------------------------ */
    @Test
    public void testSystemClassloaderIfNull() {
        ClassLoader system = ClassLoader.getSystemClassLoader();

        // null → system
        assertSame(system, Loader.systemClassloaderIfNull(null));

        // non‑null → same instance
        ClassLoader custom = Thread.currentThread().getContextClassLoader();
        assertSame(custom, Loader.systemClassloaderIfNull(custom));
    }

    /** --------------------------------------------------------------
     *  getResources – should collect all URLs for a known resource.
     *  Uses Loader.class itself which is guaranteed to be on the classpath.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetResources() throws IOException {
        String resource = Loader.class.getName().replace('.', '/') + ".class";
        Set<URL> urls = Loader.getResources(resource, Loader.class.getClassLoader());

        // At least one URL must be present and it must point to a .class file
        assertFalse(urls.isEmpty());
        for (URL u : urls) {
            assertTrue(u.toString().endsWith(".class"));
        }
    }

    /** --------------------------------------------------------------
     *  getResource – normal lookup and handling of a thrown exception.
     *  The second part uses a deliberately broken ClassLoader that throws
     *  an Error when getResource is called.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetResource() {
        // normal case – resource exists
        URL url = Loader.getResource("META-INF/MANIFEST.MF", Loader.class.getClassLoader());
        assertNotNull(url);

        // exceptional case – custom ClassLoader that throws
        ClassLoader badLoader = new ClassLoader() {
            @Override public URL getResource(String name) {
                throw new RuntimeException("boom");
            }
        };
        assertNull(Loader.getResource("any", badLoader));
    }

    /** --------------------------------------------------------------
     *  getResourceBySelfClassLoader – should behave exactly like
     *  getResource(resource, Loader.class.getClassLoader()).
     *  ------------------------------------------------------------ */
    @Test
    public void testGetResourceBySelfClassLoader() {
        String res = "META-INF/MANIFEST.MF";
        URL viaSelf = Loader.getResourceBySelfClassLoader(res);
        URL viaDirect = Loader.getResource(res, Loader.getClassLoaderOfClass(Loader.class));
        assertEquals(viaDirect, viaSelf);
    }

    /** --------------------------------------------------------------
     *  getTCL – returns the thread context class loader which is never null
     *  in normal JDK environments.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetTCL() {
        ClassLoader tcl = Loader.getTCL();
        assertNotNull(tcl);
        assertSame(Thread.currentThread().getContextClassLoader(), tcl);
    }

    /** --------------------------------------------------------------
     *  loadClass(String, Context) – loads a known class using the context's
     *  class loader (which is the system loader in our SimpleContext). The
     *  method must throw ClassNotFoundException for unknown classes.
     *  ------------------------------------------------------------ */
    @Test
    public void testLoadClassWithContext() throws ClassNotFoundException {
        Class<?> clazz = Loader.loadClass("java.lang.String", context);
        assertEquals(String.class, clazz);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClassWithContext_NotFound() throws ClassNotFoundException {
        Loader.loadClass("com.nonexistent.FooBar", context);
    }

    /** --------------------------------------------------------------
     *  getClassLoaderOfObject – null argument must throw NPE,
     *  otherwise returns the class loader of the object's class.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetClassLoaderOfObject() {
        // non‑null object
        String sample = "";
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull(cl);

        // null argument → NPE
        try {
            Loader.getClassLoaderOfObject(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /** --------------------------------------------------------------
     *  isClassLoadable – true for existing class, false for missing class.
     *  ------------------------------------------------------------ */
    @Test
    public void testIsClassLoadable() {
        assertTrue(Loader.isClassLoadable("java.lang.Integer", context));
        assertFalse(Loader.isClassLoadable("does.not.Exist", context));
    }

    /** --------------------------------------------------------------
     *  getClassLoaderOfClass – null class loader is replaced by the system
     *  loader. The test forces a class with a null loader (bootstrap class)
     *  and checks the substitution.
     *  ------------------------------------------------------------ */
    @Test
    public void testGetClassLoaderOfClass() {
        // bootstrap class (String) has null class loader
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertSame(ClassLoader.getSystemClassLoader(), cl);

        // regular class – should return its own loader
        ClassLoader selfCl = Loader.getClassLoaderOfClass(Loader.class);
        assertSame(Loader.class.getClassLoader(), selfCl);
    }

    /** --------------------------------------------------------------
     *  loadClass(String) – two distinct behaviours depending on the static
     *  ignoreTCL flag.
     *
     *  1. When ignoreTCL = true the method must delegate directly to
     *     Class.forName().
     *
     *  2. When ignoreTCL = false the method first tries the thread context
     *     loader, then falls back to Class.forName().
     *
     *  The tests manipulate the private static field via reflection.
     *  ------------------------------------------------------------ */
    @Test
    public void testLoadClassIgnoreTCL_True() throws Exception {
        setIgnoreTCL(true);
        // The class is loadable via the system loader – should succeed
        Class<?> c = Loader.loadClass("java.util.ArrayList");
        assertEquals(ArrayList.class, c);
    }

    @Test
    public void testLoadClassIgnoreTCL_False_TCLHasClass() throws Exception {
        setIgnoreTCL(false);
        // Ensure the Thread Context Loader can find the class (it can)
        Class<?> c = Loader.loadClass("java.util.HashMap");
        assertEquals(HashMap.class, c);
    }

    @Test
    public void testLoadClassIgnoreTCL_False_TCLFails_FallbackWorks() throws Exception {
        setIgnoreTCL(false);
        // Install a TCL that throws a SecurityException on loadClass
        ClassLoader badTcl = new ClassLoader(null) {
            @Override public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new SecurityException("blocked");
            }
        };
        Thread.currentThread().setContextClassLoader(badTcl);
        // The loader should catch the throwable and fallback to Class.forName()
        Class<?> c = Loader.loadClass("java.util.LinkedList");
        assertEquals(LinkedList.class, c);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClassIgnoreTCL_False_NotFoundAnywhere() throws Exception {
        setIgnoreTCL(false);
        // TCL that returns null, then Class.forName also fails
        Thread.currentThread().setContextClassLoader(new ClassLoader(null) {
            @Override public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("none");
            }
        });
        Loader.loadClass("com.missing.DoesNotExist");
    }

    /** --------------------------------------------------------------
     *  Helper that flips the private static ignoreTCL flag.
     *  ------------------------------------------------------------ */
    private static void setIgnoreTCL(boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, value);
    }
}
