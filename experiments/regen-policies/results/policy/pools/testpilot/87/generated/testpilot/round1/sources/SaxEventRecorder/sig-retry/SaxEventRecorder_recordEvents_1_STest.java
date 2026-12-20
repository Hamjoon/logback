package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SaxEventRecorder#recordEvents(java.io.InputStream)}.
 */
public class SaxEventRecorder_recordEvents_1_STest {

    @Test
    public void testRecordEvents() throws JoranException {
        // Simple XML document to be parsed
        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // Set up a recorder with a minimal context and an empty ElementPath
        Context context = new ContextBase();
        ElementPath elementPath = new ElementPath();
        SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);

        // Record the events
        recorder.recordEvents(is);

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();
        assertNotNull("Event list should not be null", events);
        assertThat("There should be at least a few events recorded", events,
                Matchers.hasSize(Matchers.greaterThan(0)));

        // Verify the first event is START_DOCUMENT
        SaxEvent first = events.get(0);
        assertEquals("First event must be START_DOCUMENT",
                SaxEvent.EventType.START_DOCUMENT, first.getType());

        // Collect the names of all START_ELEMENT events in order
        List<String> elementNames = new ArrayList<>();
        for (SaxEvent e : events) {
            if (e.getType() == SaxEvent.EventType.START_ELEMENT) {
                elementNames.add(e.getName());
            }
        }

        // The XML has two start elements: root and child, in that order
        assertThat("Start element names should match the XML structure", elementNames,
                Matchers.contains("root", "child"));
    }
}
