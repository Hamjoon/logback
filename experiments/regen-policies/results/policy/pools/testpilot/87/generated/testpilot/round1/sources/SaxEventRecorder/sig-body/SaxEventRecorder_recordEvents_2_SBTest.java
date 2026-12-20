package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_recordEvents_2_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a tiny but well‑formed XML configuration that Logback can
        //    parse. The content is not important – we only need to verify that
        //    the recorder creates events for the elements that appear.
        // -----------------------------------------------------------------
        String xml = ""
                + "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\">"
                + "    <layout class=\"ch.qos.logback.classic.PatternLayout\">"
                + "      <pattern>%msg%n</pattern>"
                + "    </layout>"
                + "  </appender>"
                + "</configuration>";

        InputSource source = new InputSource(new StringReader(xml));

        // -----------------------------------------------------------------
        // 2. Create a SaxEventRecorder and give it a (mock) Context.  The
        //    recorder extends ContextAwareImpl, so setContext is sufficient.
        // -----------------------------------------------------------------
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(mockContext);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.  Any JoranException should cause
        //    the test to fail.
        // -----------------------------------------------------------------
        recorder.recordEvents(source);

        // -----------------------------------------------------------------
        // 4. Verify that events have been recorded.  The recorder stores the
        //    events in an internal list that can be accessed via getEventList().
        // -----------------------------------------------------------------
        List<SaxEvent> events = recorder.getEventList();
        assertNotNull("Event list must not be null", events);
        assertThat("At least a few events must have been recorded", events.size(), greaterThan(0));

        // -----------------------------------------------------------------
        // 5. The first start‑element event should correspond to the root
        //    element <configuration>.  We locate the first START_ELEMENT
        //    event and check its element name.
        // -----------------------------------------------------------------
        SaxEvent firstStartElement = null;
        for (SaxEvent e : events) {
            if (e.getEventType() == SaxEvent.EventType.START_ELEMENT) {
                firstStartElement = e;
                break;
            }
        }
        assertNotNull("A START_ELEMENT event should be present", firstStartElement);
        ElementPath path = firstStartElement.getElementPath();
        assertNotNull("ElementPath must be present for the start element", path);
        assertEquals("Root element name must be 'configuration'", "configuration", path.getElementName());

        // -----------------------------------------------------------------
        // 6. Additionally, ensure that an END_ELEMENT for the same element
        //    appears later in the list.
        // -----------------------------------------------------------------
        boolean foundEnd = false;
        for (SaxEvent e : events) {
            if (e.getEventType() == SaxEvent.EventType.END_ELEMENT) {
                ElementPath p = e.getElementPath();
                if (p != null && "configuration".equals(p.getElementName())) {
                    foundEnd = true;
                    break;
                }
            }
        }
        assertTrue("END_ELEMENT for 'configuration' must be recorded", foundEnd);
    }
}
