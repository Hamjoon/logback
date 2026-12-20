package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_6_SBTest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Prepare a minimal Logback XML configuration that defines a property.
        String xml = "<configuration>" +
                     "  <property name=\"myKey\" value=\"myValue\"/>" +
                     "</configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Use a real Context implementation so that properties are stored.
        Context context = new ContextBase();

        // Configure the GenericXMLConfigurator with the context.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Execute the configuration.
        configurator.doConfigure(is);

        // Verify that the property defined in the XML is now present in the context.
        assertEquals("myValue", context.getProperty("myKey"));

        // Ensure that no error status entries were recorded during configuration.
        // The highest level status should be INFO (or lower) if everything went fine.
        // StatusUtil.getHighestLevel returns an int; INFO = 0, WARN = 1, ERROR = 2.
        // We simply assert that there is no ERROR level status.
        int highestLevel = ch.qos.logback.core.status.StatusUtil.getHighestLevel(context);
        assertTrue("Configuration should not produce ERROR status", highestLevel < ch.qos.logback.core.status.Status.ERROR);
    }
}
