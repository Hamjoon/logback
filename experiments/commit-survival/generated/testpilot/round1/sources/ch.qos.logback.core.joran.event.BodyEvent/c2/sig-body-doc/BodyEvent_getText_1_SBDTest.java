package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BodyEvent#getText()}.
 */
public class BodyEvent_getText_1_SBDTest {

    @Test
    public void testGetText() {
        // Case 1: text with leading/trailing whitespace should be trimmed
        BodyEvent eventWithSpaces = new BodyEvent();
        eventWithSpaces.setText("  hello world  ");
        assertEquals("hello world", eventWithSpaces.getText());

        // Case 2: text without surrounding whitespace should be returned unchanged
        BodyEvent eventExact = new BodyEvent();
        eventExact.setText("exact");
        assertEquals("exact", eventExact.getText());

        // Case 3: null text should be returned as null (no NPE)
        BodyEvent eventNull = new BodyEvent();
        eventNull.setText(null);
        assertNull(eventNull.getText());
    }
}
