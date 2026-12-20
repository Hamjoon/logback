package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;

public class SaxEventRecorder_recordEvents_1_SBTest {

    @Test
    public void testRecordEvents() throws Exception {
        // a tiny, well‑formed Logback configuration fragment
        String xml = "<configuration>"
                   + "  <appender name='STDOUT' class='ch.qos.logback.core.ConsoleAppender'/>"
                   + "</configuration>";
        ByteArrayInputStream is = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        // set up a ContextAware required by SaxEventRecorder
        Context context = new ContextBase();
        // ContextAwareImpl now requires a name argument
        ContextAware ca = new ContextAwareImpl(context, "test");
        // SaxEventRecorder expects a Context (not a ContextAware) in this version
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // invoke the method under test
        recorder.recordEvents(is);

        // verify that events have been recorded
        List<SaxEvent> events = recorder.getEventList();
        assertNotNull("Event list must not be null", events);
        assertThat("At least one event should have been recorded", events.size(), greaterThan(0));

        // first event should be the start of the <configuration> element
        SaxEvent first = events.get(0);
        assertEquals("First event must be a START_ELEMENT", SaxEvent.START_ELEMENT, first.getType());
        assertEquals("First element name must be 'configuration'", "configuration", first.getName());

        // there must be a START_ELEMENT for the <appender> element somewhere in the list
        boolean foundAppender = events.stream()
                .anyMatch(e -> e.getType() == SaxEvent.START_ELEMENT && "appender".equals(e.getName()));
        assertTrue("The 'appender' start element should be present", foundAppender);
    }
}
