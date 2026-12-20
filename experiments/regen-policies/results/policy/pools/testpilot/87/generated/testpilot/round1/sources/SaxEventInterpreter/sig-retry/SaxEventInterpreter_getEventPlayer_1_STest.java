package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getEventPlayer_1_STest {

    @Test
    public void testGetEventPlayer() throws Exception {
        /* -------------------------------------------------------------
         *  1. Build the minimal objects required by SaxEventInterpreter
         * ------------------------------------------------------------- */
        // a) a dummy Context (use the concrete implementation provided by Logback)
        ContextBase context = new ContextBase();

        // b) a RuleStore – SimpleRuleStore is the default implementation
        RuleStore ruleStore = new SimpleRuleStore();

        // c) an ElementPath – the interpreter only needs a non‑null instance
        ElementPath elementPath = new ElementPath();

        // d) create the SAX events that we will later verify
        //    The constructors of StartEvent / EndEvent are fairly verbose;
        //    we only need to supply non‑null values for the parameters that
        //    are required – the rest can be null or empty strings.
        Attributes dummyAttributes = null;
        Locator dummyLocator = null;

        StartEvent start = new StartEvent(
                elementPath,          // ElementPath
                "",                   // namespaceURI
                "testElement",        // localName
                "testElement",        // qName
                dummyAttributes,      // Attributes
                dummyLocator);       // Locator

        EndEvent end = new EndEvent(
                "",                   // namespaceURI
                "testElement",        // localName
                "testElement",        // qName
                dummyLocator);       // Locator

        // e) put the events into a list that will be handed to the interpreter
        List<SaxEvent> eventList = new ArrayList<>();
        eventList.add(start);
        eventList.add(end);

        /* -------------------------------------------------------------
         *  2. Instantiate the interpreter with the objects prepared above
         * ------------------------------------------------------------- */
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                elementPath,
                eventList);

        /* -------------------------------------------------------------
         *  3. Obtain the EventPlayer.
         *
         *  The method getEventPlayer() is package‑private in the original
         *  source, therefore we access it via reflection.
         * ------------------------------------------------------------- */
        Method getEventPlayerMethod = SaxEventInterpreter.class
                .getDeclaredMethod("getEventPlayer");
        getEventPlayerMethod.setAccessible(true);
        Object player = getEventPlayerMethod.invoke(interpreter);

        // sanity checks
        assertNotNull("EventPlayer should not be null", player);

        // The concrete type of the player is an inner class; we only need
        // to verify that it contains the expected list of events.
        Field eventListField = player.getClass()
                .getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> capturedEvents = (List<SaxEvent>) eventListField.get(player);

        // -------------------------------------------------------------
        // 4. Verify that the captured events match the ones we supplied.
        // -------------------------------------------------------------
        assertEquals("EventPlayer should contain the same number of events as added to the interpreter",
                2, capturedEvents.size());
        assertSame("First event should be the StartEvent added earlier",
                start, capturedEvents.get(0));
        assertSame("Second event should be the EndEvent added earlier",
                end, capturedEvents.get(1));
    }
}
