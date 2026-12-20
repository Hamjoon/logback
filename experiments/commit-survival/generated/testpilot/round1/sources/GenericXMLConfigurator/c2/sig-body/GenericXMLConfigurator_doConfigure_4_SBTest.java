package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Tests for {@link GenericXMLConfigurator#doConfigure(java.io.File)}.
 * The test covers both the successful configuration path (a minimal
 * configuration file) and the error path (non‑existent file).
 */
public class GenericXMLConfigurator_doConfigure_4_SBTest {

    @Test
    public void testDoConfigure() throws IOException {
        // -----------------------------------------------------------------
        // 1. Successful configuration with a minimal XML file
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();

        // Write a minimal, well‑formed Logback configuration
        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write("<configuration></configuration>");
        }

        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        try {
            configurator.doConfigure(tempFile);
        } catch (JoranException je) {
            fail("doConfigure threw an unexpected JoranException for a valid file: " + je.getMessage());
        }

        // Verify that no error status was recorded in the context
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statuses.stream()
                                   .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Context should not contain error statuses after successful configuration", hasError);

        // -----------------------------------------------------------------
        // 2. Error path – file does not exist
        // -----------------------------------------------------------------
        File nonExistent = new File("nonexistent-" + System.nanoTime() + ".xml");
        assertFalse("Test file must not exist", nonExistent.exists());

        try {
            configurator.doConfigure(nonExistent);
            fail("Expected JoranException when configuring a non‑existent file");
        } catch (JoranException je) {
            // The message should contain the “Could not open” prefix defined in the source
            assertTrue("Exception message should mention inability to open the file",
                       je.getMessage().contains("Could not open"));
            // The cause should be an IOException
            assertTrue("Cause of JoranException should be an IOException",
                       je.getCause() instanceof IOException);
        }
    }
}
