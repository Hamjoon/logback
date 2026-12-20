package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Set;

import static org.junit.Assert.*;

public class Loader_getResources_2_SBTest {

    @Test
    public void testGetResources() throws IOException {
        // Arrange: create two distinct URLs and a duplicate of the first one
        URL url1 = null;
        URL url2 = null;
        try {
            url1 = new URL("file:/tmp/resource1");
            url2 = new URL("file:/tmp/resource2");
        } catch (Exception e) {
            fail("Failed to create test URLs: " + e.getMessage());
        }

        // Enumeration that returns url1, url2, then url1 again (duplicate)
        Enumeration<URL> enumeration = Collections.enumeration(
                Arrays.asList(url1, url2, url1)
        );

        // Mock a ClassLoader to return the above enumeration for the given resource name
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockClassLoader.getResources("my/resource")).thenReturn(enumeration);

        // Act: invoke the method under test
        Set<URL> result = Loader.getResources("my/resource", mockClassLoader);

        // Assert: the result should contain each distinct URL exactly once
        assertEquals("Result set should contain exactly 2 distinct URLs", 2, result.size());
        assertTrue("Result should contain url1", result.contains(url1));
        assertTrue("Result should contain url2", result.contains(url2));
    }
}
