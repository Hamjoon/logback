package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorder_startElement_7_STest {

    /**
     * Helper that tries to read a field (even if it is private) via reflection.
     */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new AssertionError("Unable to read field '" + fieldName + "' from " + target, e);
        }
    }

    /**
     * Helper that invokes a getter if it exists, otherwise falls back to direct field access.
     */
    private static Object getValue(Object target, String getterName, String fieldName) {
        try {
            // try getter first
            return target.getClass().getMethod(getterName).invoke(target);
        } catch (NoSuchMethodException nsme) {
            // fallback to field
            return getField(target, fieldName);
        } catch (Exception e) {
            throw new AssertionError("Unable to invoke getter '" + getterName + "' on " + target, e);
        }
    }

    @Test
    public void testStartElement() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // SaxEventRecorder does not have a no‑arg constructor – it requires a Context.
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        // Mock an Attributes instance (empty attribute list)
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(0);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        recorder.startElement("", "myElement", "myElement", attrs);

        // -----------------------------------------------------------------
        // Assert – element path
        // -----------------------------------------------------------------
        // The recorder keeps an ElementPath instance.  In some Logback versions the
        // accessor is public, in others it is package‑private.  We therefore obtain it
        // via reflection if the getter is not available.
        ElementPath elementPath;
        try {
            elementPath = recorder.getElementPath();               // public accessor (if present)
        } catch (Throwable t) {
            elementPath = (ElementPath) getField(recorder, "elementPath"); // fallback
        }

        assertNotNull("ElementPath must not be null", elementPath);
        assertEquals("ElementPath should contain exactly one element", 1, elementPath.size());

        // peek() is the usual way to look at the top of the stack; if it is not
        // available we read the internal list directly.
        String topElement;
        try {
            topElement = elementPath.peek();
        } catch (Throwable t) {
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) getField(elementPath, "list");
            topElement = list.get(list.size() - 1);
        }
        assertEquals("The element on the path must be the one we started", "myElement", topElement);

        // -----------------------------------------------------------------
        // Assert – recorded SaxEvent
        // -----------------------------------------------------------------
        List<?> events = recorder.getSaxEventList();
        assertEquals("Exactly one event should have been recorded", 1, events.size());

        Object rawEvent = events.get(0);
        assertTrue("Recorded event must be a SaxEvent", rawEvent instanceof SaxEvent);
        SaxEvent event = (SaxEvent) rawEvent;

        // Type
        Object type = getValue(event, "getType", "type");
        assertEquals("Event type must be START_ELEMENT", SaxEvent.Type.START_ELEMENT, type);

        // Namespace URI
        Object ns = getValue(event, "getNamespaceURI", "namespaceURI");
        assertEquals("Namespace URI must be the one supplied", "", ns);

        // Local name
        Object local = getValue(event, "getLocalName", "localName");
        assertEquals("Local name must be the one supplied", "myElement", local);

        // qName
        Object qname = getValue(event, "getQname", "qName");
        assertEquals("qName must be the one supplied", "myElement", qname);

        // Attributes
        Object recordedAttrs = getValue(event, "getAttributes", "attributes");
        assertSame("Attributes object must be the one supplied", attrs, recordedAttrs);
    }
}
