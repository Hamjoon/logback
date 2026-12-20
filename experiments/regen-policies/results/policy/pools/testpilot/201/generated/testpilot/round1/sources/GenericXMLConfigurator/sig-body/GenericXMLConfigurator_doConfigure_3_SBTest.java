package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests {@link GenericXMLConfigurator#doConfigure(String)}.
 * The test creates a minimal, well‑formed Logback XML configuration,
 * runs the configurator on it and verifies that the configuration
 * completes without errors (i.e. no status of level ERROR or higher
 * is recorded in the context).
 */
public class GenericXMLConfigurator_doConfigure_3_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // 1. Write a minimal configuration file to a temporary location.
        Path tempFile = Files.createTempFile("logback-test", ".xml");
        try {
            String minimalXml = "<configuration></configuration>";
            Files.write(tempFile, minimalXml.getBytes());

            // 2. Prepare a fresh Context and configurator.
            ContextBase context = new ContextBase();
            GenericXMLConfigurator configurator = new GenericXMLConfigurator();
            configurator.setContext(context);

            // 3. Invoke the method under test.
            configurator.doConfigure(tempFile.toAbsolutePath().toString());

            // 4. Verify that the configuration succeeded without errors.
            // The highest status level should be INFO (or lower) – never ERROR.
            int highestLevel = StatusUtil.getHighestLevel(context);
            assertTrue("Configuration produced an error status",
                    highestLevel < StatusUtil.ERROR);
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
