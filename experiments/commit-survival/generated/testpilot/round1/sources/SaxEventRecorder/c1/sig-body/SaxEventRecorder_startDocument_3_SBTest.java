package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_3_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange: create a ContextAware required by SaxEventRecorder
        Context context = new ContextBase();
        ContextAware contextAware = new ContextAwareImpl(context);
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // Act: invoke the method under test
        recorder.startDocument();

        // Assert: the recorder should contain exactly one event
        List<?> events = recorder.getEventList();
        assertEquals("Exactly one event should be recorded after startDocument()", 1, events.size());

        // The recorded event must be of type START_DOCUMENT
        Object event = events.get(0);
        // The Event inner class stores its type in a field named "type"
        Field typeField = event.getClass().getDeclaredField("type");
        typeField.setAccessible(true);
        int recordedType = (int) typeField.get(event);

        assertEquals("The recorded event type must be START_DOCUMENT",
                SaxEventRecorder.START_DOCUMENT, recordedType);
    }
}
