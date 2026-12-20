package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BodyEvent#getText()}.
 */
public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // Arrange: create a BodyEvent with a known text value.
        String expectedText = "Sample body text for testing";
        BodyEvent event = new BodyEvent(expectedText);

        // Act: retrieve the text via the getter.
        String actualText = event.getText();

        // Assert: the returned text must be exactly the one supplied to the constructor.
        assertThat(actualText, Matchers.is(expectedText));
    }
}
