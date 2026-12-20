package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() {
        // Arrange: create a minimal Context and the interpreter under test
        Context context = new ContextBase();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // Act: feed a BodyEvent with known content
        String expectedBody = "sample text";
        BodyEvent bodyEvent = new BodyEvent(expectedBody);
        interpreter.characters(bodyEvent);

        // Assert: the interpreter should have recorded exactly one event,
        // and that event must be the same BodyEvent (or an equal one) with the same body.
        List<SaxEvent> events = interpreter.getEventList();
        assertNotNull("Event list must not be null", events);
        assertEquals("Exactly one event should have been recorded", 1, events.size());

        SaxEvent recorded = events.get(0);
        assertTrue("Recorded event should be a BodyEvent", recorded instanceof BodyEvent);
        BodyEvent recordedBody = (BodyEvent) recorded;
        assertEquals("The body content should be preserved", expectedBody, recordedBody.getBody());
    }
}
