package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_endElement_11_SBTest {

    @Test
    public void testEndElement() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a recorder and initialise its internal state
        // --------------------------------------------------------------------
        // mock Context required by SaxEventRecorder
        Context mockContext = Mockito.mock(Context.class);

        // ElementPath is a package‑private class used by SaxEventRecorder
        // we can instantiate it directly because it has a public no‑arg constructor
        ElementPath elementPath = new ElementPath();

        // use the constructor that accepts both Context and ElementPath
        SaxEventRecorder recorder = new SaxEventRecorder(mockContext, elementPath);

        // push a dummy element so that we can verify that a pop occurs after endElement()
        elementPath.push("dummy-element"); // size should become 1

        // obtain the private saxEventList field to inspect the recorded events
        Field saxEventListField = SaxEventRecorder.class.getDeclaredField("saxEventList");
        saxEventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> saxEventList = (List<Object>) saxEventListField.get(recorder);
        int initialEventCount = saxEventList.size();

        // --------------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------------
        String namespaceURI = "http://example.com/ns";
        String localName = "testTag";
        String qName = "testTag";

        recorder.endElement(namespaceURI, localName, qName);

        // --------------------------------------------------------------------
        // Assert – verify that an EndEvent was added and the element path popped
        // --------------------------------------------------------------------
        // 1. An event has been added
        assertEquals("saxEventList size should increase by one",
                initialEventCount + 1, saxEventList.size());

        // 2. The added event is an instance of the private EndEvent class
        Object addedEvent = saxEventList.get(saxEventList.size() - 1);
        Class<?> endEventClass = addedEvent.getClass();
        assertTrue("Added event should be an EndEvent",
                endEventClass.getSimpleName().endsWith("EndEvent"));

        // 3. The EndEvent stores the correct values (use reflection on its fields)
        Field nsField = endEventClass.getDeclaredField("namespaceURI");
        nsField.setAccessible(true);
        assertEquals(namespaceURI, nsField.get(addedEvent));

        Field localNameField = endEventClass.getDeclaredField("localName");
        localNameField.setAccessible(true);
        assertEquals(localName, localNameField.get(addedEvent));

        Field qNameField = endEventClass.getDeclaredField("qName");
        qNameField.setAccessible(true);
        assertEquals(qName, qNameField.get(addedEvent));

        // 4. The elementPath has been popped (size back to 0)
        assertEquals("elementPath should be popped after endElement", 0, elementPath.size());
    }
}
