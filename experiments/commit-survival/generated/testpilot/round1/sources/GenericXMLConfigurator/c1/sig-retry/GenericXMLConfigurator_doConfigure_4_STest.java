package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertTrue;

/**
 * Test for {@link GenericXMLConfigurator#doConfigure(File)}.
 */
public class GenericXMLConfigurator_doConfigure_4_STest {

    @Test
    public void testDoConfigure() throws Exception {
        // 1. Create a minimal, valid Logback XML configuration file.
        File configFile = File.createTempFile("logback-test", ".xml");
        configFile.deleteOnExit();
        String xml = "<configuration></configuration>";
        Files.write(configFile.toPath(), xml.getBytes(StandardCharsets.UTF_8));

        // 2. Prepare a Logback context.
        Context context = new ContextBase();

        // 3. Initialise the configurator with the context.
        // GenericXMLConfigurator is abstract, so we provide a minimal concrete
        // implementation that supplies the required abstract method.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected String getDefaultConfigurationFileName() {
                // No default configuration file is needed for this test.
                return null;
            }
        };
        configurator.setContext(context);

        // 4. Invoke the method under test.
        configurator.doConfigure(configFile);

        // 5. Verify that the configuration succeeded without any error status entries.
        // An empty status list means no errors or warnings were reported.
        assertTrue("Expected no status entries after successful configuration",
                context.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}
