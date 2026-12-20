package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_3_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // Arrange – create a recorder with a minimal Context implementation
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Act – invoke the method under test
        recorder.startDocument();

        // Assert – a single START_DOCUMENT event is recorded
        List<?> events = recorder.getSaxEventList();
        assertNotNull("Event list must not be null", events);
        assertEquals("Exactly one event should be recorded after startDocument()", 1, events.size());

        Object recordedEvent = events.get(0);
        assertNotNull("Recorded event must not be null", recordedEvent);

        // The SaxEvent class is not public, so we use reflection to inspect its 'type' field
        Class<?> saxEventClass = recordedEvent.getClass();
        Field typeField = saxEventClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Object typeValue = typeField.get(recordedEvent);
        assertNotNull("Event type must not be null", typeValue);
        // The enum constant's name should be START_DOCUMENT
        assertEquals("The recorded event must be of type START_DOCUMENT",
                "START_DOCUMENT", typeValue.toString());

        // Assert – the element path must be reset (empty)
        // ElementPath is a private field inside SaxEventRecorder, accessed via reflection
        Field epField = SaxEventRecorder.class.getDeclaredField("elementPath");
        epField.setAccessible(true);
        ElementPath elementPath = (ElementPath) epField.get(recorder);
        assertNotNull("ElementPath must not be null", elementPath);
        assertEquals("ElementPath should be empty after startDocument()", 0, elementPath.size());
    }
}
