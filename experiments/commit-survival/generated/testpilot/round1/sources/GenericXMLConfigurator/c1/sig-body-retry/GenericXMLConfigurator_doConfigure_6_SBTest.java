package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_6_SBTest {

    @Test
    public void testDoConfigure() throws JoranException {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal Logback XML configuration that defines a
        //    property. The property will be used later to verify that the
        //    XML was actually parsed and applied.
        // -----------------------------------------------------------------
        String xml = ""
                + "<configuration>\n"
                + "  <property name=\"testProp\" value=\"123\"/>\n"
                + "</configuration>";
        ByteArrayInputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // -----------------------------------------------------------------
        // 2. Build the Logback context and the configurator.  JoranConfigurator
        //    is a concrete implementation of GenericXMLConfigurator that
        //    takes care of rule store, interpretation context and model
        //    processor initialisation.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // -----------------------------------------------------------------
        // 3. Execute the configuration.
        // -----------------------------------------------------------------
        configurator.doConfigure(is);

        // -----------------------------------------------------------------
        // 4. Verify that the property defined in the XML is now present in the
        //    context. This proves that the XML was read, interpreted and
        //    applied.
        // -----------------------------------------------------------------
        assertEquals("123", context.getProperty("testProp"));

        // -----------------------------------------------------------------
        // 5. Ensure that no error status was recorded during configuration.
        // -----------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context);
        assertTrue("Configuration should not produce errors", highestLevel < Status.ERROR);
    }
}
