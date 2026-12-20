package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Test for {@link GenericXMLConfigurator#doConfigure(String)}.
 * The test creates a minimal Logback XML configuration that defines a
 * property and verifies that the property is correctly set in the
 * {@link Context} after configuration.
 *
 * The original test tried to instantiate {@link GenericXMLConfigurator}
 * directly, but in the current Logback version this class is abstract.
 * We therefore use the concrete {@link JoranConfigurator}, which
 * extends {@code GenericXMLConfigurator}, to perform the configuration.
 */
public class GenericXMLConfigurator_doConfigure_3_STest {

    @Test
    public void testDoConfigure() throws IOException, JoranException {
        // 1. Create a temporary XML configuration file
        File tempFile = File.createTempFile("logback-test-", ".xml");
        tempFile.deleteOnExit();
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                   + "<configuration>\n"
                   + "  <property name=\"testProp\" value=\"testValue\"/>\n"
                   + "</configuration>";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(xml);
        }

        // 2. Prepare a real Context instance
        Context context = new ContextBase();

        // 3. Instantiate a concrete configurator (JoranConfigurator) and set the context
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // 4. Invoke the method under test
        configurator.doConfigure(tempFile.getAbsolutePath());

        // 5. Verify that the property defined in the XML is now present in the context
        String propValue = context.getProperty("testProp");
        assertEquals("testValue", propValue);
    }
}
