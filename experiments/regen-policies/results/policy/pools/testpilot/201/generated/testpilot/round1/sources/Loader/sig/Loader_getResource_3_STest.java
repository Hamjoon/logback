package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;

public class Loader_getResource_3_STest {

    @Test
    public void testGetResource() {
        // a resource that is guaranteed to be on the runtime classpath
        String resource = "java/lang/String.class";

        // 1. Using an explicit class loader
        ClassLoader explicitCl = Loader_getResource_3_STest.class.getClassLoader();
        URL urlExplicit = Loader.getResource(resource, explicitCl);
        assertNotNull("URL should not be null when using an explicit class loader", urlExplicit);
        assertThat("URL should point to the requested resource", urlExplicit.toString(),
                Matchers.endsWith(resource));

        // 2. Using a null class loader (Loader should fall back to a sensible default)
        URL urlFallback = Loader.getResource(resource, null);
        assertNotNull("URL should not be null when class loader is null (fallback)", urlFallback);
        assertThat("Fallback URL should also point to the requested resource", urlFallback.toString(),
                Matchers.endsWith(resource));
    }
}
