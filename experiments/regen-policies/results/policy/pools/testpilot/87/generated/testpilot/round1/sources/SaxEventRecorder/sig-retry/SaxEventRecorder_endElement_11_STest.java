package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_11_STest {

    @Test
    public void testEndElement() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a recorder and initialise it with a dummy context
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // SaxEventRecorder does not have a no‑arg constructor; use the one that
        // accepts a Context (the ElementPath argument is optional and can be
        // omitted – the recorder will create its own internal path).
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // In the current Logback version the recorder does not require an
        // explicit start() call – the constructor performs the necessary
        // initialisation.  If a start method becomes available in a future
        // version the call can be re‑added without affecting the test logic.
        // recorder.start();   // (not needed for the version under test)

        // ---------------------------------------------------------------
        // Act – record a start‑element followed by an end‑element event
        // ---------------------------------------------------------------
        String namespaceURI = "";
        String localName = "";
        String qName = "root";

        // startElement needs an Attributes object; an empty one is sufficient
        recorder.startElement(namespaceURI, localName, qName, new AttributesImpl());

        // now record the matching end element
        recorder.endElement(namespaceURI, localName, qName);

        // ---------------------------------------------------------------
        // Assert – verify that the recorder contains the expected events
        // ---------------------------------------------------------------
        // 1. The internal event list must contain exactly two events:
        //    a StartEvent and an EndEvent.
        List<?> events = getEventListViaReflection(recorder);
        assertEquals("Two events should have been recorded", 2, events.size());

        // 2. The second event must be an instance of the inner class EndEvent.
        Object endEvent = events.get(1);
        assertEquals("The second event must be an EndEvent",
                SaxEventRecorder.class.getName() + "$EndEvent",
                endEvent.getClass().getName());

        // 3. Using reflection, confirm that the EndEvent stores the correct qName.
        Field qNameField = endEvent.getClass().getDeclaredField("qName");
        qNameField.setAccessible(true);
        String recordedQName = (String) qNameField.get(endEvent);
        assertEquals("The EndEvent must retain the supplied qName", qName, recordedQName);

        // 4. After processing the end element the internal element‑path stack
        //    must be empty (the start element has been popped).
        Field stackField = SaxEventRecorder.class.getDeclaredField("elementPathStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ElementPath> elementPathStack = (Stack<ElementPath>) stackField.get(recorder);
        assertTrue("Element path stack should be empty after endElement", elementPathStack.isEmpty());
    }

    /**
     * Retrieves the internal event list from a {@link SaxEventRecorder} instance.
     * The method first tries to call a public {@code getEventList()} method; if that
     * method does not exist (as is the case in some Logback versions), it falls back
     * to direct field access via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<?> getEventListViaReflection(SaxEventRecorder recorder) throws Exception {
        try {
            // Preferred: public accessor (present in newer Logback releases)
            return (List<?>) recorder.getClass()
                    .getMethod("getEventList")
                    .invoke(recorder);
        } catch (NoSuchMethodException e) {
            // Fallback: private field named "eventList"
            Field listField = recorder.getClass().getDeclaredField("eventList");
            listField.setAccessible(true);
            return (List<?>) listField.get(recorder);
        }
    }
}
