package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startDocument_3_STest {

    /**
     * Helper that uses reflection to read a (possibly private) field from an object.
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + fieldName + "' on " + target, e);
        }
    }

    @Test
    public void testStartDocument() throws SAXException {
        // Arrange – create a recorder and a mock Context
        Context mockContext = Mockito.mock(Context.class);
        // SaxEventRecorder does not have a no‑arg constructor; use the one that takes a Context.
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext);

        // Act – start a new document
        recorder.startDocument();

        // -----------------------------------------------------------------
        // The recorder keeps its internal state in private fields.
        // We access them via reflection so the test can compile against the
        // public API only.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<?> eventList = (List<?>) getField(recorder, "eventList");
        ElementPath path = (ElementPath) getField(recorder, "elementPath");

        // Assert – the internal event list must be initialised and contain the START_DOCUMENT event
        assertNotNull("Event list should be created after startDocument()", eventList);
        assertFalse("Event list should contain at least the START_DOCUMENT event", eventList.isEmpty());
        assertEquals("Only the START_DOCUMENT event should be present initially",
                1, eventList.size());

        // The element path must be empty after startDocument()
        assertNotNull("ElementPath should be initialised", path);
        assertEquals("ElementPath depth must be zero after startDocument()", 0, path.size());

        // -----------------------------------------------------------------
        // Additional sanity check – after a startElement the recorder must
        // record a second event and the element path must grow.
        // -----------------------------------------------------------------
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        recorder.startElement("", "", "root", mockAttrs);

        // path reference is still valid – its size should now be 1
        assertEquals("ElementPath depth must be one after a startElement", 1, path.size());

        assertEquals("Two events (START_DOCUMENT + START_ELEMENT) must be recorded",
                2, eventList.size());

        // Verify that the second event corresponds to the start element we just added.
        // SaxEvent's toString() contains the event type, so we can check for the element name.
        String secondEventString = eventList.get(1).toString();
        assertTrue("Second event should represent the start of element 'root'",
                secondEventString.contains("root"));
    }
}
