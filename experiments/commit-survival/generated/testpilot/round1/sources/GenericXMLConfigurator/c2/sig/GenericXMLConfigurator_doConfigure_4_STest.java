package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests {@link GenericXMLConfigurator#doConfigure(File)}.
 */
public class GenericXMLConfigurator_doConfigure_4_STest {

    @Test
    public void testDoConfigure() throws IOException, JoranException {
        // 1. Create a temporary XML file containing the minimal valid Logback configuration.
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        String minimalConfig = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<configuration>\n"
                + "</configuration>";
        Files.write(tempFile.toPath(), minimalConfig.getBytes(StandardCharsets.UTF_8));

        // 2. Prepare a real Context instance.
        ContextBase context = new ContextBase();

        // 3. Instantiate the configurator and inject the context.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // 4. Invoke the method under test – it should complete without throwing.
        configurator.doConfigure(tempFile);

        // 5. Verify that the configuration did not generate any error status entries.
        StatusUtil statusUtil = new StatusUtil(context);
        assertFalse("Configuration should not have produced errors", statusUtil.hasError());

        // 6. (Optional) Verify that at least one informational status was recorded,
        // confirming that the file was indeed processed.
        assertTrue("Configuration should have produced at least one status entry",
                context.getStatusManager().getCount() > 0);
    }
}
