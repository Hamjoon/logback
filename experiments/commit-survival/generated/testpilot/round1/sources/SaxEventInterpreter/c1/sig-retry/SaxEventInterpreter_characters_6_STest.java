package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_characters_6_STest {

    @Test
    public void testCharacters() {
        // Arrange: create the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> eventList = new ArrayList<>();

        // SaxEventInterpreter needs the full constructor signature
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, eventList);

        // First characters call with the text "hello"
        char[] helloChars = "hello".toCharArray();
        interpreter.characters(helloChars, 0, helloChars.length);

        // Second characters call with the text "world"
        char[] worldChars = "world".toCharArray();
        interpreter.characters(worldChars, 0, worldChars.length);

        // Act: retrieve the internal event list (we passed it in, so we can use it directly)
        List<SaxEvent> events = eventList;

        // Assert: the two consecutive BodyEvents must have been merged into a single one
        assertEquals("There should be exactly one event after merging", 1, events.size());
        assertTrue("The merged event must be a BodyEvent", events.get(0) instanceof BodyEvent);

        BodyEvent merged = (BodyEvent) events.get(0);
        // The merged BodyEvent stores the concatenated text in its body string
        String mergedText = merged.getBody();

        assertEquals("The merged text should be the concatenation of both inputs",
                "helloworld", mergedText);
    }
}
