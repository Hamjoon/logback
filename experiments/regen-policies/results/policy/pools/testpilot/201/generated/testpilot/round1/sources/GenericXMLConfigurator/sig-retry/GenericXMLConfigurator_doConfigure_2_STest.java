package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_2_STest {

    @Test
    public void testDoConfigure() throws IOException, JoranException {
        // 1. Prepare a minimal Logback XML configuration that sets a property.
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<configuration>\n"
                + "  <property name=\"testKey\" value=\"testValue\"/>\n"
                + "</configuration>";

        // 2. Write the XML to a temporary file and obtain its URL.
        Path tempFile = Files.createTempFile("logback-test-", ".xml");
        Files.writeString(tempFile, xml);
        URL configUrl = tempFile.toUri().toURL();

        // 3. Set up a Logback context.
        ContextBase context = new ContextBase();

        // 4. Create a concrete configurator (JoranConfigurator) and associate it with the context.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        try {
            // 5. Invoke the method under test.
            configurator.doConfigure(configUrl);
        } finally {
            // 6. Clean up the temporary file regardless of test outcome.
            Files.deleteIfExists(tempFile);
        }

        // 7. Verify that the property defined in the XML is now present in the context.
        assertEquals("testValue", context.getProperty("testKey"));
    }
}
