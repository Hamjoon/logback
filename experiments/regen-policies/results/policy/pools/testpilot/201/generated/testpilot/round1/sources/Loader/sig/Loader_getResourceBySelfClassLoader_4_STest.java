package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Loader_getResourceBySelfClassLoader_4_STest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // A resource that is guaranteed to be on the classpath: the Loader class file itself.
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL url = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("URL should not be null for an existing resource", url);
        // The URL should point to a .class file and contain the resource name.
        assertThat(url.toString(), containsString(existingResource));

        // A resource that does not exist should yield null.
        String nonExistingResource = "non/existent/resource/XYZ12345.txt";
        URL missing = Loader.getResourceBySelfClassLoader(nonExistingResource);
        assertNull("URL should be null for a non‑existent resource", missing);
    }
}
