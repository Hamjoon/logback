package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class LoaderTest {

    // ----------------------------------------------------------------------
    // Helper / stub classes
    // ----------------------------------------------------------------------
    /** Minimal stub implementation of the Context interface – only the
     *  methods required for compilation are provided. */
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

    /** ClassLoader that throws a checked IOException from getResources(). */
    private static class IOExceptionThrowingClassLoader extends ClassLoader {
        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new IOException("forced for test");
        }
    }

    /** ClassLoader whose getResource() always throws a RuntimeException. */
    private static class ThrowingClassLoader extends ClassLoader {
        @Override
        public URL getResource(String name) {
            throw new RuntimeException("forced exception");
        }
    }

    /** ClassLoader that simulates a failure when loading a class (throws ClassNotFoundException). */
    private static class FailingClassLoader extends ClassLoader {
        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new ClassNotFoundException("forced failure");
        }
    }

    // ----------------------------------------------------------------------
    // Preserve original static fields so we can restore them after tests
    // ----------------------------------------------------------------------
    private boolean originalIgnoreTCL;
    private boolean originalHasGetClassLoaderPermission;

    @Before
    public void storeOriginalStaticState() throws Exception {
        originalIgnoreTCL = (boolean) getStaticField(Loader.class, "ignoreTCL");
        originalHasGetClassLoaderPermission = (boolean) getStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION");
    }

    @After
    public void restoreOriginalStaticState() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", originalIgnoreTCL);
        setStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", originalHasGetClassLoaderPermission);
    }

    private static Object getStaticField(Class<?> clazz, String name) throws Exception {
        java.lang.reflect.Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    private static void setStaticField(Class<?> clazz, String name, Object value) throws Exception {
        java.lang.reflect.Field f = clazz.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    // ----------------------------------------------------------------------
    // 1. systemClassloaderIfNull
    // ----------------------------------------------------------------------
    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull("Result must never be null", result);
        assertEquals(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader custom = Thread.currentThread().getContextClassLoader();
        ClassLoader result = Loader.systemClassloaderIfNull(custom);
        assertSame(custom, result);
    }

    // ----------------------------------------------------------------------
    // 2. getResources
    // ----------------------------------------------------------------------
    @Test
    public void testGetResources_ExistingResource() throws IOException {
        ClassLoader cl = Loader.class.getClassLoader();
        // java/lang/Object.class is guaranteed to exist in the JRE
        Set<URL> urls = Loader.getResources("java/lang/Object.class", cl);
        assertFalse("Should contain at least one URL", urls.isEmpty());
        for (URL u : urls) {
            assertNotNull(u);
        }
    }

    @Test
    public void testGetResources_NonExistingResource() throws IOException {
        ClassLoader cl = Loader.class.getClassLoader();
        Set<URL> urls = Loader.getResources("non/existent/resource.xyz", cl);
        assertTrue("Result set must be empty for unknown resource", urls.isEmpty());
    }

    @Test(expected = IOException.class)
    public void testGetResources_IOExceptionPropagation() throws IOException {
        ClassLoader cl = new IOExceptionThrowingClassLoader();
        Loader.getResources("any", cl);
    }

    // ----------------------------------------------------------------------
    // 3. getResource
    // ----------------------------------------------------------------------
    @Test
    public void testGetResource_Existing() {
        ClassLoader cl = Loader.class.getClassLoader();
        URL url = Loader.getResource("java/lang/Object.class", cl);
        assertNotNull("URL should be found", url);
    }

    @Test
    public void testGetResource_NonExisting() {
        ClassLoader cl = Loader.class.getClassLoader();
        URL url = Loader.getResource("does/not/exist.xyz", cl);
        assertNull("URL must be null for missing resource", url);
    }

    @Test
    public void testGetResource_ThrowableIsCaught() {
        ClassLoader cl = new ThrowingClassLoader();
        URL url = Loader.getResource("any", cl);
        assertNull("When classloader throws, getResource must return null", url);
    }

    // ----------------------------------------------------------------------
    // 4. getResourceBySelfClassLoader
    // ----------------------------------------------------------------------
    @Test
    public void testGetResourceBySelfClassLoader() {
        URL url = Loader.getResourceBySelfClassLoader("java/lang/Object.class");
        assertNotNull("Should locate resource using Loader's own classloader", url);
    }

    // ----------------------------------------------------------------------
    // 5. getTCL
    // ----------------------------------------------------------------------
    @Test
    public void testGetTCL_Default() {
        ClassLoader expected = Thread.currentThread().getContextClassLoader();
        assertSame(expected, Loader.getTCL());
    }

    @Test
    public void testGetTCL_NullContextClassLoader() {
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            assertNull(Loader.getTCL());
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    // ----------------------------------------------------------------------
    // 6. loadClass(String, Context)
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_WithContext_ValidClass() throws Exception {
        Context ctx = new SimpleContext();
        Class<?> clazz = Loader.loadClass("java.lang.String", ctx);
        assertEquals(String.class, clazz);
    }

    @Test(expected = NullPointerException.class)
    public void testLoadClass_WithContext_NullContext() throws Exception {
        Loader.loadClass("java.lang.String", null);
    }

    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_WithContext_ClassNotFound() throws Exception {
        Context ctx = new SimpleContext();
        Loader.loadClass("com.nonexistent.FooBar", ctx);
    }

    // ----------------------------------------------------------------------
    // 7. getClassLoaderOfObject
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfObject_NonNullObject() {
        Object obj = new Integer(5);
        ClassLoader cl = Loader.getClassLoaderOfObject(obj);
        assertNotNull(cl);
        // Integer is loaded by bootstrap -> loader null -> system loader returned
        assertEquals(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    // ----------------------------------------------------------------------
    // 8. getClassLoaderAsPrivileged
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderAsPrivileged_PermissionGranted() throws Exception {
        // Ensure permission flag is true for this test
        setStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", true);
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNotNull(cl);
        assertSame(Loader.class.getClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderAsPrivileged_PermissionDenied() throws Exception {
        // Simulate a security environment where permission is denied
        setStaticField(Loader.class, "HAS_GET_CLASS_LOADER_PERMISSION", false);
        ClassLoader cl = Loader.getClassLoaderAsPrivileged(Loader.class);
        assertNull("When permission is denied the method must return null", cl);
    }

    // ----------------------------------------------------------------------
    // 9. getClassLoaderOfClass
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfClass_BootstrapClass() {
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        // String is loaded by bootstrap (null) -> system classloader must be returned
        assertEquals(ClassLoader.getSystemClassLoader(), cl);
    }

    @Test
    public void testGetClassLoaderOfClass_NonBootstrap() {
        ClassLoader cl = Loader.getClassLoaderOfClass(Loader.class);
        assertSame(Loader.class.getClassLoader(), cl);
    }

    // ----------------------------------------------------------------------
    // 10. loadClass(String) – branch with ignoreTCL = true
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCL_True() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", true);
        Class<?> clazz = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    // ----------------------------------------------------------------------
    // 11. loadClass(String) – branch with ignoreTCL = false, TCL works
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCL_False_TCLLoads() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", false);
        // Ensure the current TCL can load java.lang.Boolean
        Thread.currentThread().setContextClassLoader(Loader.class.getClassLoader());
        Class<?> clazz = Loader.loadClass("java.lang.Boolean");
        assertEquals(Boolean.class, clazz);
    }

    // ----------------------------------------------------------------------
    // 12. loadClass(String) – ignoreTCL false, TCL is null -> fallback to Class.forName
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCL_False_TCLNull_Fallback() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", false);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(null);
            Class<?> clazz = Loader.loadClass("java.lang.Long");
            assertEquals(Long.class, clazz);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    // ----------------------------------------------------------------------
    // 13. loadClass(String) – ignoreTCL false, TCL throws -> fallback to Class.forName
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCL_False_TCLThrows_Fallback() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", false);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(new FailingClassLoader());
            Class<?> clazz = Loader.loadClass("java.lang.Short");
            assertEquals(Short.class, clazz);
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }

    // ----------------------------------------------------------------------
    // 14. loadClass(String) – class not found (both attempts fail)
    // ----------------------------------------------------------------------
    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_ClassNotFound() throws Exception {
        setStaticField(Loader.class, "ignoreTCL", false);
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(new FailingClassLoader());
            // This class does not exist -> both TCL and Class.forName fail
            Loader.loadClass("com.example.DoesNotExist");
        } finally {
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
