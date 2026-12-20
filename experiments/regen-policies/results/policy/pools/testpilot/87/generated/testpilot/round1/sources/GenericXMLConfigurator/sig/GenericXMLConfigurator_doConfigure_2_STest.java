package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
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
        // 2. Prepare the Logback infrastructure required by GenericXMLConfigurator
        // -----------------------------------------------------------------
        // a) a real Context (ContextBase) so that status messages are recorded
        ContextBase context = new ContextBase();

        // b) a simple RuleStore – the default one works for an empty configuration
        RuleStore ruleStore = new SimpleRuleStore();

        // -----------------------------------------------------------------
        // 3. Instantiate the configurator and wire the dependencies
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(ruleStore);
        // The configurator lazily creates its SaxEventInterpretationContext,
        // but we can also set a default one to be explicit.
        configurator.setInterpretationContext(
                new ch.qos.logback.core.joran.spi.SaxEventInterpretationContext(
                        context, ruleStore));

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        configurator.doConfigure(configUrl);

        // -----------------------------------------------------------------
        // 5. Verify that configuration succeeded without errors
        // -----------------------------------------------------------------
        StatusManager sm = context.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        // There should be no error‑level status entries
        long errorCount = errors.stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .count();
        assertEquals("Configuration should not produce any error status", 0, errorCount);

        // Additionally, ensure that at least one INFO status (the start of configuration)
        // was recorded – this proves that the configurator actually processed the file.
        long infoCount = errors.stream()
                .filter(s -> s.getLevel() == Status.INFO)
                .count();
        assertTrue("At least one INFO status should be present", infoCount > 0);
    }
}
