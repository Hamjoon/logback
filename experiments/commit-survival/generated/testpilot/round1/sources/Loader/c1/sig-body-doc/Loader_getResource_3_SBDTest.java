package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URL;

/**
 * Tests for {@link Loader#getResource(String, ClassLoader)}.
 */
public class Loader_getResource_3_SBDTest {

    @Test
    public void testGetResource() {
        // -----------------------------------------------------------------
        // 1. Normal case – resource exists and is returned as a non‑null URL.
        // -----------------------------------------------------------------
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        ClassLoader contextCl = this.getClass().getClassLoader();
        URL url = Loader.getResource(existingResource, contextCl);
        assertNotNull("Existing resource should be found", url);
        // The URL should end with the resource path (platform‑independent check)
        assertThat(url.toString(), Matchers.endsWith(existingResource));

        // -----------------------------------------------------------------
        // 2. Resource not found – should return null.
        // -----------------------------------------------------------------
        String missingResource = "this/does/not/exist-12345.xyz";
        URL missingUrl = Loader.getResource(missingResource, contextCl);
        assertNull("Missing resource should return null", missingUrl);

        // -----------------------------------------------------------------
        // 3. ClassLoader throws an exception – method must swallow it and
        //    return null instead of propagating the exception.
        // -----------------------------------------------------------------
        ClassLoader faultyCl = Mockito.mock(ClassLoader.class);
        Mockito.when(faultyCl.getResource(Mockito.anyString()))
               .thenThrow(new RuntimeException("simulated failure"));
        URL exceptionUrl = Loader.getResource("any.resource", faultyCl);
        assertNull("When ClassLoader throws, getResource should return null", exceptionUrl);
    }
}
