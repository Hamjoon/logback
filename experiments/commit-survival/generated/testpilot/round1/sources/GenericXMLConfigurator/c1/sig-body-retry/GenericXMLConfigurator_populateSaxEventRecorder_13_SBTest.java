package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_populateSaxEventRecorder_13_SBTest {

    @Test
    public void testPopulateSaxEventRecorder() throws JoranException {
        // Arrange – a simple XML configuration and a configurator with a real context
        String xml = "<configuration>" +
                     "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/>" +
                     "</configuration>";
        InputSource source = new InputSource(
                new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

        // GenericXMLConfigurator is abstract; use a concrete subclass (JoranConfigurator)
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(new ContextBase());

        // Act – invoke the method under test
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(source);

        // Assert – recorder is not null and contains expected SAX events
        assertNotNull("Recorder should not be null", recorder);
        // In recent Logback versions the method is getEvents()
        List<SaxEvent> events = recorder.getEvents();
        assertThat("Recorder should have recorded at least one event", events, is(not(empty())));

        // Verify that a start‑element event for <configuration> is present
        boolean foundConfigurationStart = events.stream()
                .filter(e -> e instanceof StartEvent)
                .map(e -> (StartEvent) e)
                .anyMatch(se -> "configuration".equals(se.getName()));
        assertTrue("Recorded events should contain a start element named 'configuration'",
                foundConfigurationStart);
    }
}
