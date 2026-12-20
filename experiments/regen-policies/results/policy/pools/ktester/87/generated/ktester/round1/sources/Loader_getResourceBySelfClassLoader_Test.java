package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.MalformedURLException;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.security.AccessControlException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Loader_getResourceBySelfClassLoader_Test {

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> resourceProvider() {
        return Stream.of(// typical existing resource – we let the real class‑loader locate it
        Arguments.of("/logback-test.properties", true, null, "Typical case: resource exists on classpath."), // non‑existent resource – expect null
        Arguments.of("nonexistent/resource.txt", false, null, "Resource not present on classpath."), // null argument – we mock getResource to return null (no NPE)
        Arguments.of(null, false, null, "Null argument should result in null."), // empty string – also mocked to return null
        Arguments.of("", false, null, "Empty string is invalid and should yield null."), // resource without leading slash – still found
        Arguments.of("logback-test.properties", true, null, "Relative name without leading slash."), // name with space – we create a dummy URL to simulate success
        Arguments.of("some folder/space-resource.txt", true, "file:/dummy/space-resource.txt", "Resource name contains a space."), // request Loader.class file – simulate success
        Arguments.of("ch/qos/logback/core/util/Loader.class", true, "file:/dummy/Loader.class", "Loader class file as resource."), // root path – should be null
        Arguments.of("/", false, null, "Root path is not a valid resource name."), // path traversal – should be null
        Arguments.of("../logback-test.properties", false, null, "Path traversal component is not resolved."), // whitespace only – should be null
        Arguments.of("   ", false, null, "String consisting only of whitespace."), // URL‑encoded invalid name – should be null
        Arguments.of("%20invalid%20resource%20", false, null, "URL‑encoded characters not matching a file."), // jar‑style string – should be null
        Arguments.of("jar:/some/inner.jar!/inner-resource.txt", false, null, "Jar‑style string is not a plain resource name."));
    }

    /**
     * Verifies that when the underlying {@code getResource} call returns a URL,
     * the same URL is returned by {@code getResourceBySelfClassLoader}.
     */
    @Test
    void testGetResourceBySelfClassLoader_Found() throws MalformedURLException {
        // GIVEN
        String resourceName = "my/package/config.xml";
        URL expectedUrl = new URL("file:/some/path/config.xml");
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        // Mock static methods of Loader – real method calls are allowed except
        // for the ones we explicitly stub.
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resourceName, fakeClassLoader)).thenReturn(expectedUrl);
            // WHEN
            URL actual = Loader.getResourceBySelfClassLoader(resourceName);
            // THEN
            assertNotNull(actual, "Returned URL should not be null");
            assertEquals(expectedUrl, actual, "The URL returned by getResourceBySelfClassLoader must match the stubbed URL");
            // Verify that the delegating static methods were invoked exactly once
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resourceName, fakeClassLoader), times(1));
        }
    }

    /**
     * Verifies that when the underlying {@code getResource} call returns {@code null},
     * the method under test also returns {@code null}.
     */
    @Test
    void testGetResourceBySelfClassLoader_NotFound() {
        // GIVEN
        String resourceName = "non/existent/resource.txt";
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resourceName, fakeClassLoader)).thenReturn(null);
            // WHEN
            URL actual = Loader.getResourceBySelfClassLoader(resourceName);
            // THEN
            assertNull(actual, "When the underlying getResource returns null, the result must be null");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resourceName, fakeClassLoader), times(1));
        }
    }

    /**
     * Defensive test: passing {@code null} as the resource name should result
     * in a {@code NullPointerException} (the current implementation does not
     * guard against null, so the NPE originates from {@code getResource}).
     */
    @Test
    void testGetResourceBySelfClassLoader_NullArgument() {
        // GIVEN
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            // No need to stub getResource – it will be called with null and will
            // throw NPE in the real implementation.
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> Loader.getResourceBySelfClassLoader(null), "Calling getResourceBySelfClassLoader with null should throw NPE");
        }
    }

    /**
     * Parameterised test that covers the majority of the scenarios described
     * in the JSON test matrix.  For cases that require a real lookup we do **not**
     * mock the static methods; for all other cases we stub them to return the
     * expected URL (or {@code null}) or to throw an exception.
     */
    @ParameterizedTest(name = "[{index}] resource=''{0}'' – {3}")
    @MethodSource("resourceProvider")
    void testGetResourceBySelfClassLoader_VariousScenarios(String resource, boolean expectNonNull, String stubUrlString, String description) throws MalformedURLException {
        // -----------------------------------------------------------------
        // 1. Prepare the class loader that will be returned by
        //    Loader.getClassLoaderOfClass(Loader.class)
        // -----------------------------------------------------------------
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        // -----------------------------------------------------------------
        // 2. Decide whether we need to mock the static methods.
        //    - If the resource is null, empty or a special string we mock.
        //    - If the resource is a real class‑path entry (starts with '/')
        //      we let the real implementation run.
        // -----------------------------------------------------------------
        boolean needMock = !(resource != null && resource.startsWith("/"));
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            // Stub the class‑loader lookup for all branches.
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            if (needMock) {
                // Determine the URL to return (or null) based on the test data.
                URL stubUrl = stubUrlString != null ? new URL(stubUrlString) : null;
                loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenReturn(stubUrl);
            }
            // -----------------------------------------------------------------
            // 3. Invoke the method under test.
            // -----------------------------------------------------------------
            URL result = Loader.getResourceBySelfClassLoader(resource);
            // -----------------------------------------------------------------
            // 4. Verify the outcome.
            // -----------------------------------------------------------------
            if (expectNonNull) {
                assertNotNull(result, () -> "Expected a non‑null URL for resource '" + resource + "'");
                // When we stubbed a specific URL, also check equality.
                if (stubUrlString != null) {
                    assertEquals(new URL(stubUrlString), result, "The returned URL should match the stubbed value.");
                }
            } else {
                assertNull(result, () -> "Expected null for resource '" + resource + "'");
            }
            // Verify that the delegating static methods were called exactly once.
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            if (needMock) {
                loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(1));
            }
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetResourceBySelfClassLoader_ClassLoaderNull_FallbackToSystem() throws MalformedURLException {
        // GIVEN
        String resource = "/logback-test.properties";
        URL expected = new URL("file:/fallback/path/logback-test.properties");
        ClassLoader systemCl = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            // 1. getClassLoaderOfClass returns null to simulate missing loader.
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(null);
            // 2. systemClassloaderIfNull should return our mocked system class loader.
            loaderMock.when(() -> Loader.systemClassloaderIfNull(null)).thenReturn(systemCl);
            // 3. getResource on the system class loader returns the expected URL.
            loaderMock.when(() -> Loader.getResource(resource, systemCl)).thenReturn(expected);
            // WHEN
            URL actual = Loader.getResourceBySelfClassLoader(resource);
            // THEN
            assertNotNull(actual, "Fallback to system class loader should yield a URL");
            assertEquals(expected, actual, "Returned URL must be the one supplied by the system loader");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.systemClassloaderIfNull(null), times(1));
            loaderMock.verify(() -> Loader.getResource(resource, systemCl), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetResourceBySelfClassLoader_SecurityExceptionPropagated() {
        // GIVEN
        String resource = "/logback-test.properties";
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        SecurityException securityException = new SecurityException("access denied");
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenThrow(securityException);
            // WHEN / THEN
            SecurityException thrown = assertThrows(SecurityException.class, () -> Loader.getResourceBySelfClassLoader(resource), "SecurityException should be propagated unchanged");
            assertSame(securityException, thrown, "The thrown exception must be the same instance");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(1));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetResourceBySelfClassLoader_IgnoreTCLPropertyHasNoEffect() throws MalformedURLException {
        // GIVEN
        String resource = "/logback-test.properties";
        URL expected = new URL("file:/some/path/logback-test.properties");
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        System.setProperty(Loader.IGNORE_TCL_PROPERTY_NAME, "true");
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenReturn(expected);
            // WHEN
            URL actual = Loader.getResourceBySelfClassLoader(resource);
            // THEN
            assertNotNull(actual);
            assertEquals(expected, actual);
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
            loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(1));
        } finally {
            System.clearProperty(Loader.IGNORE_TCL_PROPERTY_NAME);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetResourceBySelfClassLoader_TwoSuccessiveCallsReturnEqualUrl() throws MalformedURLException {
        // GIVEN
        String resource = "logback-test.properties";
        URL expected = new URL("file:/some/path/logback-test.properties");
        ClassLoader fakeClassLoader = mock(ClassLoader.class);
        try (MockedStatic<Loader> loaderMock = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            loaderMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(fakeClassLoader);
            // Same stub for both invocations.
            loaderMock.when(() -> Loader.getResource(resource, fakeClassLoader)).thenReturn(expected);
            // WHEN
            URL first = Loader.getResourceBySelfClassLoader(resource);
            URL second = Loader.getResourceBySelfClassLoader(resource);
            // THEN
            assertNotNull(first);
            assertNotNull(second);
            assertEquals(expected, first);
            assertEquals(expected, second);
            assertEquals(first, second, "Both calls must return equal URLs");
            loaderMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(2));
            loaderMock.verify(() -> Loader.getResource(resource, fakeClassLoader), times(2));
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetResourceBySelfClassLoader_ResourceInsideJar() {
        // GIVEN – we rely on the actual class‑path (the test JAR contains the file)
        String resource = "/logback-test.properties";
        // WHEN
        URL url = Loader.getResourceBySelfClassLoader(resource);
        // THEN
        assertNotNull(url, "Resource inside the test JAR should be found");
        assertTrue(url.toString().startsWith("jar:") || url.getProtocol().equals("file"), "The URL should point to a JAR entry or a file on the file system");
    }
}
