package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Normal non‑null text
        String expected = "sample text";
        BodyEvent event = new BodyEvent(expected);
        assertEquals("The text returned should match the one supplied to the constructor", expected, event.getText());

        // Null text handling
        BodyEvent nullEvent = new BodyEvent(null);
        assertNull("getText() should return null when the BodyEvent was constructed with null", nullEvent.getText());
    }
}
