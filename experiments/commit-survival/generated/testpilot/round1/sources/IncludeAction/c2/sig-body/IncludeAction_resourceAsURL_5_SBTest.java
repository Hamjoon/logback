package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_resourceAsURL_5_SBTest {

    @Test
    public void testResourceAsURL() {
        IncludeAction includeAction = new IncludeAction();

        // 1. Existing resource – use a class that is guaranteed to be on the JVM classpath.
        String existingResource = "java/lang/String.class";
        URL url = includeAction.resourceAsURL(existingResource);
        assertNotNull("URL should not be null for an existing classpath resource", url);
        // The URL should end with the resource name we asked for.
        assertTrue("Returned URL should point to the requested resource",
                url.toString().endsWith(existingResource));

        // 2. Non‑existing resource – pick a name that is extremely unlikely to exist.
        String missingResource = "this_resource_does_not_exist_1234567890.xyz";
        URL missingUrl = includeAction.resourceAsURL(missingResource);
        assertNull("URL should be null when the resource cannot be found", missingUrl);
    }
}
