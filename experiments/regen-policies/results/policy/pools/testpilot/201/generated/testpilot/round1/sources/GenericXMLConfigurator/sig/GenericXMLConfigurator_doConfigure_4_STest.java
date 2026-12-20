package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import java.io.File;
import java.io.PrintWriter;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_4_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a minimal Logback XML configuration file that defines a
        //    property.  The GenericXMLConfigurator should read this file and
        //    store the property in the supplied Context.
        // -----------------------------------------------------------------
        File configFile = File.createTempFile("logback-test", ".xml");
        configFile.deleteOnExit();

        String xml = "<configuration>" +
                     "  <property name=\"testProp\" value=\"123\"/>" +
                     "</configuration>";

        try (PrintWriter writer = new PrintWriter(configFile, "UTF-8")) {
            writer.print(xml);
        }

        // -----------------------------------------------------------------
        // 2. Prepare a Context implementation that the configurator will
        //    populate.  ContextBase is a lightweight concrete Context.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // -----------------------------------------------------------------
        // 3. Instantiate the configurator, inject the context and invoke
        //    doConfigure(File).  Any JoranException will cause the test to
        //    fail, which is the intended behaviour.
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.doConfigure(configFile);

        // -----------------------------------------------------------------
        // 4. Verify that the property defined in the XML is now present in the
        //    context.  This proves that the XML was parsed and applied.
        // -----------------------------------------------------------------
        assertEquals("123", context.getProperty("testProp"));

        // -----------------------------------------------------------------
        // 5. Additionally ensure that no error status was recorded during the
        //    configuration.  The highest level status should be INFO or lower.
        // -----------------------------------------------------------------
        assertTrue(
                StatusUtil.getHighestLevel(context).toInt() <=
                ch.qos.logback.core.status.Status.INFO
        );
    }
}
