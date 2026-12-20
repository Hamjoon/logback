package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.util.List;

import static org.junit.Assert.assertFalse;

/**
 * Test for {@link GenericXMLConfigurator#doConfigure(java.io.File)}.
 */
public class GenericXMLConfigurator_doConfigure_4_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a minimal Logback XML configuration file on disk
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        String xml = "<configuration></configuration>";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(xml);
        }

        // -----------------------------------------------------------------
        // 2. Prepare a Logback context and a configurator instance
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // GenericXMLConfigurator is abstract; use a concrete subclass.
        // JoranConfigurator is the standard concrete implementation.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        // SimpleRuleStore requires a Context in its constructor.
        configurator.setRuleStore(new SimpleRuleStore(context));

        // -----------------------------------------------------------------
        // 3. Invoke the method under test
        // -----------------------------------------------------------------
        configurator.doConfigure(tempFile);

        // -----------------------------------------------------------------
        // 4. Verify that the configuration completed without error statuses
        // -----------------------------------------------------------------
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Configuration should not contain any error status", hasError);
    }
}
