package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_doConfigure_2_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // 1. create a minimal, well‑formed Logback XML configuration file
        File tmp = File.createTempFile("logback-test", ".xml");
        tmp.deleteOnExit();
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            fw.write("<configuration>\n");
            fw.write("</configuration>\n");
        }

        URL configUrl = tmp.toURI().toURL();

        // 2. set up a real Context (ContextBase) so we can inspect the status manager later
        ContextBase context = new ContextBase();

        // 3. instantiate a concrete configurator (JoranConfigurator) and wire the required collaborators
        JoranConfigurator configurator = new JoranConfigurator(); // concrete subclass of GenericXMLConfigurator
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context)); // SimpleRuleStore needs a Context

        // 4. invoke the method under test – it should complete without throwing
        configurator.doConfigure(configUrl);

        // 5. verify that no error status was recorded during configuration
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Configuration should not produce any ERROR status", hasError);
    }
}
