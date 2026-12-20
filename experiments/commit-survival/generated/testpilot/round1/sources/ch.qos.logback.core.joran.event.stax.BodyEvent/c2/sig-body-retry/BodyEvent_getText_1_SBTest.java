package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.spi.Location;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link BodyEvent#getText()}.
 */
public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() {
        // Arrange: create a BodyEvent with a known text value and a dummy location.
        String expectedText = "Sample body text for testing";
        Location dummyLocation = new Location("testFile.xml", 1, 1);
        BodyEvent event = new BodyEvent(expectedText, dummyLocation);

        // Act: retrieve the text via the getter.
        String actualText = event.getText();

        // Assert: the returned text must be exactly the one supplied to the constructor.
        assertThat(actualText, is(expectedText));
    }
}
