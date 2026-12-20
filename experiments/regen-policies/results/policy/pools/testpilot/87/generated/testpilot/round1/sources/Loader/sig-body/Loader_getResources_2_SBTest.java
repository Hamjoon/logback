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
import java.util.Vector;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class Loader_getResources_2_SBTest {

    @Test
    public void testGetResources() throws IOException {
        // Arrange: create two URLs, one of them duplicated to verify Set semantics
        URL url1 = new URL("file:/tmp/resource1");
        URL url2 = new URL("file:/tmp/resource2");
        // Duplicate url1 to see that the resulting Set eliminates duplicates
        Vector<URL> urlVector = new Vector<>();
        urlVector.add(url1);
        urlVector.add(url2);
        urlVector.add(url1); // duplicate

        @SuppressWarnings("unchecked")
        Enumeration<URL> urlEnum = Collections.enumeration(urlVector);

        // Mock a ClassLoader that returns the above enumeration for a given resource name
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockClassLoader.getResources("my/resource")).thenReturn(urlEnum);

        // Act: invoke the method under test
        Set<URL> result = Loader.getResources("my/resource", mockClassLoader);

        // Assert: the result should contain exactly the two distinct URLs
        assertNotNull(result);
        assertEquals(2, result.size());
        assertThat(result, containsInAnyOrder(url1, url2));

        // Verify that the mock was called with the expected argument
        Mockito.verify(mockClassLoader).getResources("my/resource");
    }
}
