package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Tests {@link GenericXMLConfigurator#doConfigure(InputSource)}.
 *
 * The test supplies a minimal, well‑formed Logback configuration XML
 * and verifies that the configurator completes without throwing an
 * exception and does not record any error status in the associated
 * {@link Context}.
 */
public class GenericXMLConfigurator_doConfigure_13_STest {

    @Test
    public void testDoConfigure() throws JoranException {
        // Arrange: create a simple, valid Logback configuration XML.
        String xml = "<configuration></configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // Set up a fresh Logback context and the configurator.
        Context context = new ContextBase();
        // GenericXMLConfigurator is abstract; use its concrete subclass.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test.
        configurator.doConfigure(inputSource);

        // Assert: no error status should have been recorded.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        int highestLevel = StatusUtil.getHighestLevel(statusList);
        assertTrue("Expected no error status after configuration, but highest level was "
                + highestLevel, highestLevel < Status.ERROR);
    }
}
