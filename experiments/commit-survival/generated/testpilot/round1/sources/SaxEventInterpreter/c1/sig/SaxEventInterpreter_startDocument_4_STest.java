package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_STest {

    @Test
    public void testStartDocument() throws Exception {
        // Create a fresh interpreter and give it a dummy context (required by the constructor)
        Context dummyContext = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(dummyContext);

        // --------------------------------------------------------------------
        // 1. Populate the internal event list with a dummy event using reflection.
        // --------------------------------------------------------------------
        Field eventListField = SaxEventInterpreter.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> eventList = (List<SaxEvent>) eventListField.get(interpreter);
        // sanity check – the list should be empty initially
        assertTrue("pre‑condition: event list must be empty", eventList.isEmpty());

        // add a dummy StartEvent
        eventList.add(new StartEvent("dummy"));
        assertEquals("pre‑condition: one event must have been added", 1, eventList.size());

        // --------------------------------------------------------------------
        // 2. Invoke the method under test.
        // --------------------------------------------------------------------
        interpreter.startDocument();

        // --------------------------------------------------------------------
        // 3. Verify that startDocument cleared the event list.
        // --------------------------------------------------------------------
        assertTrue("event list must be cleared after startDocument()", eventList.isEmpty());

        // --------------------------------------------------------------------
        // 4. Verify that a subsequent call to startDocument on a fresh interpreter
        //    also leaves the list empty (i.e. the method is idempotent).
        // --------------------------------------------------------------------
        interpreter.startDocument(); // second call – should not throw or add anything
        assertTrue("event list must remain empty after a second startDocument()", eventList.isEmpty());
    }

    // Minimal Context implementation required for the test – we do not need any
    // real logging behaviour.
    private static class ContextBase extends ch.qos.logback.core.spi.ContextAwareImpl implements Context {
        @Override public String getName() { return "test-context"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
    }
}
