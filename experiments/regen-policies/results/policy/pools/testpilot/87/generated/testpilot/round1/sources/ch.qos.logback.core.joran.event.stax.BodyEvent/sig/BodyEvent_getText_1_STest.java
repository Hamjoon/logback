package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Arrange: create a BodyEvent with a known text payload
        String expectedText = "Hello, Logback!";
        BodyEvent bodyEvent = new BodyEvent(expectedText);

        // Act: retrieve the text via the getter
        String actualText = bodyEvent.getText();

        // Assert: the returned text must match the one supplied at construction
        assertEquals("BodyEvent#getText() should return the text supplied to the constructor",
                     expectedText, actualText);
    }
}
