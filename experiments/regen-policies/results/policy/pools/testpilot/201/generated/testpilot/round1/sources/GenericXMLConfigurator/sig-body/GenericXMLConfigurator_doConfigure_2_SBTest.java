package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.net.URL;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link GenericXMLConfigurator#doConfigure(java.net.URL)} method.
 */
public class GenericXMLConfigurator_doConfigure_2_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1) Prepare a minimal, well‑formed Logback XML configuration file.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        try (Writer w = new FileWriter(tempFile)) {
            w.write("<configuration></configuration>");
        }

        URL configUrl = tempFile.toURI().toURL();

        // -----------------------------------------------------------------
        // 2) Set up a Logback context and the configurator under test.
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // -----------------------------------------------------------------
        // 3) Invoke the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(configUrl);

        // -----------------------------------------------------------------
        // 4) Verify that the configuration succeeded without errors.
        //    The highest status level recorded in the context should be
        //    lower than ERROR (i.e. INFO, WARN or DEBUG).
        // -----------------------------------------------------------------
        int highestLevel = StatusUtil.getHighestLevel(context).toInt();
        assertTrue("Configuration should complete without ERROR status", highestLevel < Status.ERROR);
    }
}
