package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.util.Enumeration;
import java.util.Set;
import java.util.Vector;

/**
 * Tests for {@link Loader#getResources(String, ClassLoader)}.
 */
public class Loader_getResources_2_SBDTest {

    @Test
    public void testGetResources() throws Exception {
        // Arrange: mock a ClassLoader that returns a known enumeration of URLs,
        // including a duplicate entry to verify that the result Set deduplicates.
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        URL url1 = new URL("file:/tmp/resource1");
        URL url2 = new URL("file:/tmp/resource2");

        Vector<URL> urlVector = new Vector<>();
        urlVector.add(url1);
        urlVector.add(url2);
        urlVector.add(url1); // duplicate

        Enumeration<URL> urlEnumeration = urlVector.elements();

        Mockito.when(mockClassLoader.getResources("my/resource.txt"))
               .thenReturn(urlEnumeration);

        // Act: invoke the method under test.
        Set<URL> resources = Loader.getResources("my/resource.txt", mockClassLoader);

        // Assert: the set should contain exactly the two distinct URLs.
        assertEquals("Expected two distinct URLs in the result set", 2, resources.size());
        assertTrue("Result set should contain url1", resources.contains(url1));
        assertTrue("Result set should contain url2", resources.contains(url2));

        // Verify that the mock was interacted with as expected.
        Mockito.verify(mockClassLoader, Mockito.times(1))
               .getResources("my/resource.txt");
    }
}
