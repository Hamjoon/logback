package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class LoaderTest {

    // ----------------------------------------------------------------------
    // Helper methods to manipulate private static fields via reflection
    // ----------------------------------------------------------------------
    private static void setStaticBoolean(String fieldName, boolean value) throws Exception {
        Field f = Loader.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(null, value);
    }

    private static boolean getStaticBoolean(String fieldName) throws Exception {
        Field f = Loader.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(null);
    }

    // ----------------------------------------------------------------------
    // Preserve original static state so tests do not interfere with each other
    // ----------------------------------------------------------------------
    private boolean originalIgnoreTCL;
    private boolean originalHasPermission;

    @Before
    public void captureOriginalStaticState() throws Exception {
        originalIgnoreTCL = getStaticBoolean("ignoreTCL");
        originalHasPermission = getStaticBoolean("HAS_GET_CLASS_LOADER_PERMISSION");
    }

    @After
    public void restoreOriginalStaticState() throws Exception {
        setStaticBoolean("ignoreTCL", originalIgnoreTCL);
        setStaticBoolean("HAS_GET_CLASS_LOADER_PERMISSION", originalHasPermission);
    }

    // ----------------------------------------------------------------------
    // 1. systemClassloaderIfNull
    // ----------------------------------------------------------------------
    @Test
    public void testSystemClassloaderIfNull_WithNull() {
        ClassLoader result = Loader.systemClassloaderIfNull(null);
        assertNotNull(result);
        assertSame(ClassLoader.getSystemClassLoader(), result);
    }

    @Test
    public void testSystemClassloaderIfNull_WithNonNull() {
        ClassLoader custom = new ClassLoader() {};
        assertSame(custom, Loader.systemClassloaderIfNull(custom));
    }

    // ----------------------------------------------------------------------
    // 2. getResources – normal case
    // ----------------------------------------------------------------------
    private static class StubClassLoader extends ClassLoader {
        private final Enumeration<URL> urls;

        StubClassLoader(Enumeration<URL> urls) {
            this.urls = urls;
        }

        @Override
        public Enumeration<URL> getResources(String name) {
            return urls;
        }
    }

    @Test
    public void testGetResources_Normal() throws IOException {
        URL url1 = new URL("file:/tmp/a.txt");
        URL url2 = new URL("file:/tmp/b.txt");
        Enumeration<URL> enumeration = Collections.enumeration(Set.of(url1, url2));
        ClassLoader cl = new StubClassLoader(enumeration);

        Set<URL> result = Loader.getResources("any", cl);
        assertEquals(2, result.size());
        assertTrue(result.contains(url1));
        assertTrue(result.contains(url2));
    }

    // ----------------------------------------------------------------------
    // 2. getResources – IOException propagation
    // ----------------------------------------------------------------------
    private static class IOExceptionClassLoader extends ClassLoader {
        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new IOException("forced");
        }
    }

    @Test(expected = IOException.class)
    public void testGetResources_IOException() throws IOException {
        Loader.getResources("x", new IOExceptionClassLoader());
    }

    // ----------------------------------------------------------------------
    // 3. getResource – happy path
    // ----------------------------------------------------------------------
    private static class SimpleResourceLoader extends ClassLoader {
        private final URL toReturn;

        SimpleResourceLoader(URL toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public URL getResource(String name) {
            return toReturn;
        }
    }

    @Test
    public void testGetResource_Normal() {
        URL expected = LoaderTest.class.getResource("LoaderTest.class");
        ClassLoader cl = new SimpleResourceLoader(expected);
        URL result = Loader.getResource("any", cl);
        assertSame(expected, result);
    }

    // ----------------------------------------------------------------------
    // 3. getResource – throwable swallowed
    // ----------------------------------------------------------------------
    private static class ThrowingResourceLoader extends ClassLoader {
        @Override
        public URL getResource(String name) {
            throw new RuntimeException("boom");
        }
    }

    @Test
    public void testGetResource_ThrowableSwallowed() {
        URL result = Loader.getResource("any", new ThrowingResourceLoader());
        assertNull(result);
    }

    // ----------------------------------------------------------------------
    // 4. getResourceBySelfClassLoader – resource present & missing
    // ----------------------------------------------------------------------
    @Test
    public void testGetResourceBySelfClassLoader_Found() {
        // a resource that is guaranteed to exist: the class file of this test
        URL url = Loader.getResourceBySelfClassLoader("ch/qos/logback/core/util/LoaderTest.class");
        assertNotNull(url);
    }

    @Test
    public void testGetResourceBySelfClassLoader_NotFound() {
        URL url = Loader.getResourceBySelfClassLoader("non‑existent‑resource‑xyz.txt");
        assertNull(url);
    }

    // ----------------------------------------------------------------------
    // 5. getTCL
    // ----------------------------------------------------------------------
    @Test
    public void testGetTCL_ReturnsThreadContext() {
        ClassLoader custom = new ClassLoader() {};
        Thread.currentThread().setContextClassLoader(custom);
        assertSame(custom, Loader.getTCL());
    }

    // ----------------------------------------------------------------------
    // 6. loadClass(String, Context)
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_WithContext() throws ClassNotFoundException {
        Context mockContext = Mockito.mock(Context.class);
        // The class loader of the mock is the same as the test class loader,
        // which can load java.util.ArrayList.
        Class<?> clazz = Loader.loadClass("java.util.ArrayList", mockContext);
        assertEquals(java.util.ArrayList.class, clazz);
    }

    @Test(expected = NullPointerException.class)
    public void testLoadClass_WithNullContext_ShouldThrow() throws ClassNotFoundException {
        Loader.loadClass("java.util.ArrayList", null);
    }

    // ----------------------------------------------------------------------
    // 7. getClassLoaderOfObject
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfObject_Normal() {
        String sample = "sample";
        ClassLoader cl = Loader.getClassLoaderOfObject(sample);
        assertNotNull(cl);
        assertSame(sample.getClass().getClassLoader(), cl);
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassLoaderOfObject_NullArgument() {
        Loader.getClassLoaderOfObject(null);
    }

    // ----------------------------------------------------------------------
    // 8. getClassLoaderAsPrivileged
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderAsPrivileged_NoPermission() throws Exception {
        // Force permission flag to false
        setStaticBoolean("HAS_GET_CLASS_LOADER_PERMISSION", false);
        ClassLoader result = Loader.getClassLoaderAsPrivileged(String.class);
        assertNull(result);
    }

    @Test
    public void testGetClassLoaderAsPrivileged_WithPermission() throws Exception {
        setStaticBoolean("HAS_GET_CLASS_LOADER_PERMISSION", true);
        ClassLoader result = Loader.getClassLoaderAsPrivileged(String.class);
        assertSame(String.class.getClassLoader(), result);
    }

    // ----------------------------------------------------------------------
    // 9. getClassLoaderOfClass
    // ----------------------------------------------------------------------
    @Test
    public void testGetClassLoaderOfClass_NonNull() {
        ClassLoader cl = Loader.getClassLoaderOfClass(String.class);
        assertNotNull(cl);
        assertSame(String.class.getClassLoader(), cl);
    }

    // Simulate a class whose class loader is null (bootstrap classes). The
    // method should fall back to the system class loader.
    @Test
    public void testGetClassLoaderOfClass_NullUnderlying() {
        ClassLoader cl = Loader.getClassLoaderOfClass(Object.class); // Object is loaded by bootstrap => null
        assertNotNull(cl);
        assertSame(ClassLoader.getSystemClassLoader(), cl);
    }

    // ----------------------------------------------------------------------
    // 10. loadClass(String) – ignoreTCL true (SystemProperty path)
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_IgnoreTCL_True_UsesClassForName() throws Exception {
        setStaticBoolean("ignoreTCL", true);
        Class<?> clazz = Loader.loadClass("java.lang.Integer");
        assertEquals(Integer.class, clazz);
    }

    // ----------------------------------------------------------------------
    // 10. loadClass(String) – ignoreTCL false, TCL works
    // ----------------------------------------------------------------------
    @Test
    public void testLoadClass_TCLWorks() throws Exception {
        setStaticBoolean("ignoreTCL", false);
        ClassLoader originalTCL = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(originalTCL);
            // The TCL can load java.lang.String, so loadClass should succeed on first try.
            Class<?> result = Loader.loadClass("java.lang.String");
            assertEquals(String.class, result);
        } finally {
            Thread.currentThread().setContextClassLoader(originalTCL);
        }
    }

    // ----------------------------------------------------------------------
    // 10. loadClass(String) – ignoreTCL false, TCL throws, fallback to Class.forName
    // ----------------------------------------------------------------------
    private static class FailingTCL extends ClassLoader {
        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            throw new SecurityException("forced failure");
        }
    }

    @Test
    public void testLoadClass_TCLFails_FallbackToClassForName() throws Exception {
        setStaticBoolean("ignoreTCL", false);
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(new FailingTCL());
            Class<?> result = Loader.loadClass("java.lang.Boolean");
            assertEquals(Boolean.class, result);
        } finally {
            Thread.currentThread().setContextClassLoader(previous);
        }
    }

    // ----------------------------------------------------------------------
    // 10. loadClass(String) – class not found
    // ----------------------------------------------------------------------
    @Test(expected = ClassNotFoundException.class)
    public void testLoadClass_ClassNotFound() throws Exception {
        setStaticBoolean("ignoreTCL", true); // forces Class.forName
        Loader.loadClass("non.existent.ClassNameXYZ");
    }
}
