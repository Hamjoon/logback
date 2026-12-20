package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.StatusUtil;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertTrue;

/**
 * Test for {@link GenericXMLConfigurator#doConfigure(java.io.InputStream, String)}.
 */
public class GenericXMLConfigurator_doConfigure_7_STest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange: a minimal, well‑formed Logback configuration XML.
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up a fresh context and configurator.
        ContextBase context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test.
        configurator.doConfigure(is, "test-system-id");

        // Assert: no error status should have been recorded in the context.
        int highestLevel = StatusUtil.getHighestLevel(context);
        assertTrue("Expected no ERROR level status", highestLevel < Status.ERROR);
    }
}
