package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.MalformedURLException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Loader_getResource_Test {

    @Mock
    ClassLoader // mock used in the tests
    mockClassLoader;

    /**
     * Simple {@link ClassLoader} that returns a predefined {@link URL}
     * when the requested resource name matches {@code expectedResource}.
     * If the names do not match, {@code null} is returned.
     */
    private static class TestClassLoaderReturningURL extends ClassLoader {

        private final String expectedResource;

        private final URL result;

        TestClassLoaderReturningURL(String expectedResource, URL result) {
            this.expectedResource = expectedResource;
            this.result = result;
        }

        @Override
        public URL getResource(String name) {
            // Use Objects.equals to correctly handle {@code null}
            if (Objects.equals(name, expectedResource)) {
                return result;
            }
            return null;
        }
    }

    /**
     * Simple {@link ClassLoader} that throws a predefined {@link Throwable}
     * when the requested resource name matches {@code expectedResource}.
     * If the names do not match, {@code null} is returned.
     */
    private static class TestClassLoaderThrowingThrowable extends ClassLoader {

        private final String expectedResource;

        private final Throwable toThrow;

        TestClassLoaderThrowingThrowable(String expectedResource, Throwable toThrow) {
            this.expectedResource = expectedResource;
            this.toThrow = toThrow;
        }

        @Override
        public URL getResource(String name) {
            if (Objects.equals(name, expectedResource)) {
                // The method signature does not allow us to throw a checked
                // Throwable, but we can wrap it in an unchecked one.
                if (toThrow instanceof RuntimeException) {
                    throw (RuntimeException) toThrow;
                } else if (toThrow instanceof Error) {
                    throw (Error) toThrow;
                } else {
                    // For checked Throwables we wrap them in a RuntimeException
                    throw new RuntimeException(toThrow);
                }
            }
            return null;
        }
    }

    /**
     * Called before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock is clean before each test
        reset(mockClassLoader);
    }

    /**
     * Supplies the arguments for {@link #getResource_edgeCases}.
     */
    private static Stream<Arguments> resourceProvider() throws MalformedURLException {
        // Helper URLs used in many cases
        URL urlTmp = new URL("file:/tmp/test/resource.txt");
        URL urlNull = new URL("file:/tmp/null.txt");
        URL urlEmpty = new URL("file:/tmp/empty.txt");
        URL urlLeading = new URL("file:/tmp/leading/slash/resource.txt");
        URL urlAny = new URL("file:/tmp/any/resource.txt");
        return Stream.of(// -----------------------------------------------------------------
        // Normal and exceptional paths (as in the original JSON)
        // -----------------------------------------------------------------
        Arguments.of("Resource found – custom loader returns URL", "test/resource.txt", new TestClassLoaderReturningURL("test/resource.txt", urlTmp), urlTmp), Arguments.of("Resource missing – custom loader returns null", "missing/resource.txt", new TestClassLoaderReturningURL("missing/resource.txt", null), null), Arguments.of("ClassLoader throws RuntimeException – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new RuntimeException("boom")), null), Arguments.of("Resource name is null – loader returns URL for null key", null, new TestClassLoaderReturningURL(null, urlNull), urlNull), Arguments.of("ClassLoader is null – NPE is caught and null returned", "any/resource.txt", null, null), // -----------------------------------------------------------------
        // Additional edge cases
        // -----------------------------------------------------------------
        Arguments.of("Empty string as resource name – loader returns URL", "", new TestClassLoaderReturningURL("", urlEmpty), urlEmpty), Arguments.of("Whitespace‑only resource name – loader returns null", "   ", new TestClassLoaderReturningURL("   ", null), null), Arguments.of("ClassLoader throws AssertionError – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new AssertionError("assertion error")), null), Arguments.of("ClassLoader throws NullPointerException – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new NullPointerException("NPE from loader")), null), Arguments.of("Leading slash causes mismatch – loader returns null", "/leading/slash/resource.txt", new TestClassLoaderReturningURL("leading/slash/resource.txt", urlLeading), null), // -----------------------------------------------------------------
        // Additional exception scenarios
        // -----------------------------------------------------------------
        Arguments.of("ClassLoader throws SecurityException – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new SecurityException("security violation")), null), Arguments.of("ClassLoader throws IllegalArgumentException – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new IllegalArgumentException("bad argument")), null), Arguments.of("ClassLoader throws LinkageError – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new LinkageError("linkage error")), null), Arguments.of("ClassLoader throws NoClassDefFoundError – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new NoClassDefFoundError("missing class")), null), Arguments.of("ClassLoader throws raw Throwable – should be swallowed", "any/resource.txt", new TestClassLoaderThrowingThrowable("any/resource.txt", new Throwable("custom throwable")), null));
    }

    /**
     * Verify that Loader.getResource returns the URL supplied by the
     * ClassLoader when the resource is found.
     */
    @Test
    void getResource_returnsUrlWhenFound() throws MalformedURLException {
        // given
        String resourceName = "test/resource.txt";
        URL expectedUrl = new URL("file:/tmp/test/resource.txt");
        when(mockClassLoader.getResource(resourceName)).thenReturn(expectedUrl);
        // when
        URL actual = Loader.getResource(resourceName, mockClassLoader);
        // then
        assertEquals(expectedUrl, actual, "The returned URL should match the one from the ClassLoader");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    /**
     * Verify that Loader.getResource returns {@code null} when the
     * underlying ClassLoader throws any {@link Throwable}.
     */
    @Test
    void getResource_returnsNullWhenClassLoaderThrows() {
        // given
        String resourceName = "any/resource";
        when(mockClassLoader.getResource(resourceName)).thenThrow(new RuntimeException("boom"));
        // when
        URL actual = Loader.getResource(resourceName, mockClassLoader);
        // then
        assertNull(actual, "When the ClassLoader throws, Loader.getResource should return null");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    /**
     * Verify that Loader.getResource returns {@code null} when the
     * ClassLoader simply returns {@code null} (resource not found).
     */
    @Test
    void getResource_returnsNullWhenResourceNotFound() {
        // given
        String resourceName = "nonexistent/file.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(null);
        // when
        URL actual = Loader.getResource(resourceName, mockClassLoader);
        // then
        assertNull(actual, "If the ClassLoader returns null, Loader.getResource should also return null");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    /**
     * Executes all scenarios described in the JSON payload.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>description – a human readable explanation (used only for readability)</li>
     *   <li>resource – the resource name passed to {@code Loader.getResource}</li>
     *   <li>classLoader – the {@link ClassLoader} instance (may be {@code null})</li>
     *   <li>expected – the expected result URL (or {@code null})</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("resourceProvider")
    void getResource_edgeCases(String description, String resource, ClassLoader classLoader, URL expected) {
        // when
        URL actual = Loader.getResource(resource, classLoader);
        // then
        assertEquals(expected, actual, () -> "Scenario failed: " + description);
    }
}