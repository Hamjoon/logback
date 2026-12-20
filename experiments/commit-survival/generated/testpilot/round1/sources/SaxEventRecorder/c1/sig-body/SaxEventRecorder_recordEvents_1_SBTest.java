package ch.qos.logback.core.joran.event;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

/**
 * Test for {@link SaxEventRecorder#recordEvents(java.io.InputStream)}.
 * The test feeds a tiny XML document to the recorder and verifies that
 * the expected SAX events (start/end document, start elements, etc.) are
 * present in the recorded event list.
 */
public class SaxEventRecorder_recordEvents_1_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a simple XML document as an InputStream
        // -----------------------------------------------------------------
        String xml = "<root><child attr=\"value\">text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        // -----------------------------------------------------------------
        // 2. Create the recorder and invoke the method under test
        // -----------------------------------------------------------------
        SaxEventRecorder recorder = new SaxEventRecorder();
        // The method should not throw any exception for well‑formed XML
        recorder.recordEvents(is);

        // -----------------------------------------------------------------
        // 3. Retrieve the recorded events
        // -----------------------------------------------------------------
        List<?> events = recorder.getEventList();

        // -----------------------------------------------------------------
        // 4. Basic sanity checks
        // -----------------------------------------------------------------
        assertNotNull("The event list must not be null", events);
        // At minimum we expect START_DOCUMENT and END_DOCUMENT
        assertThat("There should be at least two events (start/end document)",
                events.size(), greaterThanOrEqualTo(2));

        // -----------------------------------------------------------------
        // 5. Verify the first and last events are document boundaries
        // -----------------------------------------------------------------
        Object first = events.get(0);
        Object last  = events.get(events.size() - 1);

        assertThat("First event must be START_DOCUMENT",
                first, hasProperty("type", equalTo(SaxEventRecorder.EventType.START_DOCUMENT)));
        assertThat("Last event must be END_DOCUMENT",
                last,  hasProperty("type", equalTo(SaxEventRecorder.EventType.END_DOCUMENT)));

        // -----------------------------------------------------------------
        // 6. Verify that start‑element events for <root> and <child> are present
        // -----------------------------------------------------------------
        boolean foundRootStart  = false;
        boolean foundChildStart = false;

        for (Object ev : events) {
            if (ev instanceof SaxEventRecorder.Event) {
                SaxEventRecorder.Event e = (SaxEventRecorder.Event) ev;
                if (e.getType() == SaxEventRecorder.EventType.START_ELEMENT) {
                    if ("root".equals(e.getName())) {
                        foundRootStart = true;
                    } else if ("child".equals(e.getName())) {
                        foundChildStart = true;
                    }
                }
            }
        }

        assertTrue("A START_ELEMENT event for <root> must be recorded", foundRootStart);
        assertTrue("A START_ELEMENT event for <child> must be recorded", foundChildStart);
    }
}
