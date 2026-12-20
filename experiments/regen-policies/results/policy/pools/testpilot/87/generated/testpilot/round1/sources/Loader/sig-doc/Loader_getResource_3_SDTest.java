package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

/**
 * Tests for {@link Loader#getResource(String, ClassLoader)}.
 */
public class Loader_getResource_3_SDTest {

    @Test
    public void testGetResource() {
        // The fully‑qualified path of a class that is guaranteed to be on the test classpath.
        String resource = "ch/qos/logback/core/util/Loader.class";

        // 1) Using an explicit, non‑null class loader.
        ClassLoader explicitCl = Loader_getResource_3_SDTest.class.getClassLoader();
        URL urlExplicit = Loader.getResource(resource, explicitCl);
        assertNotNull("Resource should be found with explicit class loader", urlExplicit);
        assertThat("URL should point to a .class file", urlExplicit.toString(),
                Matchers.endsWith("Loader.class"));

        // 2) Using a null class loader – the method should fall back to the thread context class loader.
        URL urlFallback = Loader.getResource(resource, null);
        assertNotNull("Resource should be found with fallback (context) class loader", urlFallback);
        assertThat("Fallback URL should also point to a .class file", urlFallback.toString(),
                Matchers.endsWith("Loader.class"));
    }
}
