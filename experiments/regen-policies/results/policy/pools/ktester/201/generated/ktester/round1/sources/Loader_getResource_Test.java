package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Loader_getResource_Test {

    @Mock
    ClassLoader // injected by Mockito
    mockClassLoader;

    private static Stream<Arguments> provideGetResourceArguments() throws MalformedURLException {
        // 1. Normal case – real classloader loads a known resource on the test classpath.
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        // may be null if the file is absent
        URL realUrl = contextCl.getResource("test.properties");
        Arguments normalCase = Arguments.of("test.properties", contextCl, realUrl, "Normal case – resource exists on classpath; should return its URL");
        // 2. Resource not found – returns null.
        Arguments notFound = Arguments.of("nonexistent.txt", contextCl, null, "Resource not found – ClassLoader returns null");
        // 3. Null ClassLoader – should be caught and return null.
        Arguments nullClassLoader = Arguments.of("any.txt", null, null, "Null ClassLoader – NullPointerException is caught, result null");
        // 4. Null resource name – most ClassLoaders throw NPE, caught and return null.
        Arguments nullResource = Arguments.of(null, contextCl, null, "Null resource name – exception swallowed, result null");
        // 5. Empty string as resource – typical CL returns null.
        Arguments emptyString = Arguments.of("", contextCl, null, "Empty resource name – expected null");
        // 6. ClassLoader that throws SecurityException.
        ClassLoader securityExceptionCl = new ClassLoader() {

            @Override
            public URL getResource(String name) {
                throw new SecurityException("access denied");
            }
        };
        Arguments securityEx = Arguments.of("any.txt", securityExceptionCl, null, "ClassLoader throws SecurityException – should be caught, result null");
        // 7. ClassLoader that throws AssertionError.
        ClassLoader assertionErrorCl = new ClassLoader() {

            @Override
            public URL getResource(String name) {
                throw new AssertionError("assertion failed");
            }
        };
        Arguments assertionError = Arguments.of("any.txt", assertionErrorCl, null, "ClassLoader throws AssertionError – caught via Throwable, result null");
        // 8. ClassLoader that throws LinkageError.
        ClassLoader linkageErrorCl = new ClassLoader() {

            @Override
            public URL getResource(String name) {
                throw new LinkageError("linkage problem");
            }
        };
        Arguments linkageError = Arguments.of("any.txt", linkageErrorCl, null, "ClassLoader throws LinkageError – caught via Throwable, result null");
        return Stream.of(normalCase, notFound, nullClassLoader, nullResource, emptyString, securityEx, assertionError, linkageError);
    }

    @Test
    void getResource_returnsUrlWhenClassLoaderFindsResource() throws MalformedURLException {
        // given
        String resourceName = "some/resource.txt";
        URL expectedUrl = new URL("file:/tmp/some/resource.txt");
        when(mockClassLoader.getResource(resourceName)).thenReturn(expectedUrl);
        // when
        URL actual = Loader.getResource(resourceName, mockClassLoader);
        // then
        assertEquals(expectedUrl, actual, "The URL returned by Loader.getResource should match the mock's URL");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    @Test
    void getResource_returnsNullWhenClassLoaderReturnsNull() {
        // given
        String resourceName = "missing/resource.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(null);
        // when
        URL actual = Loader.getResource(resourceName, mockClassLoader);
        // then
        assertNull(actual, "Loader.getResource should return null when the underlying ClassLoader returns null");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    @Test
    void getResource_returnsNullWhenClassLoaderThrowsThrowable() {
        // given
        String resourceName = "problematic/resource.txt";
        when(mockClassLoader.getResource(resourceName)).thenThrow(new RuntimeException("boom"));
        // when
        URL actual = Loader.getResource(resourceName, mockClassLoader);
        // then
        assertNull(actual, "Loader.getResource should swallow any Throwable and return null");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideGetResourceArguments")
    void getResource_variousScenarios(String resource, ClassLoader classLoader, URL expected, String description) {
        // when
        URL actual = Loader.getResource(resource, classLoader);
        // then
        assertEquals(expected, actual, description);
    }
}
