package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() {
        // Arrange: create a mock Context and the interpreter under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // First body event with the text "hello"
        char[] helloChars = "hello".toCharArray();
        BodyEvent be1 = new BodyEvent(helloChars, 0, helloChars.length, null);
        interpreter.characters(be1);

        // Second body event with the text "world"
        char[] worldChars = "world".toCharArray();
        BodyEvent be2 = new BodyEvent(worldChars, 0, worldChars.length, null);
        interpreter.characters(be2);

        // Act: retrieve the internal event list
        List<SaxEvent> events = interpreter.getEventList();

        // Assert: the two consecutive BodyEvents must have been merged into a single one
        assertEquals("There should be exactly one event after merging", 1, events.size());
        assertTrue("The merged event must be a BodyEvent", events.get(0) instanceof BodyEvent);

        BodyEvent merged = (BodyEvent) events.get(0);
        // Reconstruct the text stored in the merged BodyEvent
        String mergedText = new String(merged.getBody(), merged.getStart(), merged.getLength());

        assertEquals("The merged text should be the concatenation of both inputs", "helloworld", mergedText);
    }
}
