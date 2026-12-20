package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;

public class SaxEventRecorder_startElement_7_SBTest {

    @Test
    public void testStartElement() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a recorder with a dummy context and a mock attribute
        // -----------------------------------------------------------------
        // SaxEventRecorder does not have a no‑arg constructor; use the constructor
        // that accepts a Context (ContextBase is a concrete implementation).
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // No need to call setContext() because the constructor already injected it.

        Attributes mockAttrs = org.mockito.Mockito.mock(Attributes.class);
        // we do not need any specific behaviour from the mock for this test

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        String namespaceURI = "";
        String localName = "myLocal";
        String qName = "myQ";
        recorder.startElement(namespaceURI, localName, qName, mockAttrs);

        // -----------------------------------------------------------------
        // Assert – verify that a StartEvent was recorded with the correct
        //          element path and that the recorder's internal elementPath
        //          was updated accordingly.
        // -----------------------------------------------------------------
        // 1. Access the private saxEventList field
        Field listField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> saxEventList = (List<Object>) listField.get(recorder);
        assertEquals("Exactly one event must have been recorded", 1, saxEventList.size());

        // 2. The recorded event must be an instance of the inner class StartEvent
        Object startEvent = saxEventList.get(0);
        Class<?> startEventClass = Class.forName("ch.qos.logback.core.joran.event.SaxEventRecorder$StartEvent");
        assertTrue("Recorded event should be a StartEvent", startEventClass.isInstance(startEvent));

        // 3. The StartEvent stores a duplicate of the element path at the moment
        //    the event was created. Retrieve that path via reflection.
        Field epField = startEventClass.getDeclaredField("elementPath");
        epField.setAccessible(true);
        ElementPath eventPath = (ElementPath) epField.get(startEvent);
        // The tag name used by SaxEventRecorder is derived from localName/qName:
        // getTagName(localName, qName) -> localName when non‑empty.
        String expectedTag = "myLocal";
        assertTrue("Event's element path must contain the tag name",
                eventPath.toString().contains(expectedTag));

        // 4. Verify that the recorder's own elementPath has been pushed with the tag.
        Field recorderPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        recorderPathField.setAccessible(true);
        ElementPath recorderPath = (ElementPath) recorderPathField.get(recorder);
        assertTrue("Recorder's element path must contain the tag name after startElement",
                recorderPath.toString().contains(expectedTag));

        // 5. Verify that the locator stored in the event is the same as the recorder's
        //    (by default it is null because we never set one). This also proves that
        //    the constructor arguments were passed correctly.
        Field locatorField = startEventClass.getDeclaredField("locator");
        locatorField.setAccessible(true);
        Locator eventLocator = (Locator) locatorField.get(startEvent);
        Field recorderLocatorField = SaxEventRecorder.class.getDeclaredField("locator");
        recorderLocatorField.setAccessible(true);
        Locator recorderLocator = (Locator) recorderLocatorField.get(recorder);
        assertSame("Locator in the event must be the recorder's current locator", recorderLocator, eventLocator);
    }
}
