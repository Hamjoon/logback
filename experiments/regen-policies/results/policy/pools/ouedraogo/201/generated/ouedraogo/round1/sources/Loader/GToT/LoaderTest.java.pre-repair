package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Loader}.
 *
 * The test class follows the steps requested:
 *
 * 1. List all public methods (see the comment block at the top).
 * 2. Provide a basic test for each method that checks the normal behaviour.
 * 3. Identify edge‑cases / exception scenarios.
 * 4. Add dedicated tests for those edge‑cases.
 * 5. Merge everything into a single test file.
 *
 * No external mocking frameworks are used – only concrete subclasses
 * (e.g. custom {@link ClassLoader}s) and a minimal {@link Context}
 * implementation defined inside the test class.
 */
public class LoaderTest {

    /* --------------------------------------------------------------------- *
     * 1. Public methods of Loader (extracted from the source)                *
     * --------------------------------------------------------------------- *
     *
     * public static ClassLoader systemClassloaderIfNull(ClassLoader cl)
     * public static Set<URL> getResources(String resource,
     *                                      ClassLoader classLoader) throws IOException
     * public static URL getResource(String resource, ClassLoader classLoader)
     * public static URL getResourceBySelfClassLoader(String resource)
     * public static ClassLoader getTCL()
     * public static Class<?> loadClass(String clazz, Context context) throws ClassNotFoundException
     * public static ClassLoader getClassLoaderOfObject(Object o)
     * public static boolean isClassLoadable(String className, Context context)
     * public static ClassLoader getClassLoaderOfClass(Class<?> clazz)
     * public static Class<?> loadClass(String clazz) throws ClassNotFoundException
     */

    /* --------------------------------------------------------------------- *
     * Helper objects & reflection utilities                                   *
     * --------------------------------------------------------------------- */

    private static final String ORIGINAL_IGNORE_TCL = getIgnoreTCLViaReflection();

    /** Simple {@link Context} implementation – only the methods that are
     *  required by the Loader tests are meaningfully implemented; the rest
     *  throw {@link UnsupportedOperationException}. */
    private static final class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Restores the original value of the private static field {@code ignoreTCL}
     *  after each test that fiddles with it. */
    @After
    public void restoreIgnoreTCL() throws Exception {
        setIgnoreTCLViaReflection(Boolean.parseBoolean(ORIGINAL_IGNORE_TCL));
    }

    /** ------------------------------------------------------------------- *
     * 2. BASIC FUNCTIONALITY TESTS                                         *
     * ------------------------------------------------------------------- */

    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result must not be null", result);
        assertEquals(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader custom = new CustomClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame("Should return the same instance that was passed in", custom, result);
    }

    @Test
    public void testGetResources_NormalCase() throws IOException {
        // java/lang/String.class is guaranteed to be on the classpath at least once.
        Set<URL> urls = Loader.getResources("java/lang/String.class", ClassLoader.getSystemClassLoader());
        assertNotNull(urls);
        assertFalse("At least one URL should be found for java/lang/String.class", urls.isEmpty());
    }

    @Test
    public void testGetResource_NormalCase() {
        URL url = Loader.getResource("java/lang/String.class", ClassLoader.getSystemClassLoader());
        assertNotNull("URL must be non‑null for an existing resource", url);
    }

    @Test
    public void testGetResourceBySelfClassLoader() {
        URL url = Loader.getResourceBySelfClassLoader("java/lang/String.class");
        assertNotNull("URL must be non‑null when using Loader's own classloader", url);
    }

    @Test
    public void testGetTCL() {
        ClassLoader tcl = Loader.getTCL();
        // In a normal JUnit run the thread context classloader is set.
        assertNotNull("Thread Context ClassLoader should be non‑null", tcl);
    }

    @Test
    public void testLoadClass_WithContext_ExistingClass() throws ClassNotFoundException {
        Context ctx = new DummyContext();
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_WithContext_NonExistingClass() throws ClassNotFoundException {
        Context ctx = new DummyContext();
        Loader.loadClass("com.this.does.not.Exist", ctx);
    }

    @Test
    public void testGetClassLoaderOfObject_NormalObject() {
        Object obj = new Object();
        ClassLoader cl = Loader.getClassLoaderOfObject(obj);
        assertNotNull(cl);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    @Test
    public void testIsClassLoadable_ExistingClass() {
        Context ctx = new DummyContext();
        assertTrue("String.class must be loadable", Loader.isClassLoadable("java.lang.String", ctx));
    }

    @Test
    public void testIsClassLoadable_NonExistingClass() {
        Context ctx = new DummyContext();
        assertFalse("Non‑existent class must not be loadable", Loader.isClassLoadable("non.existent.Class", ctx));
    }

    @Test
    public void testGetClassLoaderOfClass_BootstrapClass() {
        // java.lang.String is loaded by the bootstrap classloader → returns null
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertEquals("Bootstrap classloader should be replaced by system classloader",
                ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_NormalClass() {
        ClassLoader cl = Loader.getClassLoaderOfClass(LoaderTest.class);
        assertNotNull(cl);
    }

    @Test
    public void testLoadClass_IgnoreTCL_True() throws Exception {
        // Force ignoreTCL = true via reflection
        setIgnoreTCLViaReflection(true);
        Class<?> clazz = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    @Test
    public void testLoadClass_UseTCL_Successful() throws Exception {
        // Force ignoreTCL = false and set a TCL that can load the class.
        setIgnoreTCLViaReflection(false);
        Thread.currentThread().setContextClassLoader(new CustomClassLoader());

        Class<?> clazz = Loader.loadClass("java.lang.Double");
        assertEquals(Double.class, clazz);
    }

    @Test
    public void testLoadClass_TCLFails_FallbackToClassForName() throws Exception {
        // TCL will throw an exception → Loader must fall back to Class.forName.
        setIgnoreTCLViaReflection(false);
        Thread.currentThread().setContextClassLoader(new FailingClassLoader());

        Class<?> clazz = Loader.loadClass("java.lang.Float");
        assertEquals(Float.class, clazz);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_BothTCLAndClassForNameFail() throws Exception {
        setIgnoreTCLViaReflection(false);
        Thread.currentThread().setContextClassLoader(new FailingClassLoader());

        // This class does not exist, both attempts will fail.
        Loader.loadClass("com.this.DoesNotExist");
    }

    /* ------------------------------------------------------------------- *
     * 3. EDGE‑CASE / EXCEPTION TESTS                                        *
     * ------------------------------------------------------------------- */

    @Test
    public void testGetResource_NullResourceName() {
        URL url = Loader.getResource(null, ClassLoader.getSystemClassLoader());
        assertNull("When resource name is null, Loader should return null (caught exception)", url);
    }

    @Test
    public void testGetResources_EmptyEnumeration() throws IOException {
        ClassLoader emptyCL = new EmptyResourceClassLoader();
        Set<URL> set = Loader.getResources("any.name", emptyCL);
        assertNotNull(set);
        assertTrue("Result set must be empty when the classloader returns no resources", set.isEmpty());
    }

    @Test(expected = IOException.class)
    public void testGetResources_IOExceptionPropagation() throws IOException {
        ClassLoader ioExceptionCL = new IOExceptionThrowingClassLoader();
        Loader.getResources("any.name", ioExceptionCL);
    }

    /* ------------------------------------------------------------------- *
     * 4. SUPPORTING CLASS DEFINITIONS                                        *
     * ------------------------------------------------------------------- */

    /** Simple ClassLoader that delegates to the system loader – used for
     *  the “non‑null” branch of {@code systemClassloaderIfNull}. */
    private static class CustomClassLoader extends ClassLoader {
        CustomClassLoader() { super(ClassLoader.getSystemClassLoader()); }
    }

    /** ClassLoader that pretends to have no resources. */
    private static class EmptyResourceClassLoader extends ClassLoader {
        @Override
        public Enumeration<URL> getResources(String name) {
            return Collections.emptyEnumeration();
        }
    }

    /** ClassLoader that always throws {@link IOException} when {@code getResources}
     *  is invoked – used to verify exception propagation. */
    private static class IOExceptionThrowingClassLoader extends ClassLoader {
        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new IOException("Simulated I/O failure");
        }
    }

    /** ClassLoader whose {@code loadClass} method always throws a {@link RuntimeException}.
     *  This forces the fallback path inside {@link Loader#loadClass(String)}. */
    private static class FailingClassLoader extends ClassLoader {
        @Override
        public Class<?> loadClass(String name) {
            throw new RuntimeException("Forced failure of TCL");
        }
    }

    /* ------------------------------------------------------------------- *
     * 5. REFLECTION HELPERS (to manipulate the private static field)        *
     * ------------------------------------------------------------------- */

    private static boolean getIgnoreTCLViaReflection() {
        try {
            java.lang.reflect.Field f = Loader.class.getDeclaredField("ignoreTCL");
            f.setAccessible(true);
            return f.getBoolean(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setIgnoreTCLViaReflection(boolean value) throws Exception {
        java.lang.reflect.Field f = Loader.class.getDeclaredField("ignoreTCL");
        f.setAccessible(true);
        f.setBoolean(null, value);
    }

    private static void setIgnoreTCLViaReflection(String value) throws Exception {
        boolean bool = Boolean.parseBoolean(value);
        setIgnoreTCLViaReflection(bool);
    }
}
