package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import java.lang.reflect.Method;
import java.util.List;
import org.xml.sax.helpers.AttributesImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Fixed test for {@link SaxEventRecorder#getSaxEventList()}.
 *
 * <p>The original test failed because the inner event classes
 * {@code StartEvent}, {@code TextEvent} and {@code EndEvent} are package‑private
 * and therefore cannot be imported directly.  Moreover the {@code SaxEventRecorder}
 * constructor requires a {@link ch.qos.logback.core.Context} and an {@link ElementPath}.
 *
 * <p>This version creates the recorder with the required arguments, works with the
 * raw {@code List} returned by {@code getSaxEventList()}, and accesses the
 * concrete event classes via reflection.  The behaviour verified by the test
 * remains unchanged.</p>
 */
public class SaxEventRecorder_getSaxEventList_25_SBTest {

    @Test
    public void testGetSaxEventList() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a recorder (the constructor needs a Context and an ElementPath)
        // --------------------------------------------------------------------
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase(),
                                                         new ElementPath());

        // --------------------------------------------------------------------
        // 2. Verify the initial list is empty and keep a reference to it
        // --------------------------------------------------------------------
        List<?> initialList = recorder.getSaxEventList();
        assertTrue("The list should be empty initially", initialList.isEmpty());

        // --------------------------------------------------------------------
        // 3. Simulate a few SAX events
        // --------------------------------------------------------------------
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        recorder.startElement("", "test", "test", attrs);
        recorder.characters("hello".toCharArray(), 0, 5);
        recorder.endElement("", "test", "test");

        // --------------------------------------------------------------------
        // 4. Retrieve the list again and verify it is the same instance
        // --------------------------------------------------------------------
        List<?> eventList = recorder.getSaxEventList();
        assertSame("The returned list should be the same instance", initialList, eventList);
        assertEquals("Exactly three events should have been recorded", 3, eventList.size());

        // --------------------------------------------------------------------
        // 5. Load the concrete event classes via reflection
        // --------------------------------------------------------------------
        Class<?> startClass = Class.forName(
                "ch.qos.logback.core.joran.event.SaxEventRecorder$StartEvent");
        Class<?> textClass = Class.forName(
                "ch.qos.logback.core.joran.event.SaxEventRecorder$TextEvent");
        Class<?> endClass = Class.forName(
                "ch.qos.logback.core.joran.event.SaxEventRecorder$EndEvent");

        // --------------------------------------------------------------------
        // 6. Verify the types of the recorded events
        // --------------------------------------------------------------------
        assertThat(eventList.get(0), instanceOf(startClass));
        assertThat(eventList.get(1), instanceOf(textClass));
        assertThat(eventList.get(2), instanceOf(endClass));

        // --------------------------------------------------------------------
        // 7. Verify the content of each event using reflection
        // --------------------------------------------------------------------
        // Start event – check element name
        Object startEvent = eventList.get(0);
        Method getName = startClass.getMethod("getName");
        assertEquals("Element name of start event should be 'test'",
                     "test", getName.invoke(startEvent));

        // Text event – check text content
        Object textEvent = eventList.get(1);
        Method getText = textClass.getMethod("getText");
        assertEquals("Text content should match",
                     "hello", getText.invoke(textEvent));

        // End event – check element name
        Object endEvent = eventList.get(2);
        Method getNameEnd = endClass.getMethod("getName");
        assertEquals("Element name of end event should be 'test'",
                     "test", getNameEnd.invoke(endEvent));
    }
}
