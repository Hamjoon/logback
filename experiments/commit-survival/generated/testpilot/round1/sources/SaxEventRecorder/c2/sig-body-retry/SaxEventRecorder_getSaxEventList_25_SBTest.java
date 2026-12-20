package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_25_SBTest {

    /**
     * Helper that reads a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + name + "' on " + target, e);
        }
    }

    /**
     * Helper that obtains a static int constant from {@link SaxEvent} if it exists,
     * otherwise returns the supplied fallback value.
     */
    private static int getStaticIntConstant(String name, int fallback) {
        try {
            Field f = SaxEvent.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Exception e) {
            // constant not present – use the fallback (the values used by Logback)
            return fallback;
        }
    }

    @Test
    public void testGetSaxEventList() {
        // Arrange – create a recorder with a minimal Context
        ContextBase context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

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

        // Resolve the (possible) constants – fall back to Logback's default values
        final int START_ELEMENT = getStaticIntConstant("START_ELEMENT", 1);
        final int CHARACTERS   = getStaticIntConstant("CHARACTERS",   3);
        final int END_ELEMENT  = getStaticIntConstant("END_ELEMENT",  2);

        // 1st event – START_ELEMENT
        SaxEvent startEvent = eventList.get(0);
        int startType = (int) getField(startEvent, "type");
        String startName = (String) getField(startEvent, "name");
        assertEquals("First event must be START_ELEMENT", START_ELEMENT, startType);
        assertEquals("Element name must be 'test'", "test", startName);

        // 2nd event – CHARACTERS
        SaxEvent charEvent = eventList.get(1);
        int charType = (int) getField(charEvent, "type");
        char[] cdata = (char[]) getField(charEvent, "cdata");
        assertEquals("Second event must be CHARACTERS", CHARACTERS, charType);
        assertEquals("Character data must match", "hello", new String(cdata));

        // 3rd event – END_ELEMENT
        SaxEvent endEvent = eventList.get(2);
        int endType = (int) getField(endEvent, "type");
        String endName = (String) getField(endEvent, "name");
        assertEquals("Third event must be END_ELEMENT", END_ELEMENT, endType);
        assertEquals("Element name must be 'test'", "test", endName);
    }
}
