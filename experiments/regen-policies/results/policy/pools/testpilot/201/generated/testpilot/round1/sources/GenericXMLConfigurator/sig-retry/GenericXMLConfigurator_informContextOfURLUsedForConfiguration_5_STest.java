package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_STest {

    // The property key used by Logback to store the configuration URL.
    // In the version of Logback used for this test the constant is not exposed,
    // so we use the literal value that Logback expects.
    private static final String CONFIGURATION_URL_PROPERTY = "logback.configurationFile";

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        // Arrange: a fresh context and a sample URL
        ContextBase context = new ContextBase();
        URL configUrl = new URL("file:/tmp/logback-test.xml");

        // Act: inform the context about the configuration URL
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, configUrl);

        // Assert: the context should now contain the URL string under the expected property key
        String stored = context.getProperty(CONFIGURATION_URL_PROPERTY);
        assertNotNull("Property should be set after informing the context", stored);
        assertEquals("Stored URL should match the supplied URL string", configUrl.toString(), stored);

        // Act again with a different URL to ensure the property is overwritten
        URL anotherUrl = new URL("file:/another/location.xml");
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, anotherUrl);
        String overwritten = context.getProperty(CONFIGURATION_URL_PROPERTY);
        assertEquals("Property should be overwritten with the new URL", anotherUrl.toString(), overwritten);

        // Finally, call with null – the property should be cleared (removed)
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, null);
        assertNull("Property should be removed when null URL is supplied",
                context.getProperty(CONFIGURATION_URL_PROPERTY));
    }
}
