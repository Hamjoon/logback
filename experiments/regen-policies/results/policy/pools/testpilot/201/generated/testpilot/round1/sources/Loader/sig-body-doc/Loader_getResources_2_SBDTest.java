package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.URL;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Loader_getResources_2_SBDTest {

    @Test
    public void testGetResources() throws IOException {
        // Arrange: mock a ClassLoader that returns a known enumeration of URLs,
        // including a duplicate to verify that the result is a Set (no duplicates).
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        URL url1 = null;
        URL url2 = null;
        try {
            url1 = new URL("file:/tmp/resource1");
            url2 = new URL("file:/tmp/resource2");
        } catch (Exception e) {
            // URLs are hard‑coded and should never fail; rethrow as unchecked if they do.
            throw new RuntimeException(e);
        }

        List<URL> urlList = new ArrayList<>();
        urlList.add(url1);
        urlList.add(url2);
        urlList.add(url1); // duplicate entry

        Enumeration<URL> urlEnumeration = Collections.enumeration(urlList);
        Mockito.when(mockClassLoader.getResources("my/resource")).thenReturn(urlEnumeration);

        // Act: invoke the method under test.
        Set<URL> result = Loader.getResources("my/resource", mockClassLoader);

        // Assert: the set should contain each distinct URL exactly once.
        assertThat(result, hasSize(2));
        assertThat(result, containsInAnyOrder(url1, url2));

        // Verify that the mock was used as expected.
        Mockito.verify(mockClassLoader).getResources("my/resource");
    }
}
