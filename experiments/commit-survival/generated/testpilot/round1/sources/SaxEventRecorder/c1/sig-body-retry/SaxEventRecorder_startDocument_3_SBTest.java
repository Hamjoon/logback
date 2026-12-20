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
        // Arrange: create a Context and a ContextAware required by SaxEventRecorder
        Context context = new ContextBase();
        // ContextAwareImpl now requires a Context and a component name
        ContextAware contextAware = new ContextAwareImpl(context, "testComponent");

        // SaxEventRecorder's constructor expects a Context (not a ContextAware)
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act: invoke the method under test
        recorder.startDocument();

        // -----------------------------------------------------------------
        // The original test used a public getEventList() method and the
        // START_DOCUMENT constant. In the version of Logback used for this
        // kata those members are not public, so we obtain them via reflection.
        // -----------------------------------------------------------------

        // Retrieve the private 'eventList' field
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> events = (List<?>) eventListField.get(recorder);

        // Assert: the recorder should contain exactly one event
        assertEquals("Exactly one event should be recorded after startDocument()", 1, events.size());

        // The recorded event must be of type START_DOCUMENT
        Object event = events.get(0);
        // The Event inner class stores its type in a field named "type"
        Field typeField = event.getClass().getDeclaredField("type");
        typeField.setAccessible(true);
        int recordedType = (int) typeField.get(event);

        // Retrieve the (possibly non‑public) START_DOCUMENT constant
        Field startDocConst = SaxEventRecorder.class.getDeclaredField("START_DOCUMENT");
        startDocConst.setAccessible(true);
        int START_DOCUMENT = (int) startDocConst.get(null);

        assertEquals("The recorded event type must be START_DOCUMENT",
                START_DOCUMENT, recordedType);
    }
}
