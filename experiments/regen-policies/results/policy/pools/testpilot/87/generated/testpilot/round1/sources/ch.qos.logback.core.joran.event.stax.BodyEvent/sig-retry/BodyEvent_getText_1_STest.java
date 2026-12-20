package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;

public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Arrange: create a BodyEvent with a known text payload.
        // The constructor requires a String and a Location; we can safely pass null for the
        // Location because the getText() method does not depend on it.
        String expectedText = "Hello, Logback!";
        BodyEvent bodyEvent = new BodyEvent(expectedText, null);

        // Act: retrieve the text via the getter.
        String actualText = bodyEvent.getText();

        // Assert: the returned text must match the one supplied at construction.
        assertEquals(
                "BodyEvent#getText() should return the text supplied to the constructor",
                expectedText,
                actualText
        );
    }
}
