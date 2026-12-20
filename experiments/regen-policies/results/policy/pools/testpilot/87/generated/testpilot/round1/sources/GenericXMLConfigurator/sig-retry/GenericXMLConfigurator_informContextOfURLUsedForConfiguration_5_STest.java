package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_informContextOfURLUsedForConfiguration_5_STest {

    // The property key used by Logback to store the configuration file location.
    private static final String CONFIGURATION_FILE_PROPERTY = "logback.configurationFile";

    @Test
    public void testInformContextOfURLUsedForConfiguration() throws Exception {
        // Arrange: a fresh context with no configurationFile property set
        Context context = new ContextBase();
        assertNull("Pre‑condition: property should be absent",
                context.getProperty(CONFIGURATION_FILE_PROPERTY));

        // Act 1: invoke with a null URL – the context must remain unchanged
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, null);
        assertNull("Null URL must not create a property",
                context.getProperty(CONFIGURATION_FILE_PROPERTY));

        // Act 2: invoke with a real URL
        URL configUrl = new URL("file:/tmp/logback-test.xml");
        GenericXMLConfigurator.informContextOfURLUsedForConfiguration(context, configUrl);

        // Assert: the context now contains the URL string under the expected key
        String stored = context.getProperty(CONFIGURATION_FILE_PROPERTY);
        assertNotNull("Property should be set after non‑null URL", stored);
        assertEquals("Stored URL must match the supplied one", configUrl.toString(), stored);
    }
}
