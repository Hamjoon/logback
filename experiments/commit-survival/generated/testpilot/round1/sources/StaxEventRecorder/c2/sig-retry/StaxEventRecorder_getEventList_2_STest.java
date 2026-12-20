package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class StaxEventRecorder_getEventList_2_STest {

    @Test
    public void testGetEventList() throws JoranException, Exception {
        /* -------------------------------------------------
         *  Arrange – create the recorder and the objects needed
         *  to fire events
         * ------------------------------------------------- */
        // StaxEventRecorder now requires a Context in its constructor
        Context context = Mockito.mock(Context.class);
        StaxEventRecorder recorder = new StaxEventRecorder(context);

        // ElementPath for a simple element named "root"
        ElementPath path = new ElementPath();
        path.push("root");

        // Mock Attributes – the recorder does not inspect them for this test
        Attributes attrs = Mockito.mock(Attributes.class);

        // -------------------------------------------------
        //  Act – fire a start‑element, characters and end‑element event
        // -------------------------------------------------
        // The current API uses the element name as an explicit argument
        recorder.startElement(path, "root", attrs);

        String text = "hello world";
        // characters are recorded via the SAX‑style method signature
        recorder.characters(text.toCharArray(), 0, text.length());

        // endElement also receives the element name explicitly
        recorder.endElement(path, "root");

        // -------------------------------------------------
        //  Retrieve the recorded events
        // -------------------------------------------------
        List<?> events = recorder.getEventList();

        // -------------------------------------------------
        //  Assert – we expect exactly three events in the correct order
        // -------------------------------------------------
        assertEquals("There should be three recorded events", 3, events.size());

        // Helper to read private fields via reflection
        Class<?> eventClass = events.get(0).getClass();
        Field typeField = eventClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Field elementPathField = eventClass.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        Field textField = null;
        try {
            textField = eventClass.getDeclaredField("text");
            textField.setAccessible(true);
        } catch (NoSuchFieldException ignored) {
            // not all events have a 'text' field – that's fine
        }

        // 1st event – START_ELEMENT
        Object startEvent = events.get(0);
        Object startType = typeField.get(startEvent);
        assertEquals("First event must be START_ELEMENT",
                "START_ELEMENT", startType.toString());

        ElementPath startPath = (ElementPath) elementPathField.get(startEvent);
        assertEquals("Element name of START_ELEMENT must be 'root'",
                "root", startPath.peekLast());

        // 2nd event – CHARACTERS
        Object charEvent = events.get(1);
        Object charType = typeField.get(charEvent);
        assertEquals("Second event must be CHARACTERS",
                "CHARACTERS", charType.toString());

        assertNotNull("CHARACTERS event should contain a 'text' field", textField);
        String recordedText = (String) textField.get(charEvent);
        assertEquals("Character data must match the supplied text",
                text, recordedText);

        // 3rd event – END_ELEMENT
        Object endEvent = events.get(2);
        Object endType = typeField.get(endEvent);
        assertEquals("Third event must be END_ELEMENT",
                "END_ELEMENT", endType.toString());

        ElementPath endPath = (ElementPath) elementPathField.get(endEvent);
        assertEquals("Element name of END_ELEMENT must be 'root'",
                "root", endPath.peekLast());
    }
}
