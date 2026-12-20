package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_12_STest {

    @Test
    public void testEndElement() throws Exception {
        // Create a suitable Context for the recorder
        Context context = new ContextBase();

        // Create the recorder using the constructor that accepts a Context
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Access the private event list
        @SuppressWarnings("unchecked")
        List<Object> eventList = (List<Object>) getPrivateField(recorder, "eventList");
        assertTrue("event list should be empty before any events", eventList.isEmpty());

        // Record a start element so that the internal elementPath is not empty
        recorder.startElement("", "parent", "parent", new AttributesImpl());

        // Verify that a StartEvent was recorded
        assertEquals("event list should contain one event after startElement", 1, eventList.size());
        Object startEvent = eventList.get(0);
        assertEquals("StartEvent expected", "StartEvent", startEvent.getClass().getSimpleName());

        // Record the corresponding end element
        recorder.endElement("", "parent", "parent");

        // After endElement we expect a second event (EndEvent)
        assertEquals("event list should contain two events after endElement", 2, eventList.size());
        Object endEvent = eventList.get(1);
        assertEquals("EndEvent expected", "EndEvent", endEvent.getClass().getSimpleName());

        // The EndEvent should expose the element name "parent"
        // EndEvent defines a getName() method; invoke it via reflection
        String endName = (String) invokeMethod(endEvent, "getName");
        assertEquals("parent", endName);

        // Verify that the elementPath has been popped back to depth 0
        ElementPath elementPath = (ElementPath) getPrivateField(recorder, "elementPath");
        int depth = (int) invokeMethod(elementPath, "getDepth");
        assertEquals("elementPath should be empty after matching endElement", 0, depth);
    }

    // -------------------------------------------------------------------------
    // Helper reflection utilities
    // -------------------------------------------------------------------------

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Object invokeMethod(Object target, String methodName, Object... args) throws Exception {
        Class<?>[] argTypes = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            argTypes[i] = args[i].getClass();
        }
        java.lang.reflect.Method m = target.getClass().getMethod(methodName, argTypes);
        return m.invoke(target, args);
    }
}
