package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startElement_8_SBTest {

    @Test
    public void testStartElement() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a recorder with a real context and a simple
        // attribute set.
        // -----------------------------------------------------------------
        SaxEventRecorder recorder = new SaxEventRecorder();
        recorder.setContext(new ContextBase());

        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "attr", "attr", "CDATA", "value");

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        recorder.startElement("", "myLocal", "myQName", atts);

        // -----------------------------------------------------------------
        // Assert – the element path must contain the pushed tag name.
        // -----------------------------------------------------------------
        // The tag name is derived from the local name (non‑empty) → "myLocal".
        // Use reflection to read the private 'elementPath' field of the recorder.
        Field recorderPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        recorderPathField.setAccessible(true);
        ElementPath recorderPath = (ElementPath) recorderPathField.get(recorder);
        assertNotNull("Recorder's elementPath should not be null", recorderPath);
        assertEquals("Recorder's elementPath should contain exactly one element", 1, recorderPath.size());
        assertEquals("myLocal", recorderPath.get(0));

        // -----------------------------------------------------------------
        // Assert – a StartEvent must have been added to the internal list.
        // -----------------------------------------------------------------
        Field listField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> eventList = (List<Object>) listField.get(recorder);
        assertEquals("Exactly one event should have been recorded", 1, eventList.size());

        Object event = eventList.get(0);
        // The concrete class is SaxEventRecorder.StartEvent (a private static inner class)
        Class<?> startEventClass = Class.forName("ch.qos.logback.core.joran.event.SaxEventRecorder$StartEvent");
        assertTrue("Recorded event must be a StartEvent", startEventClass.isInstance(event));

        // -----------------------------------------------------------------
        // Assert – the StartEvent must hold a snapshot of the element path
        // that contains the same tag name.
        // -----------------------------------------------------------------
        Field eventPathField = startEventClass.getDeclaredField("elementPath");
        eventPathField.setAccessible(true);
        ElementPath eventPath = (ElementPath) eventPathField.get(event);
        assertNotNull("StartEvent's elementPath should not be null", eventPath);
        assertEquals("StartEvent's elementPath should contain exactly one element", 1, eventPath.size());
        assertEquals("myLocal", eventPath.get(0));

        // -----------------------------------------------------------------
        // Assert – the stored attributes must be the same instance we passed.
        // -----------------------------------------------------------------
        Field attsField = startEventClass.getDeclaredField("atts");
        attsField.setAccessible(true);
        AttributesImpl storedAtts = (AttributesImpl) attsField.get(event);
        assertSame("Attributes stored in the event must be the same instance passed to startElement",
                atts, storedAtts);
    }
}
