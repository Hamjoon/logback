package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.joran.event.SaxEventRecorder.Event;
import org.junit.Test;
import org.xml.sax.InputSource;

import java.io.StringReader;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_recordEvents_2_SBTest {

    @Test
    public void testRecordEvents() throws JoranException {
        // -----------------------------------------------------------------
        // Arrange – a tiny, well‑formed XML document and a recorder instance
        // -----------------------------------------------------------------
        String xml = "<configuration>" +
                     "  <appender name=\"FILE\" class=\"ch.qos.logback.core.FileAppender\"/>" +
                     "</configuration>";
        InputSource inputSource = new InputSource(new StringReader(xml));

        Context context = new ContextBase();
        ContextAware ca = new ContextAwareImpl(context, "SaxEventRecorderTest");
        SaxEventRecorder recorder = new SaxEventRecorder(ca);

        // -----------------------------------------------------------------
        // Act – record the SAX events from the InputSource
        // -----------------------------------------------------------------
        recorder.recordEvents(inputSource);

        // -----------------------------------------------------------------
        // Assert – verify that the expected sequence of events was captured
        // -----------------------------------------------------------------
        List<Event> events = recorder.getEventList();
        assertThat("event list must not be null", events, is(notNullValue()));
        assertThat("at least three events (startDocument, startElement, endDocument)", events.size(), greaterThanOrEqualTo(3));

        // 0 – startDocument
        Event startDoc = events.get(0);
        assertThat(startDoc.getType(), is(Event.Type.START_DOCUMENT));

        // 1 – startElement <configuration>
        Event startConfig = events.get(1);
        assertThat(startConfig.getType(), is(Event.Type.START_ELEMENT));
        assertThat(startConfig.getName(), is("configuration"));

        // 2 – startElement <appender .../>
        Event startAppender = events.get(2);
        assertThat(startAppender.getType(), is(Event.Type.START_ELEMENT));
        assertThat(startAppender.getName(), is("appender"));
        assertThat(startAppender.getAttributes().getValue("name"), is("FILE"));
        assertThat(startAppender.getAttributes().getValue("class"), is("ch.qos.logback.core.FileAppender"));

        // The last event should be END_DOCUMENT
        Event endDoc = events.get(events.size() - 1);
        assertThat(endDoc.getType(), is(Event.Type.END_DOCUMENT));
    }
}
