package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock Context and the interpreter instance
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // ------------------------------------------------------------
        // Use reflection to obtain the private event list that the
        // interpreter fills while parsing.
        // ------------------------------------------------------------
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(interpreter);

        // ------------------------------------------------------------
        // Act – invoke startDocument() and verify that it does not add
        // any events to the list.
        // ------------------------------------------------------------
        interpreter.startDocument();
        assertTrue("event list must be empty after startDocument()", eventList.isEmpty());

        // ------------------------------------------------------------
        // Act – feed a simple startElement event (e.g. <root/>)
        // ------------------------------------------------------------
        String uri = "";
        String localName = "root";
        String qName = "root";
        Attributes attrs = new AttributesImpl(); // no attributes
        interpreter.startElement(uri, localName, qName, attrs);

        // ------------------------------------------------------------
        // Assert – exactly one event must have been recorded and it must
        // be a StartEvent whose name matches the element name.
        // ------------------------------------------------------------
        assertEquals("Exactly one event should have been recorded", 1, eventList.size());
        SaxEvent recorded = eventList.get(0);
        assertTrue("Recorded event must be a StartEvent", recorded instanceof StartEvent);

        // The StartEvent class exposes the element name via getName()
        // (the method is public in Logback). Use reflection only if the
        // method is not visible.
        String elementName;
        try {
            elementName = (String) recorded.getClass().getMethod("getName").invoke(recorded);
        } catch (NoSuchMethodException e) {
            // Fallback – the field may be named "name"
            Field nameField = recorded.getClass().getDeclaredField("name");
            nameField.setAccessible(true);
            elementName = (String) nameField.get(recorded);
        }

        assertEquals("The StartEvent name must match the element name", "root", elementName);
    }
}
