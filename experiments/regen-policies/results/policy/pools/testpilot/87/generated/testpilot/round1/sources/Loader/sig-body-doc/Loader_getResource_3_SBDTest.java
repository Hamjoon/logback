package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Loader_getResource_3_SBDTest {

    @Test
    public void testGetResource() {
        // -----------------------------------------------------------------
        // 1. Successful lookup using the real class loader
        // -----------------------------------------------------------------
        ClassLoader realCl = this.getClass().getClassLoader();
        // The resource name must be the path relative to the classpath root.
        String existingResource = "ch/qos/logback/core/util/Loader_getResource_3_SBDTest.class";
        URL url = Loader.getResource(existingResource, realCl);
        assertNotNull("Existing resource should be found", url);
        // Verify that the URL points to a .class file (basic sanity check)
        assertThat(url.toString(), endsWith("Loader_getResource_3_SBDTest.class"));

        // -----------------------------------------------------------------
        // 2. Lookup of a non‑existent resource should return null
        // -----------------------------------------------------------------
        String missingResource = "nonexistent/resource/does/not/exist.xyz";
        URL missingUrl = Loader.getResource(missingResource, realCl);
        assertNull("Missing resource should return null", missingUrl);

        // -----------------------------------------------------------------
        // 3. ClassLoader that throws an exception – Loader must swallow it
        // -----------------------------------------------------------------
        ClassLoader throwingCl = Mockito.mock(ClassLoader.class);
        Mockito.when(throwingCl.getResource(Mockito.anyString()))
               .thenThrow(new RuntimeException("simulated failure"));
        URL exceptionUrl = Loader.getResource("any/resource.name", throwingCl);
        assertNull("When ClassLoader throws, Loader.getResource should return null", exceptionUrl);
    }
}
