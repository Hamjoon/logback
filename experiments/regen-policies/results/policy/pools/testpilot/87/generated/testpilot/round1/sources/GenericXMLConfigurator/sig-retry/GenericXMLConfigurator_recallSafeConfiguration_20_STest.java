package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * Test for {@link GenericXMLConfigurator#recallSafeConfiguration()}.
 */
public class GenericXMLConfigurator_recallSafeConfiguration_20_STest {

    @Test
    public void testRecallSafeConfiguration() throws IOException {
        // 1. Create a minimal XML configuration file.
        Path tempFile = Files.createTempFile("logback-test-", ".xml");
        Files.write(tempFile, "<configuration></configuration>".getBytes());

        // 2. Prepare a concrete configurator (JoranConfigurator is a concrete subclass of GenericXMLConfigurator).
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(new ContextBase());
        configurator.setRuleStore(new SimpleRuleStore(configurator.getContext()));

        // 3. Load the configuration – this should store a safe configuration internally.
        URL configUrl = tempFile.toUri().toURL();
        try {
            configurator.configureByResource(configUrl);
        } catch (Exception e) {
            fail("Configuration failed with exception: " + e.getMessage());
        }

        // 4. Recall the safe configuration.
        Model recalledModel = configurator.recallSafeConfiguration();

        // 5. Verify that a model was returned and that it represents the expected root element.
        assertNotNull("The recalled model should not be null", recalledModel);
        // The Model implementation provides a toString that contains the XML root element name.
        // We check that the string representation mentions "configuration".
        String modelString = recalledModel.toString();
        assertTrue("The recalled model should contain the root element name",
                modelString.contains("configuration"));

        // 6. Clean up the temporary file.
        Files.deleteIfExists(tempFile);
    }
}
