package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link BodyEvent#getText()}.
 */
public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Arrange: create a BodyEvent with a known text payload.
        // The BodyEvent constructor requires a String and a Location.
        // We pass `null` for the Location because the location is not relevant for this test.
        String expectedText = "This is a test body text.";
        BodyEvent bodyEvent = new BodyEvent(expectedText, null);

        // Act: retrieve the text from the event.
        String actualText = bodyEvent.getText();

        // Assert: the retrieved text must match the one supplied at construction.
        assertThat(
                "BodyEvent#getText() should return the exact text provided to the constructor",
                actualText,
                Matchers.is(expectedText)
        );
    }
}
