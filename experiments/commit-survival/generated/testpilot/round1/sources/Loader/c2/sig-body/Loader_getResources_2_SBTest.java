package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.MatcherAssert.assertThat;

public class Loader_getResources_2_SBTest {

    @Test
    public void testGetResources() throws Exception {
        // Arrange
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        String resourceName = "my/resource";

        URL url1 = new URL("file:/tmp/resource1");
        URL url2 = new URL("file:/tmp/resource2");
        // Include a duplicate to verify that the result is a Set (no duplicates)
        Enumeration<URL> resourcesEnum = Collections.enumeration(
                Arrays.asList(url1, url2, url1)
        );

        Mockito.when(mockClassLoader.getResources(resourceName)).thenReturn(resourcesEnum);

        // Act
        Set<URL> result = Loader.getResources(resourceName, mockClassLoader);

        // Assert
        assertEquals("The set should contain only the unique URLs", 2, result.size());
        assertThat("The set should contain both URLs", result, containsInAnyOrder(url1, url2));
    }
}
