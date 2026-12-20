package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class Loader_getResources_Test {

    @Mock
    ClassLoader mockClassLoader;

    @Mock
    Enumeration<URL> mockEnumeration;

    /**
     * Returns an empty enumeration.
     */
    private static class EmptyEnumClassLoader extends ClassLoader {

        @Override
        public Enumeration<URL> getResources(String name) {
            return Collections.emptyEnumeration();
        }
    }

    /**
     * Returns an enumeration containing a single URL.
     */
    private static class SingleUrlClassLoader extends ClassLoader {

        private final URL url;

        SingleUrlClassLoader(URL url) {
            this.url = url;
        }

        @Override
        public Enumeration<URL> getResources(String name) {
            return Collections.enumeration(Collections.singletonList(url));
        }
    }

    /**
     * Returns an enumeration over the supplied array of URLs.
     */
    private static class MultiUrlClassLoader extends ClassLoader {

        private final URL[] urls;

        MultiUrlClassLoader(URL[] urls) {
            this.urls = urls;
        }

        @Override
        public Enumeration<URL> getResources(String name) {
            return Collections.enumeration(Arrays.asList(urls));
        }
    }

    /**
     * Throws the supplied IOException when getResources is called.
     */
    private static class ThrowingClassLoader extends ClassLoader {

        private final IOException ioException;

        ThrowingClassLoader(IOException ioException) {
            this.ioException = ioException;
        }

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw ioException;
        }
    }

    /**
     * Enumeration that first returns null then a valid URL.
     */
    private static class NullElementClassLoader extends ClassLoader {

        private final URL url;

        NullElementClassLoader(URL url) {
            this.url = url;
        }

        @Override
        public Enumeration<URL> getResources(String name) {
            List<URL> list = new ArrayList<>();
            list.add(null);
            list.add(url);
            return Collections.enumeration(list);
        }
    }

    /**
     * Throws a SecurityException when getResources is invoked.
     */
    private static class SecurityThrowingClassLoader extends ClassLoader {

        @Override
        public Enumeration<URL> getResources(String name) {
            throw new SecurityException("Access denied");
        }
    }

    /**
     * Returns an enumeration that throws a RuntimeException during iteration.
     */
    private static class BadEnumerationClassLoader extends ClassLoader {

        private final RuntimeException runtimeException;

        BadEnumerationClassLoader(RuntimeException runtimeException) {
            this.runtimeException = runtimeException;
        }

        @Override
        public Enumeration<URL> getResources(String name) {
            return new Enumeration<URL>() {

                @Override
                public boolean hasMoreElements() {
                    throw runtimeException;
                }

                @Override
                public URL nextElement() {
                    throw runtimeException;
                }
            };
        }
    }

    /**
     * Returns null instead of an Enumeration, causing NPE later.
     */
    private static class NullEnumerationClassLoader extends ClassLoader {

        @Override
        public Enumeration<URL> getResources(String name) {
            // deliberately broken
            return null;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockClassLoader, mockEnumeration);
    }

    @Test
    @DisplayName("Should return a Set containing all URLs provided by the ClassLoader")
    void getResources_returnsAllUrls() throws Exception {
        // given
        String resourceName = "my/resource.txt";
        URL url1 = new URL("file:/tmp/resource1.txt");
        URL url2 = new URL("file:/tmp/resource2.txt");
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnumeration);
        // enumeration will return two elements then stop
        when(mockEnumeration.hasMoreElements()).thenReturn(true, true, false);
        when(mockEnumeration.nextElement()).thenReturn(url1, url2);
        // when
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);
        // then
        assertEquals(2, result.size(), "Result set should contain exactly two URLs");
        assertTrue(result.contains(url1), "Result set should contain the first URL");
        assertTrue(result.contains(url2), "Result set should contain the second URL");
        verify(mockClassLoader).getResources(resourceName);
        verify(mockEnumeration, times(3)).hasMoreElements();
        verify(mockEnumeration, times(2)).nextElement();
    }

    @Test
    @DisplayName("Should return an empty Set when the ClassLoader yields no resources")
    void getResources_emptyEnumeration() throws Exception {
        // given
        String resourceName = "nonexistent/resource.txt";
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnumeration);
        when(mockEnumeration.hasMoreElements()).thenReturn(false);
        // when
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);
        // then
        assertTrue(result.isEmpty(), "Result set should be empty when no URLs are found");
        verify(mockClassLoader).getResources(resourceName);
        verify(mockEnumeration).hasMoreElements();
        verify(mockEnumeration, never()).nextElement();
    }

    @Test
    @DisplayName("Should propagate IOException thrown by ClassLoader")
    void getResources_propagatesIOException() throws Exception {
        // given
        String resourceName = "bad/resource.txt";
        IOException ioException = new IOException("Simulated failure");
        when(mockClassLoader.getResources(resourceName)).thenThrow(ioException);
        // when / then
        IOException thrown = assertThrows(IOException.class, () -> Loader.getResources(resourceName, mockClassLoader), "Expected getResources to throw the IOException from ClassLoader");
        assertSame(ioException, thrown, "The thrown exception should be the same instance as the mock");
        verify(mockClassLoader).getResources(resourceName);
    }

    @Test
    @DisplayName("Empty enumeration returned by a custom ClassLoader yields empty Set")
    void getResources_customEmptyEnumClassLoader() throws Exception {
        // given
        String resource = "test.properties";
        ClassLoader cl = new EmptyEnumClassLoader();
        // when
        Set<URL> result = Loader.getResources(resource, cl);
        // then
        assertTrue(result.isEmpty(), "Result should be empty when enumeration has no elements");
    }

    @Test
    @DisplayName("Single URL enumeration is returned as a Set with that URL")
    void getResources_singleUrlClassLoader() throws Exception {
        // given
        String resource = "config.xml";
        URL expected = new URL("file:/tmp/config.xml");
        ClassLoader cl = new SingleUrlClassLoader(expected);
        // when
        Set<URL> result = Loader.getResources(resource, cl);
        // then
        assertEquals(1, result.size(), "Result should contain exactly one URL");
        assertTrue(result.contains(expected), "Result should contain the supplied URL");
    }

    @Test
    @DisplayName("Duplicate URLs are deduplicated by the Set")
    void getResources_duplicateUrlsDeduplicated() throws Exception {
        // given
        String resource = "lib.jar";
        URL url1 = new URL("jar:file:/opt/lib1.jar!/");
        URL url2 = new URL("jar:file:/opt/lib2.jar!/");
        URL duplicate = new URL("jar:file:/opt/lib1.jar!/");
        ClassLoader cl = new MultiUrlClassLoader(new URL[] { url1, url2, duplicate });
        // when
        Set<URL> result = Loader.getResources(resource, cl);
        // then
        assertEquals(2, result.size(), "Duplicate URL should be removed");
        assertTrue(result.contains(url1));
        assertTrue(result.contains(url2));
    }

    @Test
    @DisplayName("IOException from custom ClassLoader is propagated")
    void getResources_throwingClassLoader() {
        // given
        String resource = "missing.txt";
        ClassLoader cl = new ThrowingClassLoader(new IOException("resource not found"));
        // when / then
        IOException ex = assertThrows(IOException.class, () -> Loader.getResources(resource, cl), "Expected IOException to be propagated");
        assertEquals("resource not found", ex.getMessage());
    }

    @Test
    @DisplayName("Passing null ClassLoader results in NullPointerException")
    void getResources_nullClassLoader() {
        // given
        String resource = "any";
        // when / then
        assertThrows(NullPointerException.class, () -> Loader.getResources(resource, null), "Null ClassLoader should cause NPE");
    }

    @Test
    @DisplayName("Passing null resource name results in NullPointerException")
    void getResources_nullResource()throws Exception {
        // given
        ClassLoader cl = new SingleUrlClassLoader(new URL("file:/tmp/any.txt"));
        // when / then
        assertThrows(NullPointerException.class, () -> Loader.getResources(null, cl), "Null resource name should cause NPE");
    }

    @Test
    @DisplayName("Empty string as resource name is accepted and returns the URL")
    void getResources_emptyStringResource() throws Exception {
        // given
        String resource = "";
        URL expected = new URL("file:/tmp/emptyResource.txt");
        ClassLoader cl = new SingleUrlClassLoader(expected);
        // when
        Set<URL> result = Loader.getResources(resource, cl);
        // then
        assertEquals(1, result.size());
        assertTrue(result.contains(expected));
    }

    @Test
    @DisplayName("Enumeration containing a null element results in Set with null and URL")
    void getResources_nullElementInEnumeration() throws Exception {
        // given
        String resource = "test.properties";
        URL url = new URL("file:/tmp/valid.properties");
        ClassLoader cl = new NullElementClassLoader(url);
        // when
        Set<URL> result = Loader.getResources(resource, cl);
        // then
        assertEquals(2, result.size(), "Set should contain both null and the URL");
        assertTrue(result.contains(null));
        assertTrue(result.contains(url));
    }

    @Test
    @DisplayName("Multiple duplicates are deduplicated, leaving three distinct URLs")
    void getResources_multipleDuplicates() throws Exception {
        // given
        String resource = "multiple.jar";
        URL a = new URL("jar:file:/opt/libA.jar!/");
        URL b = new URL("jar:file:/opt/libB.jar!/");
        URL c = new URL("jar:file:/opt/libC.jar!/");
        URL duplicateB = new URL("jar:file:/opt/libB.jar!/");
        ClassLoader cl = new MultiUrlClassLoader(new URL[] { a, b, c, duplicateB });
        // when
        Set<URL> result = Loader.getResources(resource, cl);
        // then
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList(a, b, c)));
    }

    @Test
    @DisplayName("Stress test with 100 distinct URLs")
    void getResources_largeSet() throws Exception {
        // given
        String resource = "largeSet";
        List<URL> urlList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            urlList.add(new URL("file:/tmp/file" + i + ".txt"));
        }
        ClassLoader cl = new MultiUrlClassLoader(urlList.toArray(new URL[0]));
        // when
        Set<URL> result = Loader.getResources(resource, cl);
        // then
        assertEquals(100, result.size(), "All 100 distinct URLs should be present");
        assertTrue(result.containsAll(urlList));
    }

    @Test
    @DisplayName("SecurityException thrown by ClassLoader is propagated")
    void getResources_securityException() {
        // given
        String resource = "secure.txt";
        ClassLoader cl = new SecurityThrowingClassLoader();
        // when / then
        SecurityException ex = assertThrows(SecurityException.class, () -> Loader.getResources(resource, cl), "SecurityException should be propagated");
        assertEquals("Access denied", ex.getMessage());
    }

    @Test
    @DisplayName("RuntimeException from Enumeration during iteration is propagated")
    void getResources_runtimeExceptionFromEnumeration() {
        // given
        String resource = "runtime.txt";
        ClassLoader cl = new BadEnumerationClassLoader(new RuntimeException("bad enum"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> Loader.getResources(resource, cl), "RuntimeException should be propagated");
        assertEquals("bad enum", ex.getMessage());
    }

    @Test
    @DisplayName("Null Enumeration returned by ClassLoader causes NullPointerException")
    void getResources_nullEnumeration() {
        // given
        String resource = "nullEnum.txt";
        ClassLoader cl = new NullEnumerationClassLoader();
        // when / then
        assertThrows(NullPointerException.class, () -> Loader.getResources(resource, cl), "Null Enumeration should cause NPE");
    }
}