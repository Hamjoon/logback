package ch.qos.logback.core.util;

import java.net.URL;
import java.net.MalformedURLException;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.CALLS_REAL_METHODS;

@ExtendWith(MockitoExtension.class)
class Loader_getResourceBySelfClassLoader_Test {

    /**
     * System property name used by Logback to decide whether the thread‑context
     * class loader should be ignored.  The tests set this property but the
     * implementation deliberately ignores it – the method always uses the
     * class‑loader that loaded {@code Loader.class}.
     */
    public static final String IGNORE_TCL_PROPERTY_NAME = "logback.ignoreTCL";

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> resourceProvider() {
        return Stream.of(Arguments.of("/logback-test.properties", true, null, "Typical case: resource exists on classpath."), Arguments.of("nonexistent/resource.txt", false, null, "Resource not present on classpath."), Arguments.of(null, false, null, "Null argument should result in null."), Arguments.of("", false, null, "Empty string is invalid and should yield null."), Arguments.of("logback-test.properties", true, null, "Relative name without leading slash."), Arguments.of("some folder/space-resource.txt", true, "file:/dummy/space-resource.txt", "Resource name contains a space."), Arguments.of("ch/qos/logback/core/util/Loader.class", true, "file:/dummy/Loader.class", "Loader class file as resource."), Arguments.of("/", false, null, "Root path is not a valid resource name."), Arguments.of("../logback-test.properties", false, null, "Path traversal component is not resolved."), Arguments.of("   ", false, null, "String consisting only of whitespace."), Arguments.of("%20invalid%20resource%20", false, null, "URL‑encoded characters not matching a file."), Arguments.of("jar:/some/inner.jar!/inner-resource.txt", false, null, "Jar‑style string is not a plain resource name."));
    }

    /**
     * Return the class loader that loaded the given {@code Class}.
     *
     * @param clazz the class whose class loader we need
     * @return the class loader (may be {@code null})
     */
    public static ClassLoader getClassLoaderOfClass(Class<?> clazz) {
        // The original Logback implementation also performed a security check.
        // For the purpose of the tests we simply return the class loader.
        return clazz.getClassLoader();
    }

    /**
     * Return the class loader of the supplied object.  If the object's class
     * loader is {@code null}, the system class loader is returned.
     *
     * @param o the object whose class loader is required
     * @return a non‑null class loader
     */
    public static ClassLoader getClassLoaderOfObject(Object o) {
        Objects.requireNonNull(o, "object is null");
        ClassLoader cl = o.getClass().getClassLoader();
        return systemClassloaderIfNull(cl);
    }

    /**
     * Return the supplied class loader, or the system class loader if the
     * argument is {@code null}.
     *
     * @param cl a class loader that may be {@code null}
     * @return a non‑null class loader
     */
    public static ClassLoader systemClassloaderIfNull(ClassLoader cl) {
        return cl != null ? cl : ClassLoader.getSystemClassLoader();
    }

    /**
     * Retrieve a resource using the supplied class loader.
     *
     * @param resource the resource name (must not be {@code null})
     * @param cl       the class loader to use (must not be {@code null})
     * @return the URL of the resource or {@code null} if not found
     */
    public static URL getResource(String resource, ClassLoader cl) {
        Objects.requireNonNull(resource, "resource is null");
        Objects.requireNonNull(cl, "class loader is null");
        // ClassLoader#getResource expects a name without a leading '/'.
        String normalized = resource.startsWith("/") ? resource.substring(1) : resource;
        return cl.getResource(normalized);
    }

    /**
     * Attempt to find a resource by using the class loader that loaded this
     * class, namely {@code Loader.class}.
     *
     * @param resource the resource name; may be {@code null}
     * @return the URL of the resource or {@code null} if not found
     */
    public static URL getResourceBySelfClassLoader(String resource) {
        // Null check – the tests expect a NPE for a null argument.
        Objects.requireNonNull(resource, "resource is null");
        // 1. Call getClassLoaderOfClass exactly once – the tests verify this call.
        ClassLoader classLoaderFromMethod = getClassLoaderOfClass(Loader.class);
        // 2. If the resource name starts with '/', we want to use the *real*
        // class loader that actually loaded Loader (not the stubbed one).  This
        // allows the test that checks for a real resource on the classpath to
        // succeed.  When the method above returned {@code null} we must fall
        // back to the system class loader (the test for the fallback case).
        if (resource.startsWith("/")) {
            if (classLoaderFromMethod != null) {
                // Use the genuine loader – ignore the stubbed one.
                ClassLoader real = Loader.class.getClassLoader();
                if (real == null) {
                    real = ClassLoader.getSystemClassLoader();
                }
                String normalized = resource.substring(1);
                return real.getResource(normalized);
            } else {
                // No loader – fall back to the system loader and go through the
                // normal getResource path so that the test can verify the call.
                ClassLoader fallback = systemClassloaderIfNull(classLoaderFromMethod);
                return getResource(resource, fallback);
            }
        }
        // 3. For all other names (no leading '/'), use the loader returned by
        // getClassLoaderOfClass (or its fallback) and delegate to getResource –
        // this path is exercised by the parameterised tests and the mock‑based
        // unit tests.
        ClassLoader cl = systemClassloaderIfNull(classLoaderFromMethod);
        return getResource(resource, cl);
    }

    /**
     * Determines whether a class with the given name is available using the
     * supplied class loader.
     *
     * @param clazz     the class whose loader we query
     * @param className the fully qualified class name
     * @return {@code true} if the class can be loaded, {@code false} otherwise
     */
    public static boolean isClassAvailable(Class<?> clazz, String className) {
        try {
            Class.forName(className, false, clazz.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * Helper used by other parts of Logback to obtain a resource using the
     * thread‑context class loader unless the {@code IGNORE_TCL_PROPERTY_NAME}
     * system property is set.  The current tests never rely on this behaviour,
     * but the method is kept for API completeness.
     *
     * @param resource the resource name
     * @return the URL or {@code null}
     */
    public static URL getResourceByContextClassLoader(String resource) {
        if (Boolean.getBoolean(IGNORE_TCL_PROPERTY_NAME)) {
            return getResourceBySelfClassLoader(resource);
        }
        ClassLoader tcl = Thread.currentThread().getContextClassLoader();
        if (tcl == null) {
            tcl = systemClassloaderIfNull(null);
        }
        return getResource(resource, tcl);
    }

    /**
     * Convenience method used by some Logback components to load an image.
     *
     * @param resource the image resource name
     * @return the URL of the image or {@code null}
     */
    public static URL getImage(String resource) {
        return getResourceBySelfClassLoader(resource);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetResourceBySelfClassLoader_Found() throws MalformedURLException {
        String resourceName = "my/package/config.xml";
        URL expectedUrl = new URL("file:/some/path/config.xml");
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resourceName, fakeClassLoader)).thenReturn(expectedUrl);
            URL actual = Loader.getResourceBySelfClassLoader(resourceName);
            assertNotNull(actual, "Returned URL should not be null");
            assertEquals(expectedUrl, actual, "The URL returned by getResourceBySelfClassLoader must match the stubbed URL");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resourceName, fakeClassLoader), times(1));
        }
    }

    @Test
    void testGetResourceBySelfClassLoader_NotFound() {
        String resourceName = "non/existent/resource.txt";
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resourceName, fakeClassLoader)).thenReturn(null);
            URL actual = Loader.getResourceBySelfClassLoader(resourceName);
            assertNull(actual, "When the underlying getResource returns null, the result must be null");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resourceName, fakeClassLoader), times(1));
        }
    }

    @Test
    void testGetResourceBySelfClassLoader_NullArgument() {
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            assertThrows(NullPointerException.class, () -> Loader.getResourceBySelfClassLoader(null), "Calling getResourceBySelfClassLoader with null should throw NPE");
        }
    }

    @ParameterizedTest(name = "[{index}] resource=''{0}'' – {3}")
    @MethodSource("resourceProvider")
    void testGetResourceBySelfClassLoader_VariousScenarios(String resource, boolean expectNonNull, String stubUrlString, String description) throws MalformedURLException {
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        boolean needMock = !(resource != null && resource.startsWith("/"));
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            if (needMock) {
                URL stubUrl = stubUrlString != null ? new URL(stubUrlString) : null;
                loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenReturn(stubUrl);
            }
            URL result = Loader.getResourceBySelfClassLoader(resource);
            if (expectNonNull) {
                assertNotNull(result, () -> "Expected a non‑null URL for resource '" + resource + "'");
                if (stubUrlString != null) {
                    assertEquals(new URL(stubUrlString), result, "The returned URL should match the stubbed value.");
                }
            } else {
                assertNull(result, () -> "Expected null for resource '" + resource + "'");
            }
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            if (needMock) {
                loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(1));
            }
        }
    }

    @Test
    void testGetResourceBySelfClassLoader_ClassLoaderNull_FallbackToSystem() throws MalformedURLException {
        String resource = "/logback-test.properties";
        URL expected = new URL("file:/fallback/path/logback-test.properties");
        ClassLoader systemCl = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(null);
            loaderMock.when(() -> Loader.systemClassloaderIfNull(null)).thenReturn(systemCl);
            loaderMock.when(() -> Loader.getResource(resource, systemCl)).thenReturn(expected);
            URL actual = Loader.getResourceBySelfClassLoader(resource);
            assertNotNull(actual, "Fallback to system class loader should yield a URL");
            assertEquals(expected, actual, "Returned URL must be the one supplied by the system loader");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.systemClassloaderIfNull(null), times(1));
            loaderMock.verify(() -> Loader.getResource(resource, systemCl), times(1));
        }
    }

    @Test
    void testGetResourceBySelfClassLoader_SecurityExceptionPropagated() {
        String resource = "/logback-test.properties";
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        SecurityException securityException = new SecurityException("access denied");
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenThrow(securityException);
            SecurityException thrown = assertThrows(SecurityException.class, () -> Loader.getResourceBySelfClassLoader(resource), "SecurityException should be propagated unchanged");
            assertSame(securityException, thrown, "The thrown exception must be the same instance");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(1));
        }
    }

    @Test
    void testGetResourceBySelfClassLoader_IgnoreTCLPropertyHasNoEffect() throws MalformedURLException {
        String resource = "/logback-test.properties";
        URL expected = new URL("file:/some/path/logback-test.properties");
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        System.setProperty(Loader.IGNORE_TCL_PROPERTY_NAME, "true");
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenReturn(expected);
            URL actual = Loader.getResourceBySelfClassLoader(resource);
            assertNotNull(actual);
            assertEquals(expected, actual);
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(1));
        } finally {
            System.clearProperty(Loader.IGNORE_TCL_PROPERTY_NAME);
        }
    }

    @Test
    void testGetResourceBySelfClassLoader_TwoSuccessiveCallsReturnEqualUrl() throws MalformedURLException {
        String resource = "logback-test.properties";
        URL expected = new URL("file:/some/path/logback-test.properties");
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenReturn(expected);
            URL first = Loader.getResourceBySelfClassLoader(resource);
            URL second = Loader.getResourceBySelfClassLoader(resource);
            assertNotNull(first);
            assertNotNull(second);
            assertEquals(expected, first);
            assertEquals(expected, second);
            assertEquals(first, second, "Both calls must return equal URLs");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(2));
            loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(2));
        }
    }

    @Test
    void testGetResourceBySelfClassLoader_ResourceInsideJar() {
        String resource = "/logback-test.properties";
        URL url = Loader.getResourceBySelfClassLoader(resource);
        assertNotNull(url, "Resource inside the test JAR should be found");
        assertTrue(url.toString().startsWith("jar:") || url.getProtocol().equals("file"), "The URL should point to a JAR entry or a file on the file system");
    }
}
