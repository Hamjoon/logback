package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_populateSaxEventRecorder_14_SBTest {

    @Test
    public void testPopulateSaxEventRecorder() throws Exception {
        // Arrange – create a minimal Logback context and a concrete configurator
        Context context = new ContextBase();
        // GenericXMLConfigurator is abstract; use its concrete subclass JoranConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Simple XML that Logback can parse – we only care about the SAX events, not the model
        String xml = "<configuration>" +
                     "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">" +
                     "    <encoder>" +
                     "      <pattern>%msg%n</pattern>" +
                     "    </encoder>" +
                     "  </appender>" +
                     "</configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // Act – invoke the method under test
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);

        // Assert – recorder is not null and contains expected SAX events
        assertNotNull("Recorder should not be null", recorder);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertFalse("Recorder should have captured at least one event", events.isEmpty());

        // Verify that a start‑element event for the root <configuration> element exists
        boolean foundRootStart = events.stream()
                .filter(e -> e instanceof StartEvent)
                .anyMatch(e -> "configuration".equals(((StartEvent) e).getElementName()));
        assertTrue("Recorder should contain a start element for <configuration>", foundRootStart);

        // Verify that the recorder kept the same context that was supplied to the configurator
        assertSame("Recorder's context must be the same as the configurator's context",
                context, recorder.getContext());
    }
}
