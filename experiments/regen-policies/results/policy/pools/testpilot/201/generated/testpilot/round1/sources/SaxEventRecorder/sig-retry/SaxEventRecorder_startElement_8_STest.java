package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventRecorder#startElement(String, String, String, Attributes)}.
 * <p>
 * This version uses reflection to access the internal state of {@link SaxEventRecorder}
 * because the relevant accessor methods are not public in the version of Logback
 * used for the kata.
 * </p>
 */
public class SaxEventRecorder_startElement_8_STest {

    @Test
    public void testStartElement() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a recorder and a mock Attributes instance
        // -----------------------------------------------------------------
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        Attributes atts = Mockito.mock(Attributes.class);
        Mockito.when(atts.getLength()).thenReturn(1);
        Mockito.when(atts.getLocalName(0)).thenReturn("attr");
        Mockito.when(atts.getQName(0)).thenReturn("attr");
        Mockito.when(atts.getValue(0)).thenReturn("value");
        Mockito.when(atts.getURI(0)).thenReturn("");

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        recorder.startElement("", "test", "test", atts);

        // -----------------------------------------------------------------
        // Assert – verify that a StartEvent was recorded correctly
        // -----------------------------------------------------------------
        // The event list is a private field; obtain it via reflection.
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> events = (List<SaxEvent>) eventListField.get(recorder);
        assertThat("Exactly one event should be recorded", events, hasSize(1));

        SaxEvent recorded = events.get(0);
        assertTrue("Recorded event must be a StartEvent", recorded instanceof StartEvent);
        StartEvent startEvent = (StartEvent) recorded;

        // ---- element name -------------------------------------------------
        String elementName = invokeIfExists(startEvent, "getName", "name");
        assertEquals("Element name must match the supplied local name", "test", elementName);

        // ---- attributes ----------------------------------------------------
        Attributes recordedAttrs = (Attributes) invokeIfExists(startEvent, "getAttributes", "attributes");
        assertSame("Attributes instance must be the one supplied to startElement", atts, recordedAttrs);

        // -----------------------------------------------------------------
        // Assert – verify that the internal element path was updated
        // -----------------------------------------------------------------
        // The element path is also a private field.
        Field elementPathField = SaxEventRecorder.class.getDeclaredField("elementPath");
        elementPathField.setAccessible(true);
        Object elementPath = elementPathField.get(recorder);

        // depth
        int depth = (int) invokeIfExists(elementPath, "getDepth", null);
        assertEquals("Element path depth must be 1 after a single startElement", 1, depth);

        // top element on the path
        Object topElement = invokeIfExists(elementPath, "peek", null);
        String topName = invokeIfExists(topElement, "getName", "name");
        assertEquals("Top element on the path must be the started element", "test", topName);
    }

    /**
     * Helper that tries to invoke a no‑arg method with the given name; if the method
     * does not exist it falls back to reading a field with the same name.
     *
     * @param target       the object on which to invoke the method / read the field
     * @param methodName   the name of the method to try first (may be {@code null})
     * @param fieldName    the name of the field to read if the method is not present
     * @return the value obtained from the method or field
     * @throws Exception if reflection fails
     */
    private static Object invokeIfExists(Object target, String methodName, String fieldName) throws Exception {
        if (methodName != null) {
            try {
                Method m = target.getClass().getMethod(methodName);
                m.setAccessible(true);
                return m.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // fall back to field access
            }
        }
        if (fieldName != null) {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        }
        throw new IllegalStateException("Neither method nor field could be accessed on " + target);
    }
}
