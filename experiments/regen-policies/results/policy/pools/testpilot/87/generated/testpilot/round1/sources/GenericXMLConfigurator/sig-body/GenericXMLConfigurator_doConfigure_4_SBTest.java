package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Tests for {@link GenericXMLConfigurator#doConfigure(java.io.File)}.
 */
public class GenericXMLConfigurator_doConfigure_4_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // ---------- SUCCESSFUL CONFIGURATION ----------
        // Create a minimal, well‑formed Logback configuration file.
        File tmpFile = File.createTempFile("logback-test", ".xml");
        tmpFile.deleteOnExit();
        try (FileWriter fw = new FileWriter(tmpFile)) {
            fw.write("<configuration></configuration>");
        }

        // Use a real Context implementation so we can inspect status messages.
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // This should succeed without throwing.
        configurator.doConfigure(tmpFile);

        // Verify that no error status was recorded.
        assertTrue("Expected no error status after successful configuration",
                StatusUtil.getHighestLevel(context) < ErrorCodes.ERROR);

        // ---------- FAILURE DUE TO MISSING FILE ----------
        // Construct a File reference that does not exist.
        File nonExistent = new File(tmpFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".xml");
        assertFalse("File must not exist for the failure test", nonExistent.exists());

        try {
            configurator.doConfigure(nonExistent);
            fail("Expected JoranException because the file does not exist");
        } catch (JoranException je) {
            // The exception message should contain the expected prefix.
            assertThat(je.getMessage(), Matchers.containsString("Could not open"));
        }
    }
}
