package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_doConfigure_3_STest {

    @Test
    public void testDoConfigure() throws IOException, JoranException {
        // -----------------------------------------------------------------
        // 1. Prepare a minimal, well‑formed Logback XML configuration file.
        // -----------------------------------------------------------------
        String xml = "<configuration></configuration>";
        Path tempFile = Files.createTempFile("logback-test-", ".xml");
        Files.write(tempFile, xml.getBytes());

        // -----------------------------------------------------------------
        // 2. Build a real Context (ContextBase) so that status messages are
        //    collected and can be inspected after configuration.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // -----------------------------------------------------------------
        // 3. Initialise the configurator with the required collaborators.
        // -----------------------------------------------------------------
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore());          // no rules – we only care about parsing
        configurator.setSaxEventRecorder(new SaxEventRecorder()); // records SAX events for later inspection

        // -----------------------------------------------------------------
        // 4. Execute the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(tempFile.toAbsolutePath().toString());

        // -----------------------------------------------------------------
        // 5. Verify that SAX events were recorded and that the root element
        //    is the expected <configuration> start element.
        // -----------------------------------------------------------------
        List<SaxEvent> events = configurator.getSaxEventRecorder().getSaxEventList();
        assertNotNull("SAX event list must not be null", events);
        assertFalse("At least one SAX event should have been recorded", events.isEmpty());

        // The first start‑element event should be the <configuration> element.
        SaxEvent firstStart = events.stream()
                .filter(e -> e.getEventType() == SaxEvent.EventType.START_ELEMENT)
                .findFirst()
                .orElse(null);
        assertNotNull("A START_ELEMENT event should be present", firstStart);
        assertEquals("Root element name must be 'configuration'",
                "configuration", firstStart.getName());

        // -----------------------------------------------------------------
        // 6. Ensure that no error status objects were added to the context.
        // -----------------------------------------------------------------
        List<Status> errorStatuses = StatusUtil.filterStatusListByLevel(
                context.getStatusManager().getCopyOfStatusList(),
                Status.ERROR);
        assertThat("Configuration should not produce error statuses", errorStatuses, empty());

        // -----------------------------------------------------------------
        // 7. Clean up the temporary file.
        // -----------------------------------------------------------------
        Files.deleteIfExists(tempFile);
    }
}
