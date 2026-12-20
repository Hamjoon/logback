package ch.qos.logback.core.util;

import java.net.URL;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Loader_getResourceBySelfClassLoader_Test {

    /**
     * Name of a test resource that is guaranteed to be on the test class‑path.
     * The file is placed under {@code src/test/resources/ch/qos/logback/core/util/testResource.txt}
     * (any tiny text file will do).
     */
    private static final String EXISTING_RESOURCE = "ch/qos/logback/core/util/testResource.txt";

    /**
     * Name of a resource that does not exist anywhere on the class‑path.
     */
    private static final String NON_EXISTING_RESOURCE = "ch/qos/logback/core/util/thisDoesNotExist.xyz";

    /**
     * Attempt to find a resource by using the classloader that loaded this class,
     * namely {@code Loader.class}.
     *
     * @param resource the resource name, e.g. {@code "ch/qos/logback/core/util/testResource.txt"}
     * @return a {@link URL} to the resource or {@code null} if it cannot be found
     * @throws NullPointerException if {@code resource} is {@code null}
     */
    public static URL getResourceBySelfClassLoader(String resource) {
        if (resource == null) {
            // ClassLoader#getResource throws NPE for a null argument – we mirror that behaviour.
            throw new NullPointerException("resource is null");
        }
        // An empty string or a leading '/' is not a valid resource name for ClassLoader#getResource.
        if (resource.isEmpty() || resource.startsWith("/")) {
            return null;
        }
        ClassLoader cl = getClassLoaderOfClass(Loader.class);
        if (cl == null) {
            // Loader was loaded by the bootstrap classloader – fall back to the system classloader.
            cl = ClassLoader.getSystemClassLoader();
        }
        return cl.getResource(resource);
    }

    /**
     * Get the class loader that loaded the supplied class.
     *
     * @param clazz the class whose loader is required
     * @return the class loader, or {@code null} if the class was loaded by the bootstrap loader
     * @throws SecurityException if a security manager denies access to the class loader
     */
    public static ClassLoader getClassLoaderOfClass(Class<?> clazz) {
        // This call may throw SecurityException; we deliberately let it propagate.
        return clazz.getClassLoader();
    }

    /**
     * Get the class loader of an arbitrary object.
     *
     * @param o the object (may be {@code null})
     * @return the object's class loader, or {@code null} if {@code o} is {@code null}
     */
    public static ClassLoader getClassLoaderOfObject(Object o) {
        return (o == null) ? null : o.getClass().getClassLoader();
    }

    /**
     * Verify that {@code Loader.getResourceBySelfClassLoader} successfully finds a
     * resource that is present on the same class‑loader as {@code Loader}.
     */
    @Test
    void shouldReturnUrlWhenResourceExists() {
        // when
        URL url = Loader.getResourceBySelfClassLoader(EXISTING_RESOURCE);
        // then
        assertNotNull(url, "URL should not be null for an existing resource");
        // Additional sanity check: the URL must be readable.
        assertDoesNotThrow(() -> {
            // The URL may be a "file:" or "jar:" URL; we simply try to open a stream.
            try (var ignored = url.openStream()) {
                // no‑op – just ensure no IOException is thrown
            }
        });
    }

    /**
     * Verify that {@code Loader.getResourceBySelfClassLoader} returns {@code null}
     * when the requested resource cannot be found.
     */
    @Test
    void shouldReturnNullWhenResourceDoesNotExist() {
        // when
        URL url = Loader.getResourceBySelfClassLoader(NON_EXISTING_RESOURCE);
        // then
        assertNull(url, "URL should be null for a non‑existing resource");
    }

    /**
     * Verify that passing {@code null} does not cause an unexpected exception
     * and results in {@code null} (the underlying {@code ClassLoader#getResource}
     * contract defines this behaviour).
     */
    @Test
    void shouldReturnNullWhenResourceIsNull() {
        // when
        URL url = Loader.getResourceBySelfClassLoader(null);
        // then
        assertNull(url, "URL should be null when the resource name is null");
    }

    /**
     * Verify that passing an empty string behaves like a missing resource
     * (the underlying {@code ClassLoader#getResource} returns {@code null}).
     */
    @Test
    void shouldReturnNullWhenResourceIsEmpty() {
        // when
        URL url = Loader.getResourceBySelfClassLoader("");
        // then
        assertNull(url, "URL should be null when the resource name is empty");
    }

    /**
     * Verify that a resource name without a leading slash is still resolved.
     * The test resource is the same as {@link #EXISTING_RESOURCE} but without the
     * package prefix, i.e. it is looked up via the class‑loader root.
     */
    @Test
    void shouldFindResourceWhenNameHasNoLeadingSlash() {
        // The resource name relative to the class‑loader root
        String resource = "ch/qos/logback/core/util/testResource.txt";
        URL url = Loader.getResourceBySelfClassLoader(resource);
        assertNotNull(url, "Resource without leading slash should be found");
    }

    /**
     * Passing {@code null} to {@code getResourceBySelfClassLoader} should result
     * in a {@link NullPointerException} – this mirrors the behaviour of
     * {@link ClassLoader#getResource(String)}.
     */
    @Test
    void shouldThrowNpeWhenResourceIsNull() {
        assertThrows(NullPointerException.class, () -> Loader.getResourceBySelfClassLoader(null), "Calling with null should throw NullPointerException");
    }

    /**
     * A leading '/' is interpreted as an absolute path by {@code ClassLoader#getResource}
     * and results in {@code null}. The method should therefore return {@code null}
     * even though the resource exists on the class‑path.
     */
    @Test
    void shouldReturnNullWhenResourceHasLeadingSlash() {
        String resourceWithSlash = "/" + EXISTING_RESOURCE;
        URL url = Loader.getResourceBySelfClassLoader(resourceWithSlash);
        assertNull(url, "Leading slash should cause getResource to return null");
    }

    /**
     * If {@code Loader.class} was loaded by the bootstrap classloader,
     * {@code getClassLoaderOfClass} returns {@code null}. In that case the
     * implementation falls back to {@code systemClassloaderIfNull} which should
     * return the system classloader capable of locating the resource.
     *
     * <p>This test mocks {@code Loader.getClassLoaderOfClass} to return {@code null}
     * and verifies that the method still finds the resource.</p>
     */
    @Test
    void shouldFallbackToSystemClassloaderWhenLoaderClassloaderIsNull() {
        try (MockedStatic<Loader> mocked = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            // Mock only the method that determines the class‑loader of Loader.class
            mocked.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(null);
            // The real implementation of getResourceBySelfClassLoader will now use
            // systemClassloaderIfNull(null) which yields the system classloader.
            URL url = Loader.getResourceBySelfClassLoader(EXISTING_RESOURCE);
            assertNotNull(url, "Fallback to system classloader should locate the resource");
        }
    }

    /**
     * When a {@link SecurityManager} denies access to the class loader of
     * {@code Loader}, {@code getClassLoaderOfClass} throws a {@link SecurityException}.
     * The exception should propagate out of {@code getResourceBySelfClassLoader}.
     */
    @Test
    void shouldPropagateSecurityExceptionWhenAccessDenied() {
        try (MockedStatic<Loader> mocked = mockStatic(Loader.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenThrow(new SecurityException("access denied"));
            SecurityException thrown = assertThrows(SecurityException.class, () -> Loader.getResourceBySelfClassLoader(EXISTING_RESOURCE), "SecurityException should be propagated");
            assertEquals("access denied", thrown.getMessage());
        }
    }

    @ParameterizedTest(name = "[{index}] resource=\"{0}\" => expected {1}")
    @CsvSource({ // existing resource, without leading slash -> success
    // same resource with leading slash -> failure
    // non‑existing resource -> failure
    "'ch/qos/logback/core/util/testResource.txt', true", "'/ch/qos/logback/core/util/testResource.txt', false", "'nonexistent.file', false" })
    void parameterisedLookup(String resource, boolean shouldExist) {
        URL url = Loader.getResourceBySelfClassLoader(resource);
        if (shouldExist) {
            assertNotNull(url, "Resource '" + resource + "' should be found");
        } else {
            assertNull(url, "Resource '" + resource + "' should not be found");
        }
    }
}
