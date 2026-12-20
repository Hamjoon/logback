package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link BodyEvent#getText()}.
 */
public class BodyEvent_getText_1_STest {

    @Test
    public void testGetText() {
        // Arrange: create a BodyEvent with a known text value.
        // The BodyEvent constructor requires a Locator; we can safely pass null for this test.
        String expected = "This is a test body text.";
        BodyEvent event = new BodyEvent(expected, null);

        // Act: retrieve the text from the event.
        String actual = event.getText();

        // Assert: the retrieved text must be exactly the one supplied at construction.
        assertThat("BodyEvent#getText() should return the text supplied to the constructor",
                actual, Matchers.equalTo(expected));

        // Additionally, verify that the method never returns null for a non‑null input.
        assertNotNull("Returned text should not be null", actual);
    }
}
