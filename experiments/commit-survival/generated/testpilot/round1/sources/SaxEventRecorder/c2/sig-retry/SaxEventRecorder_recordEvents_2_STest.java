package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.TextEvent;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SaxEventRecorder#recordEvents(InputSource)}.
 */
public class SaxEventRecorder_recordEvents_2_STest {

    @Test
    public void testRecordEvents() throws JoranException {
        // Simple XML containing a root element, a child element and some text.
        String xml = "<root><child>text</child></root>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // Initialise the recorder with a dummy context.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Record the SAX events.
        recorder.recordEvents(inputSource);

        // Retrieve the recorded events.
        List<SaxEvent> events = recorder.getEventList();

        // Verify that a start‑event for the <root> element was recorded.
        boolean hasRootStart = events.stream()
                .anyMatch(e -> e instanceof StartEvent && "root".equals(((StartEvent) e).getName()));
        // Verify that a text‑event containing the string "text" was recorded.
        boolean hasChildText = events.stream()
                .anyMatch(e -> e instanceof TextEvent && "text".equals(((TextEvent) e).getBody()));

        assertTrue("The event list should contain a start event for <root>", hasRootStart);
        assertTrue("The event list should contain a text event with body \"text\"", hasChildText);
    }
}
