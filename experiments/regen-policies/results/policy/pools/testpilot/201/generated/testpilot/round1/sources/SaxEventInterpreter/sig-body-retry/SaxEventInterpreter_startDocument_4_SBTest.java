package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_startDocument_4_SBTest {

    @Test
    public void testStartDocument() throws Exception {
        // --------------------------------------------------------------------
        // 1) Build the interpreter with the required constructor arguments.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                eventList
        );

        // --------------------------------------------------------------------
        // 2) Obtain the private startElement method via reflection.
        // --------------------------------------------------------------------
        Method startElementMethod = SaxEventInterpreter.class
                .getDeclaredMethod("startElement", String.class, String.class, String.class, Attributes.class);
        startElementMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 3) Populate the interpreter with a dummy event by invoking startElement.
        // --------------------------------------------------------------------
        Attributes dummyAttrs = Mockito.mock(Attributes.class);
        startElementMethod.invoke(interpreter, "", "dummy", "dummy", dummyAttrs);

        // Verify that the list now contains exactly one event (the StartEvent we added).
        assertEquals("Pre‑condition: event list should contain one event after startElement",
                1, eventList.size());

        // --------------------------------------------------------------------
        // 4) Call startDocument – the contract of startDocument() is to reset the
        //    interpreter so that any previously collected events are discarded.
        // --------------------------------------------------------------------
        interpreter.startDocument();

        // After startDocument the internal list must be cleared.
        assertTrue("Event list must be empty after startDocument()", eventList.isEmpty());

        // --------------------------------------------------------------------
        // 5) Ensure that a subsequent startElement again adds a new event,
        //    proving that the interpreter is still functional after the reset.
        // --------------------------------------------------------------------
        startElementMethod.invoke(interpreter, "", "another", "another", dummyAttrs);
        assertEquals("A new event should be recorded after startDocument()", 1, eventList.size());
    }
}
