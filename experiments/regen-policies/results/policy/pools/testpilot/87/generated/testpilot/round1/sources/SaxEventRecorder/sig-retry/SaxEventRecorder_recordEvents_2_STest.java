package ch.qos.logback.core.joran.event;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_recordEvents_2_STest {

    @Test
    public void testRecordEvents() throws Exception {
        // ----- Arrange -------------------------------------------------------
        Context context = new ContextBase();
        // SaxEventRecorder does not have a no‑arg constructor; use the one that
        // takes a Context and an (initially empty) ElementPath.
        ElementPath elementPath = new ElementPath();
        SaxEventRecorder recorder = new SaxEventRecorder(context, elementPath);
        recorder.setContext(context);

        String xml = "<root><child attr='value'>text</child></root>";
        InputSource source = new InputSource(new StringReader(xml));

        // ----- Act -----------------------------------------------------------
        recorder.recordEvents(source);

        // ----- Assert --------------------------------------------------------
        // 1. The recorder must have produced a non‑null, non‑empty event list.
        List<?> events = recorder.getEventList();
        assertNotNull("Event list should not be null", events);
        assertFalse("Event list should contain events", events.isEmpty());

        // 2. The list must contain a StartEvent for the <child> element with the
        //    expected attribute value.
        boolean foundChildStart = false;
        for (Object ev : events) {
            if (ev instanceof StartEvent) {
                StartEvent se = (StartEvent) ev;
                if ("child".equals(se.getName())) {
                    foundChildStart = true;
                    assertEquals("Attribute 'attr' should have value 'value'",
                                 "value", se.getAttributeValue("attr"));
                }
            }
        }
        assertTrue("StartEvent for <child> element not found", foundChildStart);

        // 3. After processing the whole document the element path must be empty.
        ElementPath path = recorder.getElementPath();
        assertTrue("ElementPath should be empty after full parsing", path.isEmpty());
    }
}
