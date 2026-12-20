package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.classic.joran.JoranConfigurator;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_2_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a minimal Logback XML configuration file on the filesystem
        // -----------------------------------------------------------------
        File tmpFile = File.createTempFile("logback-test-", ".xml");
        tmpFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tmpFile)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<configuration>\n");
            // an empty configuration – nothing to instantiate
            writer.write("</configuration>\n");
        }
        URL configUrl = tmpFile.toURI().toURL();

        // -----------------------------------------------------------------
        // 2. Prepare the Logback infrastructure required by the configurator
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // -----------------------------------------------------------------
        // 3. Instantiate the concrete configurator and wire the dependencies
        // -----------------------------------------------------------------
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        configurator.doConfigure(configUrl);

        // -----------------------------------------------------------------
        // 5. Verify that configuration succeeded without errors
        // -----------------------------------------------------------------
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        long errorCount = statusList.stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .count();
        assertEquals("Configuration should not produce any error status", 0, errorCount);

        long infoCount = statusList.stream()
                .filter(s -> s.getLevel() == Status.INFO)
                .count();
        assertTrue("At least one INFO status should be present", infoCount > 0);
    }
}
