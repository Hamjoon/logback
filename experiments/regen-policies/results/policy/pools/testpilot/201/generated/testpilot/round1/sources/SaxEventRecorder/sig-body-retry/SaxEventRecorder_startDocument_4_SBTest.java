package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_4_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange: create a recorder with the required constructor arguments
        // (the constructor needs a Context and an ElementPath)
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase(), new ElementPath());

        // Act: invoke the method under test
        recorder.startDocument();

        // -----------------------------------------------------------------
        // Use reflection to inspect the internal state of SaxEventRecorder
        // -----------------------------------------------------------------

        // 1) Retrieve the recorded events list
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> eventList = (List<Object>) eventListField.get(recorder);

        // Assert that exactly one event has been recorded
        assertEquals("Exactly one event must be recorded after startDocument()", 1, eventList.size());

        // 2) Verify that the recorded event is of type START_DOCUMENT
        Object recordedEvent = eventList.get(0);
        Class<?> saxEventClass = Class.forName("ch.qos.logback.core.joran.event.SaxEventRecorder$SaxEvent");
        Method getTypeMethod = saxEventClass.getMethod("getType");
        int recordedType = (int) getTypeMethod.invoke(recordedEvent);

        // The constant START_DOCUMENT is defined inside the inner SaxEvent class
        int START_DOCUMENT = (int) saxEventClass.getField("START_DOCUMENT").getInt(null);
        assertEquals("The recorded event must be of type START_DOCUMENT", START_DOCUMENT, recordedType);

        // 3) Verify that the element path has been reset (size == 0)
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        Object elementPath = elementPathField.get(recorder);
        Method sizeMethod = elementPath.getClass().getMethod("size");
        int pathSize = (int) sizeMethod.invoke(elementPath);
        assertEquals("ElementPath should be reset to empty after startDocument()", 0, pathSize);
    }
}
