package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_26_STest {

    /**
     * Helper that obtains the event “type” from a {@link SaxEvent} instance.
     * Works with both the old API (int getType()) and the newer API (enum getEventType()).
     */
    private static Object getEventType(SaxEvent event) throws Exception {
        try {
            // Newer Logback versions expose getEventType()
            Method m = SaxEvent.class.getMethod("getEventType");
            return m.invoke(event);
        } catch (NoSuchMethodException e) {
            // Older versions expose getType()
            Method m = SaxEvent.class.getMethod("getType");
            return m.invoke(event); // returns Integer
        }
    }

    /**
     * Helper that obtains the element name from a {@link SaxEvent} instance.
     * Tries getName() first, then getElementName() (just in case).
     */
    private static String getEventName(SaxEvent event) throws Exception {
        try {
            Method m = SaxEvent.class.getMethod("getName");
            return (String) m.invoke(event);
        } catch (NoSuchMethodException e) {
            Method m = SaxEvent.class.getMethod("getElementName");
            return (String) m.invoke(event);
        }
    }

    /**
     * Helper that obtains the character data (body) from a {@link SaxEvent} instance.
     */
    private static String getEventBody(SaxEvent event) throws Exception {
        Method m = SaxEvent.class.getMethod("getBody");
        return (String) m.invoke(event);
    }

    /**
     * Retrieves the constant representing the given event type name from {@link SaxEvent}.
     * Works for both the enum (START_ELEMENT, END_ELEMENT, CHARACTERS) and the int constants.
     */
    private static Object getEventConstant(String constantName) throws Exception {
        // First try enum constant (newer versions)
        try {
            Class<?> enumClass = Class.forName("ch.qos.logback.core.joran.event.SaxEvent$EventType");
            return Enum.valueOf((Class<Enum>) enumClass, constantName);
        } catch (ClassNotFoundException | IllegalArgumentException e) {
            // Fallback to int constant field (older versions)
            Field f = SaxEvent.class.getField(constantName);
            return f.getInt(null);
        }
    }

    @Test
    public void testGetSaxEventList() throws Exception {
        // Arrange: create recorder with a concrete Context implementation
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Act: feed a simple sequence of SAX events
        String elementName = "testElement";
        String text = "some text";

        // start element
        recorder.startElement("", elementName, elementName, new AttributesImpl());

        // characters
        recorder.characters(text.toCharArray(), 0, text.length());

        // end element
        recorder.endElement("", elementName, elementName);

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();

        // Assert: we should have exactly three events in the correct order
        assertEquals("There should be three recorded events", 3, events.size());

        // Expected constants
        Object START_ELEMENT = getEventConstant("START_ELEMENT");
        Object CHARACTERS   = getEventConstant("CHARACTERS");
        Object END_ELEMENT  = getEventConstant("END_ELEMENT");

        // 1st event – START_ELEMENT
        SaxEvent startEvent = events.get(0);
        assertEquals("First event should be START_ELEMENT",
                START_ELEMENT, getEventType(startEvent));
        assertEquals("Element name should match", elementName, getEventName(startEvent));

        // 2nd event – CHARACTERS
        SaxEvent charEvent = events.get(1);
        assertEquals("Second event should be CHARACTERS",
                CHARACTERS, getEventType(charEvent));
        assertEquals("Character data should match", text, getEventBody(charEvent));

        // 3rd event – END_ELEMENT
        SaxEvent endEvent = events.get(2);
        assertEquals("Third event should be END_ELEMENT",
                END_ELEMENT, getEventType(endEvent));
        assertEquals("Element name should match", elementName, getEventName(endEvent));
    }
}
