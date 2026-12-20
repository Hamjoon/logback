package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_getSaxEventList_25_STest {

    /**
     * Helper that invokes a no‑arg method via reflection.
     * Returns {@code null} if the method cannot be found or invoked.
     */
    private static Object invoke(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Exception e) {
            // In the context of this test we treat any reflection problem as a failure.
            fail("Reflection error while invoking '" + methodName + "' on " + target.getClass() + ": " + e);
            return null; // unreachable
        }
    }

    @Test
    public void testGetSaxEventList() {
        // Arrange: create a recorder with a dummy ContextAware (the constructor now needs a name argument)
        ContextAwareImpl contextAware = new ContextAwareImpl(new ContextBase(), "test");
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // Act: feed a simple XML fragment: <root>hello</root>
        String qName = "root";
        Attributes emptyAttrs = new AttributesImpl();

        // start element <root>
        recorder.startElement("", "", qName, emptyAttrs);

        // characters "hello"
        char[] chars = "hello".toCharArray();
        recorder.characters(chars, 0, chars.length);

        // end element </root>
        recorder.endElement("", "", qName);

        // Retrieve the recorded events
        List<SaxEvent> events = recorder.getSaxEventList();

        // Assert: three events recorded in the correct order
        assertNotNull("Event list should not be null", events);
        assertEquals("Exactly three events should be recorded", 3, events.size());

        SaxEvent startEvent = events.get(0);
        SaxEvent charactersEvent = events.get(1);
        SaxEvent endEvent = events.get(2);

        // -----------------------------------------------------------------
        // Verify event types – using reflection to stay compatible with
        // different Logback versions where the API may have changed.
        // -----------------------------------------------------------------
        Object startType = invoke(startEvent, "getEventType");
        Object charType   = invoke(charactersEvent, "getEventType");
        Object endType    = invoke(endEvent, "getEventType");

        assertNotNull("Start event type should not be null", startType);
        assertNotNull("Characters event type should not be null", charType);
        assertNotNull("End event type should not be null", endType);

        // The enum's {@code toString()} yields the constant name (e.g. "START_ELEMENT")
        assertEquals("START_ELEMENT", startType.toString());
        assertEquals("CHARACTERS",   charType.toString());
        assertEquals("END_ELEMENT",  endType.toString());

        // -----------------------------------------------------------------
        // Verify element name for start and end events
        // -----------------------------------------------------------------
        Object startPath = invoke(startEvent, "getElementPath");
        Object endPath   = invoke(endEvent,   "getElementPath");

        assertNotNull("Start event element path should not be null", startPath);
        assertNotNull("End event element path should not be null",   endPath);

        String startLastName = (String) invoke(startPath, "getLastElementName");
        String endLastName   = (String) invoke(endPath,   "getLastElementName");

        assertEquals("Start event element name", qName, startLastName);
        assertEquals("End event element name",   qName, endLastName);

        // -----------------------------------------------------------------
        // Verify character data
        // -----------------------------------------------------------------
        String body = (String) invoke(charactersEvent, "getBody");
        assertEquals("Character data should match", "hello", body);
    }
}
