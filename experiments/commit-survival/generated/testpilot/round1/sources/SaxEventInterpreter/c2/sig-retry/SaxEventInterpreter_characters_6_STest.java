package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() throws Exception {
        // Arrange: create a minimal Context and the interpreter under test
        Context context = new ContextBase();

        // SaxEventInterpreter needs a RuleStore, an ElementPath and a mutable event list.
        RuleStore ruleStore = new DefaultRuleStore();
        ElementPath elementPath = new ElementPath();
        List<SaxEvent> eventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, eventList);

        // Act: feed a BodyEvent with known content (Locator can be null for the test)
        String expectedBody = "sample text";
        BodyEvent bodyEvent = new BodyEvent(expectedBody, (Locator) null);
        interpreter.characters(bodyEvent);

        // Assert: the interpreter should have recorded exactly one event,
        // and that event must be a BodyEvent with the same body.
        assertNotNull("Event list must not be null", eventList);
        assertEquals("Exactly one event should have been recorded", 1, eventList.size());

        SaxEvent recorded = eventList.get(0);
        assertTrue("Recorded event should be a BodyEvent", recorded instanceof BodyEvent);
        BodyEvent recordedBody = (BodyEvent) recorded;

        // BodyEvent#getBody() is not public in the version used, so we obtain it via reflection.
        Field bodyField = BodyEvent.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        String actualBody = (String) bodyField.get(recordedBody);

        assertEquals("The body content should be preserved", expectedBody, actualBody);
    }
}
