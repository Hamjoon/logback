package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SaxEventRecorder#recordEvents(InputSource)}.
 */
public class SaxEventRecorder_recordEvents_2_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // a tiny, well‑formed XML fragment that Logback can parse
        String xml = "<configuration>"
                + "  <appender name=\"STDOUT\" class=\"ch.qos.logback.core.ConsoleAppender\"/>"
                + "</configuration>";

        InputSource source = new InputSource(new StringReader(xml));

        // create the recorder and give it a dummy context (required for status handling)
        Context ctx = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(ctx);   // use the constructor that accepts a Context

        // invoke the method under test and capture the recorded events
        List<SaxEvent> events = recorder.recordEvents(source);

        // verify that events have been recorded
        assertNotNull("event list must not be null", events);
        assertThat("at least a few events should have been recorded",
                events.size(), greaterThan(0));

        // the first event is the start of the <configuration> element
        assertEquals("configuration", events.get(0).getElementName());

        // the second event is the start of the <appender> element
        assertEquals("appender", events.get(1).getElementName());

        // the last event is the end of the <configuration> element
        int lastIdx = events.size() - 1;
        assertEquals("configuration", events.get(lastIdx).getElementName());
    }
}
