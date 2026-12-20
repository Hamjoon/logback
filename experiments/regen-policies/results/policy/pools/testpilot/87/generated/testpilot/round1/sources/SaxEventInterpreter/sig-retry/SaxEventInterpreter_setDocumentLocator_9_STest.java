package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_setDocumentLocator_9_STest {

    @Test
    public void testSetDocumentLocator() throws Exception {
        /* -------------------------------------------------------------
         *  1. Build the objects required by the (non‑public) constructor of
         *     SaxEventInterpreter.
         * ------------------------------------------------------------- */
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore();          // default rule store
        ElementPath elementPath = new ElementPath();          // empty path
        List<SaxEvent> eventList = new ArrayList<>();        // the list that will be filled

        // The constructor that is available in this version of Logback expects
        // (Context, RuleStore, ElementPath, List<SaxEvent>)
        SaxEventInterpreter interpreter =
                new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        /* -------------------------------------------------------------
         *  2. Set a mock Locator – this is the behaviour we want to verify.
         * ------------------------------------------------------------- */
        Locator mockLocator = Mockito.mock(Locator.class);
        interpreter.setDocumentLocator(mockLocator);

        /* -------------------------------------------------------------
         *  3. Invoke the private SAX callback methods via reflection.
         * ------------------------------------------------------------- */
        // startElement
        Method startElement = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startElement.setAccessible(true);
        Attributes attrs = new AttributesImpl(); // empty attributes
        startElement.invoke(interpreter, "", "testElement", "testElement", attrs);

        // characters – the private method expects a BodyEvent instance
        char[] chars = "abc".toCharArray();
        BodyEvent bodyEvent = new BodyEvent(mockLocator, chars, 0, chars.length);
        Method characters = SaxEventInterpreter.class
                .getDeclaredMethod("characters", BodyEvent.class);
        characters.setAccessible(true);
        characters.invoke(interpreter, bodyEvent);

        // endElement
        Method endElement = SaxEventInterpreter.class
                .getDeclaredMethod("endElement", String.class, String.class, String.class);
        endElement.setAccessible(true);
        endElement.invoke(interpreter, "", "testElement", "testElement");

        /* -------------------------------------------------------------
         *  4. Retrieve the list of events that the interpreter collected.
         * ------------------------------------------------------------- */
        // The list is stored in a private field called "eventList".
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> events = (List<SaxEvent>) eventListField.get(interpreter);

        // -------------------------------------------------------------
        // 5. Assertions
        // -------------------------------------------------------------
        assertEquals("Expected three events (Start, Body, End)", 3, events.size());

        // Every event should retain the Locator we set earlier.
        for (SaxEvent event : events) {
            assertSame("Event should retain the Locator set via setDocumentLocator",
                    mockLocator, event.getLocator());
        }

        // Verify concrete types for sanity.
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof BodyEvent);
        assertTrue(events.get(2) instanceof EndEvent);
    }
}
