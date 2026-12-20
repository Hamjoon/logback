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
    ClassLoader // injected by MockitoExtension
    mockClassLoader;

    @Test
    void getResourcesReturnsAllUrls() throws Exception {
        // GIVEN
        String resourceName = "my/resource.txt";
        URL url1 = new URL("file:/tmp/resource1.txt");
        URL url2 = new URL("file:/tmp/resource2.txt");
        @SuppressWarnings("unchecked")
        Enumeration<URL> mockEnum = mock(Enumeration.class);
        when(mockEnum.hasMoreElements()).thenReturn(true, true, false);
        when(mockEnum.nextElement()).thenReturn(url1, url2);
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnum);
        // WHEN
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);
        // THEN
        Set<URL> expected = new HashSet<>();
        expected.add(url1);
        expected.add(url2);
        assertEquals(expected, result, "The returned set should contain all URLs from the enumeration");
    }

    @Test
    void getResourcesReturnsEmptySetWhenNoResources() throws Exception {
        // GIVEN
        String resourceName = "non/existent.txt";
        @SuppressWarnings("unchecked")
        Enumeration<URL> mockEnum = mock(Enumeration.class);
        when(mockEnum.hasMoreElements()).thenReturn(false);
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnum);
        // WHEN
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);
        // THEN
        assertTrue(result.isEmpty(), "Result should be empty when the enumeration has no elements");
    }

    @Test
    void getResourcesPropagatesIOException() throws Exception {
        // GIVEN
        String resourceName = "any/resource.txt";
        when(mockClassLoader.getResources(resourceName)).thenThrow(new IOException("simulated I/O error"));
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> Loader.getResources(resourceName, mockClassLoader), "IOException should be propagated to the caller");
        assertEquals("simulated I/O error", thrown.getMessage());
    }

    @Test
    void duplicateUrlsAreDeduplicated() throws Exception {
        // GIVEN
        String resourceName = "duplicate/resource.txt";
        URL urlA = new URL("file:/tmp/a.txt");
        URL urlB = new URL("file:/tmp/b.txt");
        @SuppressWarnings("unchecked")
        Enumeration<URL> mockEnum = mock(Enumeration.class);
        // three elements: a, a (duplicate), b
        when(mockEnum.hasMoreElements()).thenReturn(true, true, true, false);
        when(mockEnum.nextElement()).thenReturn(urlA, urlA, urlB);
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnum);
        // WHEN
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);
        // THEN
        Set<URL> expected = new HashSet<>(Arrays.asList(urlA, urlB));
        assertEquals(expected, result, "Duplicate URLs must be removed because the result is a Set");
    }

    @Test
    void nullClassLoaderThrowsNullPointerException() {
        // GIVEN
        String resourceName = "some/resource.txt";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.getResources(resourceName, null), "Passing a null ClassLoader should result in NPE");
    }

    @Test
    void nullResourceNameThrowsNullPointerException() {
        // GIVEN
        String resourceName = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.getResources(resourceName, mockClassLoader), "Passing a null resource name should result in NPE");
    }

    @Test
    void emptyResourceNameIsHandledLikeAnyOtherName() throws Exception {
        // GIVEN
        String resourceName = "";
        URL url = new URL("file:/tmp/empty.txt");
        @SuppressWarnings("unchecked")
        Enumeration<URL> mockEnum = mock(Enumeration.class);
        when(mockEnum.hasMoreElements()).thenReturn(true, false);
        when(mockEnum.nextElement()).thenReturn(url);
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnum);
        // WHEN
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);
        // THEN
        Set<URL> expected = Collections.singleton(url);
        assertEquals(expected, result, "Empty resource name should still return URLs supplied by the ClassLoader");
    }

    @Test
    void classLoaderReturnsNullEnumerationThrowsNullPointerException()throws Exception {
        // GIVEN
        String resourceName = "any/resource.txt";
        when(mockClassLoader.getResources(resourceName)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.getResources(resourceName, mockClassLoader), "A null Enumeration from ClassLoader should cause NPE when accessed");
    }

    @Test
    void enumerationHasMoreElementsThrowsRuntimeException()throws Exception {
        // GIVEN
        String resourceName = "resource/trigger.txt";
        @SuppressWarnings("unchecked")
        Enumeration<URL> mockEnum = mock(Enumeration.class);
        when(mockEnum.hasMoreElements()).thenThrow(new IllegalStateException("boom"));
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnum);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> Loader.getResources(resourceName, mockClassLoader), "Exception from hasMoreElements() must propagate");
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    void enumerationNextElementThrowsRuntimeException()throws Exception {
        // GIVEN
        String resourceName = "resource/trigger.txt";
        @SuppressWarnings("unchecked")
        Enumeration<URL> mockEnum = mock(Enumeration.class);
        // hasMoreElements returns true once, then false (won't be reached)
        when(mockEnum.hasMoreElements()).thenReturn(true);
        // nextElement throws RuntimeException
        when(mockEnum.nextElement()).thenThrow(new RuntimeException("nextBoom"));
        when(mockClassLoader.getResources(resourceName)).thenReturn(mockEnum);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> Loader.getResources(resourceName, mockClassLoader), "Exception from nextElement() must propagate");
        assertEquals("nextBoom", thrown.getMessage());
    }

    @Test
    void classLoaderThrowsSecurityException()throws Exception {
        // GIVEN
        String resourceName = "secure/resource.txt";
        when(mockClassLoader.getResources(resourceName)).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, () -> Loader.getResources(resourceName, mockClassLoader), "SecurityException must propagate unchanged");
        assertEquals("access denied", thrown.getMessage());
    }

    @Test
    void classLoaderThrowsIllegalArgumentExceptionForMalformedName()throws Exception {
        // GIVEN
        String resourceName = "?*invalid|name";
        when(mockClassLoader.getResources(resourceName)).thenThrow(new IllegalArgumentException("bad name"));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> Loader.getResources(resourceName, mockClassLoader), "IllegalArgumentException must propagate unchanged");
        assertEquals("bad name", thrown.getMessage());
    }
}