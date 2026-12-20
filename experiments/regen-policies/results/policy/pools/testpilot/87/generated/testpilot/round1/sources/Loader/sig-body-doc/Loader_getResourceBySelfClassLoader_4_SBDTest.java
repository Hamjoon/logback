package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Loader_getResourceBySelfClassLoader_4_SBDTest {

    @Test
    public void testGetResourceBySelfClassLoader() {
        // Positive case: a resource that is known to exist (the Loader class file itself)
        String existingResource = "ch/qos/logback/core/util/Loader.class";
        URL foundUrl = Loader.getResourceBySelfClassLoader(existingResource);
        assertNotNull("The existing resource should be found", foundUrl);
        // The URL should end with the resource name
        assertThat("URL should point to Loader.class", foundUrl.toString(),
                Matchers.endsWith("Loader.class"));

        // Negative case: a resource that does not exist
        String missingResource = "nonexistent/resource/XYZ.txt";
        URL missingUrl = Loader.getResourceBySelfClassLoader(missingResource);
        assertNull("A missing resource should return null", missingUrl);
    }
}
