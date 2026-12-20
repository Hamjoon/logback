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
import java.net.MalformedURLException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Vector;
import java.util.Set;
import java.util.HashSet;
import java.security.AccessController;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LoaderTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper classes                                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * A very small {@link Context} implementation that simply returns the
     * system class loader for {@code getClassLoaderOfObject}. All other
     * methods are stubbed out because they are not used by the Loader class.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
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

    /**
     * ClassLoader that can be configured to:
     * <ul>
     *   <li>return a predefined URL for getResource()</li>
     *   <li>throw a Throwable from getResource()</li>
     *   <li>return an enumeration of URLs for getResources()</li>
     *   <li>throw an IOException from getResources()</li>
     * </ul>
     */
    private static class ControllableClassLoader extends ClassLoader {
        private URL resourceToReturn;
        private Throwable throwableToThrow;
        private Enumeration<URL> resourcesEnumeration;
        private IOException ioExceptionToThrow;

        ControllableClassLoader(ClassLoader parent) {
            super(parent);
        }

        void setResource(URL url) { this.resourceToReturn = url; }
        void setThrowable(Throwable t) { this.throwableToThrow = t; }
        void setResourcesEnumeration(Enumeration<URL> e) { this.resourcesEnumeration = e; }
        void setIOException(IOException e) { this.ioExceptionToThrow = e; }

        @Override
        public URL getResource(String name) {
            if (throwableToThrow != null) {
                if (throwableToThrow instanceof RuntimeException) {
                    throw (RuntimeException) throwableToThrow;
                } else if (throwableToThrow instanceof Error) {
                    throw (Error) throwableToThrow;
                } else {
                    // wrap any other Throwable in a RuntimeException
                    throw new RuntimeException(throwableToThrow);
                }
            }
            return resourceToReturn;
        }

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            if (ioExceptionToThrow != null) {
                throw ioExceptionToThrow;
            }
            return resourcesEnumeration != null ? resourcesEnumeration : super.getResources(name);
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            // delegate to parent for simplicity
            return super.loadClass(name);
        }
    }

    private ClassLoader originalTCL;

    @Before
    public void setUp() {
        // Preserve the original Thread Context ClassLoader
        originalTCL = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void tearDown() {
        // Restore original TCL to avoid side‑effects for other tests
        Thread.currentThread().setContextClassLoader(originalTCL);
    }

    /* ---------------------------------------------------------------------- */
    /*  1. List of public methods (extracted from Loader)                      */
    /* ---------------------------------------------------------------------- */
    // public static ClassLoader systemClassloaderIfNull(ClassLoader cl)
    // public static Set<URL> getResources(String resource, ClassLoader classLoader) throws IOException
    // public static URL getResource(String resource, ClassLoader classLoader)
    // public static URL getResourceBySelfClassLoader(String resource)
    // public static ClassLoader getTCL()
    // public static Class<?> loadClass(String clazz, Context context) throws ClassNotFoundException
    // public static ClassLoader getClassLoaderOfObject(Object o)
    // public static ClassLoader getClassLoaderAsPrivileged(final Class<?> clazz)
    // public static ClassLoader getClassLoaderOfClass(final Class<?> clazz)
    // public static Class<?> loadClass(String clazz) throws ClassNotFoundException

    /* ---------------------------------------------------------------------- */
    /*  2. Basic test cases for each public method                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSystemClassloaderIfNull_withNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result should never be null", result);
        assertEquals(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_withNonNull() {
        ClassLoader custom = getClass().getClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame("Should return the same non‑null class loader", custom, result);
    }

    @Test
    public void testGetResources_normalCase() throws IOException {
        URL url1 = new URL("file:/tmp/resource1.txt");
        URL url2 = new URL("file:/tmp/resource2.txt");
        Vector<URL> vec = new Vector<>();
        vec.add(url1);
        vec.add(url2);
        ControllableClassLoader cl = new ControllableClassLoader(getClass().getClassLoader());
        cl.setResourcesEnumeration(vec.elements());

        Set<URL> result = Loader.getResources("any.resource", cl);
        assertEquals(2, result.size());
        assertTrue(result.contains(url1));
        assertTrue(result.contains(url2));
    }

    @Test(expected = IOException.class)
    public void testGetResources_ioException() throws IOException {
        ControllableClassLoader cl = new ControllableClassLoader(getClass().getClassLoader());
        cl.setIOException(new IOException("simulated I/O failure"));
        Loader.getResources("any.resource", cl);
    }

    @Test
    public void testGetResource_normalCase() throws MalformedURLException {
        URL expected = new URL("file:/tmp/expected.txt");
        ControllableClassLoader cl = new ControllableClassLoader(getClass().getClassLoader());
        cl.setResource(expected);

        URL result = Loader.getResource("some.resource", cl);
        assertSame(expected, result);
    }

    @Test
    public void testGetResource_exceptionPathReturnsNull() {
        ControllableClassLoader cl = new ControllableClassLoader(getClass().getClassLoader());
        cl.setThrowable(new RuntimeException("boom"));

        URL result = Loader.getResource("any.resource", cl);
        assertNull("When the underlying loader throws, Loader.getResource should return null", result);
    }

    @Test
    public void testGetResourceBySelfClassLoader_findsOwnClass() {
        // The Loader class file itself should be reachable via its own class loader
        String resourceName = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(resourceName);
        assertNotNull("Loader should be able to locate its own .class file", url);
        assertThat(url.toString(), containsString("Loader.class"));
    }

    @Test
    public void testGetTCL_returnsThreadContextClassLoader() {
        ClassLoader custom = new ControllableClassLoader(getClass().getClassLoader());
        Thread.currentThread().setContextClassLoader(custom);
        assertSame(custom, Loader.getTCL());
    }

    @Test
    public void testLoadClassWithContext_success() throws Exception {
        SimpleContext ctx = new SimpleContext();
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClassWithContext_classNotFound() throws Exception {
        SimpleContext ctx = new SimpleContext();
        Loader.loadClass("non.existent.ClassName", ctx);
    }

    @Test
    public void testGetClassLoaderOfObject_normalCase() {
        ClassLoader cl = Loader.getClassLoaderOfObject(this);
        assertNotNull(cl);
        assertSame(this.getClass().getClassLoader(), cl);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_nullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    @Test
    public void testGetClassLoaderAsPrivileged_returnsLoaderWhenPermitted() {
        // In normal test environment HAS_GET_CLASS_LOADER_PERMISSION should be true
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNotNull("Privileged loader should not be null when permission is granted", cl);
        assertSame(Loader.class.getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_nonBootstrapClass() {
        ClassLoader cl = Loader.getClassLoaderOfClass(this.getClass());
        assertSame(this.getClass().getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_bootstrapClass() {
        // java.lang.String is loaded by the bootstrap class loader (null)
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertEquals(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testLoadClass_ignoreTCL_true_path() throws Exception {
        // Force ignoreTCL to true via reflection
        setStaticBooleanField(Loader.class, "ignoreTCL", true);
        // When ignoreTCL is true, Loader.loadClass delegates directly to Class.forName
        Class<?> clazz = Loader.loadClass("java.util.ArrayList");
        assertEquals(java.util.ArrayList.class, clazz);
        // Reset to default (false) for other tests
        setStaticBooleanField(Loader.class, "ignoreTCL", false);
    }

    @Test
    public void testLoadClass_ignoreTCL_false_fallbackToClassForName() throws Exception {
        // Ensure ignoreTCL is false (default)
        setStaticBooleanField(Loader.class, "ignoreTCL", false);
        // Set a custom TCL that throws when asked to load a class
        ControllableClassLoader badTcl = new ControllableClassLoader(getClass().getClassLoader()) {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new ClassNotFoundException("simulated failure");
            }
        };
        Thread.currentThread().setContextClassLoader(badTcl);

        // Loader should fall back to Class.forName and succeed
        Class<?> clazz = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_classNotFound() throws Exception {
        // Use a non‑existent class name; both TCL and Class.forName will fail
        Loader.loadClass("com.example.DoesNotExist");
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Edge‑case / Exception tests (identified above)                     */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetResources_nullResourceName() throws IOException {
        // Passing null as the resource name should cause the underlying
        // ClassLoader to throw a NullPointerException.
        Loader.getResources(null, getClass().getClassLoader());
    }

    @Test
    public void testGetResource_nullClassLoader() {
        // According to the contract, a null class loader will cause a
        // NullPointerException when getResource is invoked.
        try {
            Loader.getResource("any", null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testGetClassLoaderAsPrivileged_nullArgument() {
        try {
            Loader.getClassLoaderAsPrivileged(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected – the method will attempt to call getClassLoader on a null reference.
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper utilities                                                     */
    /* ---------------------------------------------------------------------- */

    /**
     * Uses reflection to set a private static boolean field.
     *
     * @param clazz the class containing the field
     * @param fieldName the name of the static boolean field
     * @param value the value to set
     */
    private static void setStaticBooleanField(Class<?> clazz, String fieldName, boolean value) throws Exception {
        Field f = clazz.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(null, value);
    }
}
