package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventRecorder_recordEvents_1_STest {

    /**
     * Helper that extracts the internal {@code eventList} from a {@link SaxEventRecorder}
     * using reflection. This works regardless of whether the recorder exposes a public
     * accessor method.
     */
    @SuppressWarnings("unchecked")
    private static List<SaxEvent> getRecordedEvents(SaxEventRecorder recorder) throws Exception {
        // Try the public accessor first (if it exists in the current version)
        try {
            return (List<SaxEvent>) recorder.getClass()
                                            .getMethod("getEventList")
                                            .invoke(recorder);
        } catch (NoSuchMethodException ignored) {
            // Fall back to direct field access
            Field f = recorder.getClass().getDeclaredField("eventList");
            f.setAccessible(true);
            return (List<SaxEvent>) f.get(recorder);
        }
    }

    @Test
    public void testRecordEvents() throws Exception {
        // ----- 1. Successful parsing -------------------------------------------------
        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // SaxEventRecorder requires a Context (and optionally an ElementPath)
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());
        recorder.recordEvents(is);

        List<SaxEvent> events = getRecordedEvents(recorder);
        assertNotNull("Event list must not be null", events);
        // At least startElement(root), startElement(child), characters, endElement(child), endElement(root)
        assertTrue("There should be several events recorded", events.size() >= 5);

        // Verify that a start‑element event for <child> is present.
        // In Logback the concrete class for a start‑element is {@link StartEvent}.
        boolean foundChildStart = false;
        for (SaxEvent e : events) {
            if (e instanceof StartEvent) {
                StartEvent se = (StartEvent) e;
                if ("child".equals(se.getName())) {
                    foundChildStart = true;
                    break;
                }
            }
        }
        assertTrue("Recorded events must contain a start element for <child>", foundChildStart);

        // ----- 2. Failure on malformed XML -------------------------------------------
        String badXml = "<root><child></root>"; // missing closing tag for <child>
        InputStream badIs = new ByteArrayInputStream(badXml.getBytes(StandardCharsets.UTF_8));

        SaxEventRecorder badRecorder = new SaxEventRecorder(new ContextBase());

        try {
            badRecorder.recordEvents(badIs);
            fail("Expected JoranException when parsing malformed XML");
        } catch (JoranException expected) {
            // Expected – the recorder should wrap the SAXParseException in a JoranException
            assertNotNull("Exception message should be present", expected.getMessage());
        }
    }
}
