package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.event.SaxEvent;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_recordEvents_1_STest {

    @Test
    public void testRecordEvents() throws Exception {
        // ----- 1. Successful parsing -------------------------------------------------
        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new ContextBase()); // provide a minimal Context
        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getEventList();
        assertNotNull("Event list must not be null", events);
        // At least startElement(root), startElement(child), characters, endElement(child), endElement(root)
        assertTrue("There should be several events recorded", events.size() >= 5);

        // Verify that a start‑element event for <child> is present
        boolean foundChildStart = false;
        for (SaxEvent e : events) {
            if (e.getElementPath() != null &&
                "child".equals(e.getElementPath().getLastComponent().getLocalName())) {
                foundChildStart = true;
                break;
            }
        }
        assertTrue("Recorded events must contain a start element for <child>", foundChildStart);

        // ----- 2. Failure on malformed XML -------------------------------------------
        String badXml = "<root><child></root>"; // missing closing tag for <child>
        InputStream badIs = new ByteArrayInputStream(badXml.getBytes(StandardCharsets.UTF_8));

        SaxEventRecorder badRecorder = new SaxEventRecorder();
        badRecorder.setContext(new ContextBase());

        try {
            badRecorder.recordEvents(badIs);
            fail("Expected JoranException when parsing malformed XML");
        } catch (JoranException expected) {
            // Expected path – the recorder should wrap the SAXParseException in a JoranException
            assertNotNull("Exception message should be present", expected.getMessage());
        }
    }
}
