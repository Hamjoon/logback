package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_STest {

    @Test
    public void testStartDocument() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a fresh interpreter with all required constructor arguments.
        // --------------------------------------------------------------------
        Context dummyContext = new ContextBase();                     // a ready‑made Context implementation
        RuleStore ruleStore = new RuleStore();                        // default RuleStore
        ElementPath elementPath = new ElementPath();                  // empty element path
        List<SaxEvent> initialEventList = new ArrayList<>();          // start with an empty list

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                dummyContext,
                ruleStore,
                elementPath,
                initialEventList
        );

        // --------------------------------------------------------------------
        // 2. Populate the internal event list with a dummy event using reflection.
        // --------------------------------------------------------------------
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(interpreter);

        // sanity check – the list should be empty initially
        assertTrue("pre‑condition: event list must be empty", eventList.isEmpty());

        // add a dummy StartEvent (all optional parameters are set to null)
        Attributes dummyAttributes = null;
        Locator dummyLocator = null;
        eventList.add(new StartEvent(new ElementPath(), "dummy", null, null, dummyAttributes, dummyLocator));
        assertEquals("pre‑condition: one event must have been added", 1, eventList.size());

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        interpreter.startDocument();

        // --------------------------------------------------------------------
        // 4. Verify that startDocument cleared the event list.
        // --------------------------------------------------------------------
        assertTrue("event list must be cleared after startDocument()", eventList.isEmpty());

        // --------------------------------------------------------------------
        // 5. Verify that a subsequent call to startDocument on the same interpreter
        //    also leaves the list empty (i.e. the method is idempotent).
        // --------------------------------------------------------------------
        interpreter.startDocument(); // second call – should not throw or add anything
        assertTrue("event list must remain empty after a second startDocument()", eventList.isEmpty());
    }
}
