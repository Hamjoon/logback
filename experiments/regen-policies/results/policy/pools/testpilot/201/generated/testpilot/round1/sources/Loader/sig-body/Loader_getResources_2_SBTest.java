package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Set;

/**
 * Tests for {@link Loader#getResources(String, ClassLoader)}.
 */
public class Loader_getResources_2_SBTest {

    @Test
    public void testGetResources() throws IOException {
        // Arrange – create a mock ClassLoader that returns a known enumeration of URLs
        URL url1 = null;
        URL url2 = null;
        try {
            url1 = new URL("file:/tmp/resource1");
            url2 = new URL("file:/tmp/resource2");
        } catch (Exception e) {
            fail("Failed to create test URLs: " + e);
        }

        // Include a duplicate entry to verify that the result is a Set (no duplicates)
        Enumeration<URL> enumeration = Collections.enumeration(
                Arrays.asList(url1, url2, url1)
        );

        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockClassLoader.getResources("my/resource")).thenReturn(enumeration);

        // Act – invoke the method under test
        Set<URL> result = Loader.getResources("my/resource", mockClassLoader);

        // Assert – the set should contain both distinct URLs, no duplicates
        assertThat(result, Matchers.containsInAnyOrder(url1, url2));
        assertEquals("Result set should contain exactly 2 distinct URLs", 2, result.size());

        // Verify interaction with the mock
        Mockito.verify(mockClassLoader, Mockito.times(1)).getResources("my/resource");
    }
}
