package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class Loader_getResources_2_SBDTest {

    @Test
    public void testGetResources() throws IOException {
        // Arrange
        String resourceName = "my/test/resource.txt";

        URL url1 = new URL("file:/tmp/resource1");
        URL url2 = new URL("file:/tmp/resource2");
        // Include a duplicate of url1 to verify Set semantics
        URL urlDuplicate = new URL("file:/tmp/resource1");

        // Create an enumeration that returns url1, url2, urlDuplicate in that order
        Enumeration<URL> urlEnum = Collections.enumeration(
                java.util.Arrays.asList(url1, url2, urlDuplicate)
        );

        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockClassLoader.getResources(resourceName)).thenReturn(urlEnum);

        // Act
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);

        // Assert
        // Expect only two distinct URLs because duplicates are eliminated by the Set
        Set<URL> expected = new HashSet<>();
        expected.add(url1);
        expected.add(url2);

        assertEquals("The result set should contain exactly the distinct URLs", expected, result);
        assertEquals("Result set size should be 2", 2, result.size());
        assertTrue("Result should contain url1", result.contains(url1));
        assertTrue("Result should contain url2", result.contains(url2));

        // Verify that the class loader was queried exactly once
        Mockito.verify(mockClassLoader, Mockito.times(1)).getResources(resourceName);
    }
}
