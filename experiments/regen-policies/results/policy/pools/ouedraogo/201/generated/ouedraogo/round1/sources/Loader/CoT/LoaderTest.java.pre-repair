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
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * JUnit4 test suite for {@link Loader}.
 *
 * The test suite follows the steps requested:
 * 1. List public methods and signatures.
 * 2. Provide basic tests for normal behaviour.
 * 3. Identify edge‑cases / exception scenarios.
 * 4. Provide dedicated tests for those edge cases.
 * 5. Merge everything into a single test class.
 */
public class LoaderTest {

    /* ---------------------------------------------------------------------- */
    /* 1. PUBLIC METHOD SIGNATURES                                            */
    /* ---------------------------------------------------------------------- */
    // public static ClassLoader systemClassloaderIfNull(ClassLoader cl)
    // public static Set<URL> getResources(String resource, ClassLoader classLoader) throws IOException
    // public static URL getResource(String resource, ClassLoader classLoader)
    // public static URL getResourceBySelfClassLoader(String resource)
    // public static ClassLoader getTCL()
    // public static Class<?> loadClass(String clazz, Context context) throws ClassNotFoundException
    // public static ClassLoader getClassLoaderOfObject(Object o)
    // public static boolean isClassLoadable(String className, Context context)
    // public static ClassLoader getClassLoaderOfClass(Class<?> clazz)
    // public static Class<?> loadClass(String clazz) throws ClassNotFoundException

    /* ---------------------------------------------------------------------- */
    /* Helper / Stub implementations                                           */
    /* ---------------------------------------------------------------------- */

    /**
     * Minimal stub implementation of {@link Context}. Only the methods that
     * are required for the tests are meaningfully implemented; the rest are
     * no‑ops or return {@code null}.
     */
    private static class SimpleContext implements Context {

        private final ConcurrentMap<String, Object> objectMap = new ConcurrentHashMap<>();
        private final ConcurrentMap<String, String> propertyMap = new ConcurrentHashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new ConcurrentHashMap<>(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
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

    private ClassLoader originalTCL;

    @Before
    public void saveOriginalTCL() {
        originalTCL = Thread.currentThread().getContextClassLoader();
    }

    @After
    public void restoreOriginalTCL() {
        Thread.currentThread().setContextClassLoader(originalTCL);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull(result);
        assertEquals(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(cl);
        assertSame(cl, result);
    }

    @Test
    public void testGetResources_ExistingResource() throws IOException {
        // Use a known resource that is present in the JRE – META-INF/MANIFEST.MF
        String resource = "META-INF/MANIFEST.MF";
        Set<URL> urls = Loader.getResources(resource, this.getClass().getClassLoader());
        assertNotNull(urls);
        assertFalse(urls.isEmpty());
        for (URL url : urls) {
            assertNotNull(url);
            // Simple sanity check – the URL should end with the resource name
            assertThat(url.toString(), endsWith(resource));
        }
    }

    @Test
    public void testGetResources_NonExistingResource() throws IOException {
        String resource = "this/does/not/exist.xyz";
        Set<URL> urls = Loader.getResources(resource, this.getClass().getClassLoader());
        assertNotNull(urls);
        assertTrue(urls.isEmpty());
    }

    @Test
    public void testGetResource_Found() {
        String resource = "META-INF/MANIFEST.MF";
        URL url = Loader.getResource(resource, this.getClass().getClassLoader());
        assertNotNull(url);
        assertThat(url.toString(), endsWith(resource));
    }

    @Test
    public void testGetResource_NotFound() {
        String resource = "nonexistent.resource";
        URL url = Loader.getResource(resource, this.getClass().getClassLoader());
        assertNull(url);
    }

    @Test
    public void testGetResourceBySelfClassLoader_Found() {
        // Loader class is in the same JAR as META-INF/MANIFEST.MF, reuse that.
        String resource = "META-INF/MANIFEST.MF";
        URL url = Loader.getResourceBySelfClassLoader(resource);
        assertNotNull(url);
        assertThat(url.toString(), endsWith(resource));
    }

    @Test
    public void testGetTCL_ReturnsThreadContextClassLoader() {
        ClassLoader tcl = Loader.getTCL();
        assertSame(Thread.currentThread().getContextClassLoader(), tcl);
    }

    @Test
    public void testLoadClass_WithContext() throws ClassNotFoundException {
        SimpleContext ctx = new SimpleContext();
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    @Test
    public void testGetClassLoaderOfObject_NormalObject() {
        String sample = "sample";
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull(cl);
        assertSame(sample.getClass().getClassLoader(), cl);
    }

    @Test
    public void testIsClassLoadable_ExistingClass() {
        SimpleContext ctx = new SimpleContext();
        assertTrue(Loader.isClassLoadable("java.lang.Integer", ctx));
    }

    @Test
    public void testIsClassLoadable_NonExistingClass() {
        SimpleContext ctx = new SimpleContext();
        assertFalse(Loader.isClassLoadable("com.this.does.NotExist", ctx));
    }

    @Test
    public void testGetClassLoaderOfClass_NonNull() {
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertNotNull(cl);
        assertSame(String.class.getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_NullClassLoader() {
        // Primitive types have a null class loader.
        ClassLoader cl = Loader.getClassLoaderOfClass(int.class);
        assertNotNull(cl);
        assertEquals(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testLoadClass_IgnoreTCL_True() throws Exception {
        // Force ignoreTCL = true via reflection.
        setIgnoreTCL(true);
        Class<?> clazz = Loader.loadClass("java.lang.String");
        assertEquals(String.class, clazz);
    }

    @Test
    public void testLoadClass_IgnoreTCL_False_TCLNull_Fallback() throws Exception {
        // Force ignoreTCL = false and make TCL null.
        setIgnoreTCL(false);
        Thread.currentThread().setContextClassLoader(null);
        Class<?> clazz = Loader.loadClass("java.lang.String");
        assertEquals(String.class, clazz);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. EDGE CASES & EXCEPTION SCENARIOS                                    */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetResources_NullClassLoader_ShouldThrowNPE() throws IOException {
        Loader.getResources("any.resource", null);
    }

    @Test
    public void testGetResource_NullClassLoader_ShouldReturnNull() {
        URL url = Loader.getResource("any.resource", null);
        assertNull(url);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    @Test(expected = NullPointerException.class)
    public void testLoadClass_WithNullContext_ShouldThrowNPE() throws ClassNotFoundException {
        Loader.loadClass("java.lang.String", null);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_NonExistingClass_ShouldThrow() throws ClassNotFoundException {
        Loader.loadClass("com.this.class.DoesNotExist");
    }

    /* ---------------------------------------------------------------------- */
    /* 4. PRIVATE HELPERS                                                       */
    /* ---------------------------------------------------------------------- */

    /**
     * Uses reflection to set the private static field {@code ignoreTCL} in
     * {@link Loader}. This allows the test suite to exercise both branches
     * of {@link Loader#loadClass(String)} without depending on external
     * system properties.
     */
    private static void setIgnoreTCL(boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, value);
    }
}
