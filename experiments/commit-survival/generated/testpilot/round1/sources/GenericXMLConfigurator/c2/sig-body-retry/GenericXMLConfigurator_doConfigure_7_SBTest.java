package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code GenericXMLConfigurator#doConfigure(InputStream, String)} method.
 * The test supplies a minimal, well‑formed Logback XML configuration and verifies
 * that the configurator parses it without throwing an exception and does not
 * register any error status entries in the context.
 */
public class GenericXMLConfigurator_doConfigure_7_SBTest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange: a minimal Logback configuration XML
        String xml = "<configuration></configuration>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Context required by the configurator
        ContextBase context = new ContextBase();

        // Configurator under test – create an anonymous concrete subclass
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            // No abstract methods to implement in current Logback versions;
            // the anonymous subclass simply makes the class instantiable.
        };
        configurator.setContext(context);

        // Act: invoke the method under test
        configurator.doConfigure(is, "test-config.xml");

        // Assert: the context must not contain any error status entries
        assertTrue("The context should not contain error statuses",
                StatusUtil.getHighestLevel(context) < Status.ERROR);
    }
}
