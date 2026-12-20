package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(InputStream, String)} method.
 * The test supplies a minimal, well‑formed Logback XML configuration and verifies
 * that the configurator parses it without throwing an exception, produces a non‑null
 * model and does not register any error status entries in the context.
 */
public class GenericXMLConfigurator_doConfigure_7_SBTest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange: a minimal Logback configuration XML
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Context required by the configurator
        ContextBase context = new ContextBase();

        // Configurator under test
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test
        configurator.doConfigure(is, "test-config.xml");

        // Assert: a model must have been built
        Model model = configurator.getModel();
        assertNotNull("The configuration model should not be null", model);

        // Assert: the context must not contain any error status entries
        assertTrue("The context should not contain error statuses",
                StatusUtil.getHighestLevel(context) < ch.qos.logback.core.spi.Status.ERROR);
    }
}
