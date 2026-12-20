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
    ClassLoader // mock of the ClassLoader passed to the method
    classLoader;

    @Mock
    Enumeration<URL> // mock of the Enumeration returned by ClassLoader#getResources
    enumeration;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mocks before each test (MockitoExtension does this automatically,
        // but explicit reset makes the intent clear)
        reset(classLoader, enumeration);
    }

    @Test
    void getResources_returnsAllUrls() throws Exception {
        // GIVEN
        URL url1 = new URL("http://example.com/resource1");
        URL url2 = new URL("http://example.com/resource2");
        when(classLoader.getResources("my/resource")).thenReturn(enumeration);
        // enumeration will report two elements then finish
        when(enumeration.hasMoreElements()).thenReturn(true, true, false);
        when(enumeration.nextElement()).thenReturn(url1, url2);
        // WHEN
        Set<URL> result = Loader.getResources("my/resource", classLoader);
        // THEN
        assertEquals(2, result.size(), "Result set should contain exactly two URLs");
        assertTrue(result.contains(url1), "Result set should contain url1");
        assertTrue(result.contains(url2), "Result set should contain url2");
        // Verify interaction order (optional but helpful)
        verify(classLoader).getResources("my/resource");
        verify(enumeration, times(3)).hasMoreElements();
        verify(enumeration, times(2)).nextElement();
    }

    @Test
    void getResources_whenNoResources_returnsEmptySet() throws Exception {
        // GIVEN
        when(classLoader.getResources("empty/resource")).thenReturn(enumeration);
        when(enumeration.hasMoreElements()).thenReturn(false);
        // WHEN
        Set<URL> result = Loader.getResources("empty/resource", classLoader);
        // THEN
        assertTrue(result.isEmpty(), "Result should be an empty set when no URLs are found");
        verify(classLoader).getResources("empty/resource");
        verify(enumeration).hasMoreElements();
        verify(enumeration, never()).nextElement();
    }

    @Test
    void getResources_propagatesIOException() throws Exception {
        // GIVEN
        IOException ioException = new IOException("simulated failure");
        when(classLoader.getResources("bad/resource")).thenThrow(ioException);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> Loader.getResources("bad/resource", classLoader), "IOException should be propagated from ClassLoader#getResources");
        assertSame(ioException, thrown, "The thrown exception should be the same instance that was simulated");
    }

    @Test
    @DisplayName("Single resource found – set contains exactly one URL")
    void getResources_singleResource() throws Exception {
        // GIVEN
        URL expected = new URL("file:/tmp/logback.xml");
        Enumeration<URL> realEnum = Collections.enumeration(Collections.singletonList(expected));
        when(classLoader.getResources("logback.xml")).thenReturn(realEnum);
        // WHEN
        Set<URL> result = Loader.getResources("logback.xml", classLoader);
        // THEN
        assertEquals(1, result.size(), "Set should contain exactly one URL");
        assertTrue(result.contains(expected), "Set should contain the expected URL");
    }

    @Test
    @DisplayName("Multiple resources with duplicates – duplicates are eliminated")
    void getResources_multipleResourcesWithDuplicates() throws Exception {
        // GIVEN
        URL urlA = new URL("jar:file:/app/lib/a.jar!/META-INF/services/com.example.Service");
        URL urlB = new URL("jar:file:/app/lib/b.jar!/META-INF/services/com.example.Service");
        // third element is a duplicate of urlA
        List<URL> list = Arrays.asList(urlA, urlB, urlA);
        Enumeration<URL> realEnum = Collections.enumeration(list);
        when(classLoader.getResources("META-INF/services/com.example.Service")).thenReturn(realEnum);
        // WHEN
        Set<URL> result = Loader.getResources("META-INF/services/com.example.Service", classLoader);
        // THEN
        assertEquals(2, result.size(), "Duplicate URLs should be removed, leaving two distinct entries");
        assertTrue(result.contains(urlA), "Result should contain urlA");
        assertTrue(result.contains(urlB), "Result should contain urlB");
    }

    @Test
    @DisplayName("Null ClassLoader – NullPointerException is thrown")
    void getResources_nullClassLoader() {
        // GIVEN
        String resource = "any.txt";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.getResources(resource, null), "Passing a null ClassLoader should result in NullPointerException");
    }

    @Test
    @DisplayName("Null resource name – NullPointerException is thrown")
    void getResources_nullResource() throws Exception {
        // GIVEN
        when(classLoader.getResources(null)).thenThrow(new NullPointerException("resource is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Loader.getResources(null, classLoader), "Passing a null resource name should propagate NullPointerException");
    }

    @Test
    @DisplayName("Empty string resource – returns empty set")
    void getResources_emptyStringResource() throws Exception {
        // GIVEN
        Enumeration<URL> emptyEnum = Collections.emptyEnumeration();
        when(classLoader.getResources("")).thenReturn(emptyEnum);
        // WHEN
        Set<URL> result = Loader.getResources("", classLoader);
        // THEN
        assertTrue(result.isEmpty(), "Empty resource name should yield an empty set");
    }

    @Test
    @DisplayName("Resource name with leading slash – same result as without slash")
    void getResources_resourceWithLeadingSlash() throws Exception {
        // GIVEN
        URL expected = new URL("file:/tmp/logback.xml");
        Enumeration<URL> realEnum = Collections.enumeration(Collections.singletonList(expected));
        when(classLoader.getResources("/logback.xml")).thenReturn(realEnum);
        // WHEN
        Set<URL> result = Loader.getResources("/logback.xml", classLoader);
        // THEN
        assertEquals(1, result.size(), "Set should contain exactly one URL");
        assertTrue(result.contains(expected), "Set should contain the expected URL");
    }

    @Test
    @DisplayName("Enumeration contains a null URL – null element is added to the set")
    void getResources_enumerationContainsNull() throws Exception {
        // GIVEN
        List<URL> list = Collections.singletonList(null);
        Enumeration<URL> realEnum = Collections.enumeration(list);
        when(classLoader.getResources("nullable.resource")).thenReturn(realEnum);
        // WHEN
        Set<URL> result = Loader.getResources("nullable.resource", classLoader);
        // THEN
        assertEquals(1, result.size(), "Set should contain a single element (null)");
        assertTrue(result.contains(null), "Set should contain the null URL");
    }

    @Test
    @DisplayName("RuntimeException (SecurityException) is propagated")
    void getResources_propagatesSecurityException() throws Exception {
        // GIVEN
        when(classLoader.getResources("secure.resource")).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, () -> Loader.getResources("secure.resource", classLoader), "SecurityException should propagate unchanged");
        assertEquals("access denied", thrown.getMessage());
    }

    @Test
    @DisplayName("Large number of distinct resources – all collected (size 100)")
    void getResources_largeNumberOfResources() throws Exception {
        // GIVEN
        List<URL> urlList = new ArrayList<>(100);
        for (int i = 0; i < 100; i++) {
            urlList.add(new URL("file:/tmp/resource-" + i + ".txt"));
        }
        Enumeration<URL> realEnum = Collections.enumeration(urlList);
        when(classLoader.getResources("large.resource")).thenReturn(realEnum);
        // WHEN
        Set<URL> result = Loader.getResources("large.resource", classLoader);
        // THEN
        assertEquals(100, result.size(), "All 100 distinct URLs should be collected");
        assertTrue(result.containsAll(urlList), "Result set should contain every generated URL");
    }
}
