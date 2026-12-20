package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class IncludeAction_resourceAsURL_5_SBTest {

    @Test
    public void testResourceAsURL() {
        IncludeAction includeAction = new IncludeAction();

        // Existing resource – use a core JDK class file which is always on the classpath.
        String existingResource = "java/lang/String.class";
        URL existingUrl = includeAction.resourceAsURL(existingResource);
        assertNotNull("URL should not be null for an existing resource", existingUrl);

        // The URL should point to a .class file and its protocol should be one of the
        // known protocols for class‑path resources.  Since Java 9 the module system
        // uses the \"jrt\" protocol, so we accept that as well.
        String protocol = existingUrl.getProtocol();
        assertTrue(
                "Protocol should be 'file', 'jar' or 'jrt' for a classpath resource, but was: " + protocol,
                "file".equals(protocol) || "jar".equals(protocol) || "jrt".equals(protocol)
        );

        // Non‑existing resource – expect null.
        String missingResource = "this/does/not/exist-12345.xyz";
        URL missingUrl = includeAction.resourceAsURL(missingResource);
        assertNull("URL should be null for a missing resource", missingUrl);
    }
}
