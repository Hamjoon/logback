package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Tests {@link GenericXMLConfigurator#doConfigure(File)} using a concrete configurator.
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

        // 3. Instantiate a concrete configurator (JoranConfigurator) and inject the context.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // 4. Invoke the method under test – it should complete without throwing.
        configurator.doConfigure(tempFile);

        // 5. Verify that the configuration did not generate any error status entries.
        StatusManager sm = context.getStatusManager();
        List<ch.qos.logback.core.status.Status> statusList = sm.getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Configuration should not have produced errors", hasError);

        // 6. Verify that at least one informational status was recorded,
        // confirming that the file was indeed processed.
        assertTrue("Configuration should have produced at least one status entry",
                statusList.size() > 0);
    }
}
