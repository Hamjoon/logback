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

public class GenericXMLConfigurator_populateSaxEventRecorder_13_SBTest {

    @Test
    public void testPopulateSaxEventRecorder() throws JoranException {
        // -----------------------------------------------------------------
        // Arrange – a very small, well‑formed XML configuration and a real
        // ContextBase (the concrete implementation of Context used by
        // Logback).  The GenericXMLConfigurator instance is wired with this
        // context.
        // -----------------------------------------------------------------
        String xml = "<configuration>" +
                     "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/>" +
                     "</configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        Context context = new ContextBase();
        // GenericXMLConfigurator is abstract; use its concrete subclass.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        SaxEventRecorder recorder = configurator.populateSaxEventRecorder(inputSource);

        // -----------------------------------------------------------------
        // Assert – the recorder must contain a non‑empty list of SaxEvents
        // and at least one start‑element event whose name is "configuration".
        // -----------------------------------------------------------------
        assertNotNull("Recorder must not be null", recorder);
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Event list must not be null", events);
        assertFalse("Event list must contain at least one event", events.isEmpty());

        boolean foundConfigurationStart = false;
        for (SaxEvent e : events) {
            if (e instanceof StartEvent) {
                String name = ((StartEvent) e).getName();
                if ("configuration".equals(name)) {
                    foundConfigurationStart = true;
                    break;
                }
            }
        }
        assertTrue("Should have recorded a start‑element for <configuration>", foundConfigurationStart);
    }
}
