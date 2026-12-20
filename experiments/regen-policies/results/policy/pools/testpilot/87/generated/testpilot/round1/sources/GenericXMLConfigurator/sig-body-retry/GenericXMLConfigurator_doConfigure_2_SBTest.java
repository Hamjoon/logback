package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(URL)} method.
 * The test creates a temporary, minimal Logback XML configuration file,
 * configures a {@link GenericXMLConfigurator} with a mocked {@link Context},
 * and verifies that the method completes without throwing a {@link JoranException}.
 */
public class GenericXMLConfigurator_doConfigure_2_SBTest {

    @Test
    public void testDoConfigure() throws IOException {
        // 1. Create a temporary file containing a minimal, well‑formed Logback XML configuration.
        File tempConfig = File.createTempFile("logback-test", ".xml");
        tempConfig.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempConfig)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<configuration>\n");
            writer.write("</configuration>\n");
        }

        // 2. Obtain a URL pointing to the temporary file.
        URL configUrl = tempConfig.toURI().toURL();

        // 3. Prepare a GenericXMLConfigurator with a mocked Context.
        //    GenericXMLConfigurator is abstract, so we create an anonymous subclass
        //    that provides a no‑op implementation of the required abstract method.
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected void addInstanceRules(RuleStore rs) {
                // No custom rules needed for this test.
            }
        };
        Context mockContext = Mockito.mock(Context.class);
        configurator.setContext(mockContext);

        // 4. Invoke the method under test. It should not throw any exception.
        try {
            configurator.doConfigure(configUrl);
        } catch (JoranException je) {
            fail("doConfigure(URL) threw an unexpected JoranException: " + je.getMessage());
        }

        // 5. Verify that the configurator attempted to inform the context about the URL.
        //    The method {@code informContextOfURLUsedForConfiguration} ultimately calls
        //    {@code addInfo} on the context, so we check that at least one info message was added.
        Mockito.verify(mockContext, Mockito.atLeastOnce()).addInfo(Mockito.anyString());
    }
}
