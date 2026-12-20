package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // --- Arrange ---------------------------------------------------------
        // Two distinct URLs and a duplicate of the first one.
        URL url1 = new URL("file:/tmp/resource1");
        URL url2 = new URL("file:/tmp/resource2");

        Vector<URL> urlVector = new Vector<>();
        urlVector.add(url1);
        urlVector.add(url2);
        urlVector.add(url1); // duplicate entry to verify Set semantics

        Enumeration<URL> enumeration = urlVector.elements();

        // Mock a ClassLoader that returns the prepared enumeration.
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        Mockito.when(mockClassLoader.getResources("my/resource")).thenReturn(enumeration);

        // --- Act -------------------------------------------------------------
        Set<URL> result = Loader.getResources("my/resource", mockClassLoader);

        // --- Assert ----------------------------------------------------------
        // The result should contain exactly the two distinct URLs.
        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.containsInAnyOrder(url1, url2));
    }
}
