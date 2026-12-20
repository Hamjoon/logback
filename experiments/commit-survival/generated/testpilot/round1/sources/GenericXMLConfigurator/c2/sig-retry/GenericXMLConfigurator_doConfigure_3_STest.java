package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;

/**
 * Fixed version of the original test.  The original test tried to instantiate
 * {@code GenericXMLConfigurator} directly (it is abstract) and used
 * constructors that no longer exist in recent Logback releases.
 *
 * <p>The test now:
 * <ul>
 *   <li>uses a concrete subclass – {@link JoranConfigurator} – which extends
 *       {@code GenericXMLConfigurator};</li>
 *   <li>creates {@code SimpleRuleStore} and {@code SaxEventRecorder} with the
 *       required {@code Context} argument;</li>
 *   <li>keeps a reference to the {@code SaxEventRecorder} so that the recorded
 *       events can be inspected;</li>
 *   <li>checks that the first {@code START_ELEMENT} event corresponds to the
 *       root {@code <configuration>} element;</li>
 *   <li>verifies that no error‑level {@code Status} objects were added to the
 *       context (filtering manually to avoid version‑specific {@code StatusUtil}
 *       methods);</li>
 *   <li>cleans up the temporary file in a {@code finally} block.</li>
 * </ul>
 */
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
        // GenericXMLConfigurator is abstract – use its concrete subclass.
        JoranConfigurator configurator = new JoranConfigurator();

        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));

        // SaxEventRecorder needs a Context (and optionally an ElementPath).
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        configurator.setSaxEventRecorder(recorder);

        // -----------------------------------------------------------------
        // 4. Execute the method under test.
        // -----------------------------------------------------------------
        try {
            configurator.doConfigure(tempFile.toAbsolutePath().toString());
        } finally {
            // -----------------------------------------------------------------
            // 7. Clean up the temporary file (always executed).
            // -----------------------------------------------------------------
            Files.deleteIfExists(tempFile);
        }

        // -----------------------------------------------------------------
        // 5. Verify that SAX events were recorded and that the root element
        //    is the expected <configuration> start element.
        // -----------------------------------------------------------------
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("SAX event list must not be null", events);
        assertFalse("At least one SAX event should have been recorded", events.isEmpty());

        // Find the first START_ELEMENT event.
        SaxEvent firstStart = events.stream()
                .filter(e -> e.getEventType() == SaxEvent.EventType.START_ELEMENT)
                .findFirst()
                .orElse(null);
        assertNotNull("A START_ELEMENT event should be present", firstStart);

        // The START_ELEMENT event for the root element is represented by a
        // concrete subclass that provides the element name.
        String elementName = firstStart.getName(); // getName() exists on the concrete subclass
        assertEquals("Root element name must be 'configuration'", "configuration", elementName);

        // -----------------------------------------------------------------
        // 6. Ensure that no error status objects were added to the context.
        // -----------------------------------------------------------------
        List<Status> errorStatuses = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .collect(Collectors.toList());

        assertThat("Configuration should not produce error statuses", errorStatuses, empty());
    }
}
