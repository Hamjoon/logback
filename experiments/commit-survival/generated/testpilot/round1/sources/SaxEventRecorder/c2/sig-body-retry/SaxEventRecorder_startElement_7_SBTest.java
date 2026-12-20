package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startElement_7_SBTest {

    @Test
    public void testStartElement() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a recorder and a mock Attributes instance
        // -----------------------------------------------------------------
        // SaxEventRecorder does not have a no‑arg constructor; we need a Context.
        Context context = Mockito.mock(Context.class);
        // The recorder also expects an ElementPath; we can start with an empty one.
        ElementPath initialPath = new ElementPath();
        SaxEventRecorder recorder = new SaxEventRecorder(context, initialPath);

        // mock Attributes with no attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        String namespaceURI = "";
        String localName = "myLocal";
        String qName = "myQname";
        recorder.startElement(namespaceURI, localName, qName, attrs);

        // -----------------------------------------------------------------
        // Assert – verify that a StartEvent was recorded with the correct
        //          element path and that the recorder's internal elementPath
        //          was updated (i.e. the tag was not ignored)
        // -----------------------------------------------------------------
        // 1. The internal list must contain exactly one event
        Field saxEventListField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        saxEventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> saxEventList = (List<Object>) saxEventListField.get(recorder);
        assertEquals("Exactly one event should have been recorded", 1, saxEventList.size());

        // 2. The recorded event must be an instance of the inner class StartEvent
        Object startEvent = saxEventList.get(0);
        // StartEvent is a private inner class – obtain it via its binary name.
        Class<?> startEventClass = Class.forName(
                "ch.qos.logback.core.joran.event.SaxEventRecorder$StartEvent");
        assertEquals("Recorded event must be a StartEvent",
                startEventClass, startEvent.getClass());

        // 3. The StartEvent must contain a duplicate of the recorder's elementPath
        //    after the push operation.  We obtain both paths via reflection.
        //    The expected tag name is derived from getTagName(localName, qName),
        //    which for non‑empty localName returns the localName.
        String expectedTag = localName; // "myLocal"

        // Recorder's elementPath after the call
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        ElementPath recorderPath = (ElementPath) elementPathField.get(recorder);
        assertNotNull("Recorder's elementPath must not be null", recorderPath);
        assertEquals("Recorder's elementPath should contain exactly one element",
                1, recorderPath.size());
        assertEquals("Recorder's elementPath should contain the expected tag",
                expectedTag, recorderPath.get(0));

        // Event's elementPath (a duplicate captured at the moment of the call)
        Field eventPathField = startEventClass.getDeclaredField("elementPath");
        eventPathField.setAccessible(true);
        ElementPath eventPath = (ElementPath) eventPathField.get(startEvent);
        assertNotNull("Event's elementPath must not be null", eventPath);
        assertEquals("Event's elementPath should be a duplicate of the recorder's path",
                recorderPath, eventPath);

        // 4. Verify that the other parameters were stored correctly in the event
        //    (namespaceURI, localName, qName, attributes)
        Field nsField = startEventClass.getDeclaredField("namespaceURI");
        nsField.setAccessible(true);
        assertEquals(namespaceURI, nsField.get(startEvent));

        Field localNameField = startEventClass.getDeclaredField("localName");
        localNameField.setAccessible(true);
        assertEquals(localName, localNameField.get(startEvent));

        Field qNameField = startEventClass.getDeclaredField("qName");
        qNameField.setAccessible(true);
        assertEquals(qName, qNameField.get(startEvent));

        Field attsField = startEventClass.getDeclaredField("atts");
        attsField.setAccessible(true);
        assertSame("Attributes instance must be the same as supplied", attrs, attsField.get(startEvent));
    }
}
