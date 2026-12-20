package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Arrange: create a source object (can be any object) and sample texts
        Object source = new Object();
        String nonNullText = "Sample body text";

        // Act: create BodyEvent instances
        BodyEvent eventWithText = new BodyEvent(source, nonNullText);
        BodyEvent eventWithNull = new BodyEvent(source, null);

        // Assert: getText() returns the text supplied at construction
        assertEquals("The text should be returned unchanged", nonNullText, eventWithText.getText());
        assertNull("When constructed with null, getText() should return null", eventWithNull.getText());
    }
}
