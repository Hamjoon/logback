package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_25_SBTest {

    @Test
    public void testGetSaxEventList() {
        // Arrange – create a recorder and feed it a few SAX events
        SaxEventRecorder recorder = new SaxEventRecorder();

        // start element <test id="123">
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");
        recorder.startElement("", "test", "test", attrs);

        // character data "hello"
        char[] chars = "hello".toCharArray();
        recorder.characters(chars, 0, chars.length);

        // end element </test>
        recorder.endElement("", "test", "test");

        // Act – retrieve the internal list
        List<SaxEvent> eventList = recorder.getSaxEventList();

        // Assert – the list reflects exactly the events we sent
        assertNotNull("The returned list must not be null", eventList);
        assertEquals("There should be three recorded events", 3, eventList.size());

        // 1st event – START_ELEMENT
        SaxEvent startEvent = eventList.get(0);
        assertEquals("First event must be START_ELEMENT",
                SaxEvent.START_ELEMENT, startEvent.getType());
        assertEquals("Element name must be 'test'",
                "test", startEvent.getName());

        // 2nd event – CHARACTERS
        SaxEvent charEvent = eventList.get(1);
        assertEquals("Second event must be CHARACTERS",
                SaxEvent.CHARACTERS, charEvent.getType());
        assertEquals("Character data must match",
                "hello", new String(charEvent.getCdata()));

        // 3rd event – END_ELEMENT
        SaxEvent endEvent = eventList.get(2);
        assertEquals("Third event must be END_ELEMENT",
                SaxEvent.END_ELEMENT, endEvent.getType());
        assertEquals("Element name must be 'test'",
                "test", endEvent.getName());
    }
}
