package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import javax.xml.stream.XMLStreamConstants;

/**
 * Tests for {@link StaxEventRecorder#recordEvents(java.io.InputStream)}.
 */
public class StaxEventRecorder_recordEvents_1_STest {

    @Test
    public void testRecordEvents() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a tiny XML document that contains a root element and a child with an attribute
        String xml = "<root><child attr=\"value\"/></root>";
        InputStream xmlStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // the recorder under test
        StaxEventRecorder recorder = new StaxEventRecorder();

        // StaxEventRecorder expects a Context; a mock is sufficient for the test
        Context mockContext = Mockito.mock(Context.class);
        recorder.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        recorder.recordEvents(xmlStream);

        // ----- assert --------------------------------------------------------
        // the recorder must have produced a non‑null, non‑empty event list
        List<StaxEvent> events = recorder.getEventList();
        assertNotNull("Event list should not be null", events);
        assertFalse("Event list should contain at least one event", events.isEmpty());

        // there must be a START_ELEMENT event whose element path is exactly "root"
        boolean rootStartFound = events.stream()
                .anyMatch(e -> e.getEventType() == XMLStreamConstants.START_ELEMENT
                        && e.getElementPath() != null
                        && "root".equals(e.getElementPath().toString()));

        assertTrue("A START_ELEMENT event for <root> should be recorded", rootStartFound);
    }
}
