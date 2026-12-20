package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.MalformedURLException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class Loader_getResource_Test {

    @Mock
    ClassLoader mockClassLoader;

    /**
     * Simple {@link ClassLoader} that returns a predefined {@link URL}
     * when the requested resource name matches the one supplied in the
     * constructor.  If the expected name is {@code null} a
     * {@link NullPointerException} is thrown to mimic the behaviour of the
     * JDK implementation.
     */
    private static class TestClassLoader extends ClassLoader {

        private final String expectedResource;

        private final URL urlToReturn;

        TestClassLoader(String expectedResource, URL urlToReturn) {
            this.expectedResource = expectedResource;
            this.urlToReturn = urlToReturn;
        }

        @Override
        public URL getResource(String name) {
            if (expectedResource == null) {
                // Simulate JDK's NPE when the resource argument is null
                throw new NullPointerException("resource name is null");
            }
            return Objects.equals(expectedResource, name) ? urlToReturn : null;
        }
    }

    /**
     * {@link ClassLoader} that throws a supplied {@link Throwable}
     * (checked, unchecked or {@link Error}) from {@code getResource}.
     * The {@code sneakyThrow} trick allows us to re‑throw a checked
     * exception without declaring it.
     */
    private static class ThrowingClassLoader extends ClassLoader {

        private final Throwable toThrow;

        ThrowingClassLoader(Throwable toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public URL getResource(String name) {
            // Re‑throw the stored throwable preserving its original type.
            sneakyThrow(toThrow);
            // unreachable
            return null;
        }

        @SuppressWarnings("unchecked")
        private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
            // rely on type erasure
            throw (T) t;
        }
    }

    @Test
    void getResource_returnsUrlWhenClassLoaderFindsResource() throws MalformedURLException {
        // GIVEN
        String resourceName = "test/resource.txt";
        URL expectedUrl = new URL("file:/tmp/test/resource.txt");
        when(mockClassLoader.getResource(resourceName)).thenReturn(expectedUrl);
        // WHEN
        URL actualUrl = Loader.getResource(resourceName, mockClassLoader);
        // THEN
        assertEquals(expectedUrl, actualUrl, "The URL returned by Loader.getResource should match the mock's URL");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    @Test
    void getResource_returnsNullWhenClassLoaderThrowsThrowable() {
        // GIVEN
        String resourceName = "unreachable/resource.txt";
        when(mockClassLoader.getResource(resourceName)).thenThrow(new RuntimeException("boom"));
        // WHEN
        URL actualUrl = Loader.getResource(resourceName, mockClassLoader);
        // THEN
        assertNull(actualUrl, "Loader.getResource should return null when the ClassLoader throws any Throwable");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    @Test
    void getResource_returnsNullWhenClassLoaderReturnsNull() {
        // GIVEN
        String resourceName = "nonexistent/resource.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(null);
        // WHEN
        URL actualUrl = Loader.getResource(resourceName, mockClassLoader);
        // THEN
        assertNull(actualUrl, "Loader.getResource should return null when the ClassLoader cannot find the resource");
        verify(mockClassLoader, times(1)).getResource(resourceName);
    }

    @Test
    @DisplayName("Successful resource lookup")
    void successfulResourceLookup() throws MalformedURLException {
        // GIVEN
        String resource = "test.txt";
        URL expected = new URL("file:/tmp/test.txt");
        ClassLoader cl = new TestClassLoader(resource, expected);
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertEquals(expected, actual, "When the ClassLoader finds the resource, the same URL must be returned.");
    }

    @Test
    @DisplayName("Resource not found (null return from ClassLoader)")
    void resourceNotFoundReturnsNull() {
        // GIVEN
        String resource = "missing.txt";
        ClassLoader cl = new TestClassLoader(resource, null);
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "A null return from the ClassLoader must be propagated as null.");
    }

    @Test
    @DisplayName("ClassLoader throws a checked exception (SecurityException)")
    void classLoaderThrowsCheckedException() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new SecurityException("access denied"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "Any Throwable thrown by the ClassLoader must be caught and result in null.");
    }

    @Test
    @DisplayName("ClassLoader is null")
    void classLoaderIsNull() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = null;
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "A null ClassLoader causes a NullPointerException which must be caught, returning null.");
    }

    @Test
    @DisplayName("ClassLoader throws an Error (OutOfMemoryError)")
    void classLoaderThrowsError() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new OutOfMemoryError("oom"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "Errors are also caught and should lead to a null result.");
    }

    @Test
    @DisplayName("Null resource name")
    void nullResourceName() {
        // GIVEN
        String resource = null;
        // The custom loader will throw NPE when resource is null
        ClassLoader cl = new TestClassLoader(null, null);
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "A null resource argument leads to a NullPointerException which must be caught.");
    }

    @Test
    @DisplayName("Empty resource name")
    void emptyResourceName() throws MalformedURLException {
        // GIVEN
        String resource = "";
        URL expected = new URL("file:/tmp/empty.txt");
        ClassLoader cl = new TestClassLoader(resource, expected);
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertEquals(expected, actual, "An empty string is a valid resource name and should be forwarded unchanged.");
    }

    @Test
    @DisplayName("ClassLoader throws RuntimeException")
    void classLoaderThrowsRuntimeException() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new IllegalArgumentException("bad arg"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "RuntimeExceptions are caught and result in null.");
    }

    @Test
    @DisplayName("ClassLoader throws generic Throwable")
    void classLoaderThrowsGenericThrowable() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new Throwable("generic"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "Any Throwable (including plain Throwable) must be caught.");
    }

    @Test
    @DisplayName("ClassLoader throws StackOverflowError")
    void classLoaderThrowsStackOverflowError() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new StackOverflowError("stack overflow"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "StackOverflowError should be caught and result in null.");
    }

    @Test
    @DisplayName("ClassLoader returns jar protocol URL")
    void classLoaderReturnsJarProtocolUrl() throws MalformedURLException {
        // GIVEN
        String resource = "lib.jar";
        URL expected = new URL("jar:file:/tmp/lib.jar!/");
        ClassLoader cl = new TestClassLoader(resource, expected);
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertEquals(expected, actual, "The method must return the URL unchanged regardless of its protocol.");
    }

    @Test
    @DisplayName("Resource name with spaces")
    void resourceNameWithSpaces() throws MalformedURLException {
        // GIVEN
        String resource = "my file.txt";
        URL expected = new URL("file:/tmp/my%20file.txt");
        ClassLoader cl = new TestClassLoader(resource, expected);
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertEquals(expected, actual, "Spaces in the resource name must be handled correctly; the returned URL should be unchanged.");
    }

    @Test
    @DisplayName("ClassLoader throws a checked exception (IOException)")
    void classLoaderThrowsCheckedIOException() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new IOException("IO failure"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "Checked exceptions thrown by a custom ClassLoader must be caught.");
    }

    @Test
    @DisplayName("ClassLoader throws AssertionError")
    void classLoaderThrowsAssertionError() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new AssertionError("assertion failed"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "AssertionError (an Error) must be caught and result in null.");
    }

    @Test
    @DisplayName("ClassLoader throws NullPointerException explicitly")
    void classLoaderThrowsExplicitNullPointerException() {
        // GIVEN
        String resource = "any.txt";
        ClassLoader cl = new ThrowingClassLoader(new NullPointerException("explicit NPE"));
        // WHEN
        URL actual = Loader.getResource(resource, cl);
        // THEN
        assertNull(actual, "Explicit NullPointerException should be caught like any other Throwable.");
    }
}
