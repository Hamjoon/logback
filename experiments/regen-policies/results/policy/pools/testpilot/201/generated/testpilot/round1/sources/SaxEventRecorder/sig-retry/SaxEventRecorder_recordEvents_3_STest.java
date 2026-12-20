package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_recordEvents_3_STest {

    @Test
    public void testRecordEvents() throws JoranException {
        // -----------------------------------------------------------------
        // Arrange – a very small XML document and a recorder with a context
        // -----------------------------------------------------------------
        String xml = "<root><child attr=\"value\"/></root>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        // SaxEventRecorder does not have a no‑arg constructor; it requires a Context.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // -----------------------------------------------------------------
        // Act – record the SAX events from the InputSource
        // -----------------------------------------------------------------
        recorder.recordEvents(inputSource);

        // -----------------------------------------------------------------
        // Assert – the recorded events follow the expected SAX event order
        // -----------------------------------------------------------------
        // The public API of SaxEventRecorder provides getEventList().
        List<SaxEvent> events = recorder.getEventList();

        // there must be at least the start/end document events plus the two elements
        assertThat(events, hasSize(greaterThanOrEqualTo(5)));

        // first event: startDocument
        assertThat(events.get(0).getType(), is(SaxEvent.START_DOCUMENT));

        // second event: startElement "root"
        assertThat(events.get(1).getType(), is(SaxEvent.START_ELEMENT));
        assertThat(events.get(1).getName(), is("root"));

        // third event: startElement "child"
        assertThat(events.get(2).getType(), is(SaxEvent.START_ELEMENT));
        assertThat(events.get(2).getName(), is("child"));

        // fourth event: endElement "child"
        assertThat(events.get(3).getType(), is(SaxEvent.END_ELEMENT));
        assertThat(events.get(3).getName(), is("child"));

        // fifth event: endElement "root"
        assertThat(events.get(4).getType(), is(SaxEvent.END_ELEMENT));
        assertThat(events.get(4).getName(), is("root"));

        // last event: endDocument (if more events were recorded, the last one must be it)
        assertThat(events.get(events.size() - 1).getType(), is(SaxEvent.END_DOCUMENT));
    }
}
