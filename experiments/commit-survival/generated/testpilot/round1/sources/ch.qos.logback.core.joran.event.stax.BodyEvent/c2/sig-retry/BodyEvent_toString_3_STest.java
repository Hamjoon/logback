package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.Location;
import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BodyEvent#toString()}.
 */
public class BodyEvent_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a BodyEvent with a known body string and a dummy location.
        String bodyContent = "sample body text";
        Location dummyLocation = new Location("testFile.xml", 1, 1);
        BodyEvent event = new BodyEvent(bodyContent, dummyLocation);

        // Act: obtain the string representation.
        String result = event.toString();

        // Assert: the result should not be null and must contain the body content.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the body text", result,
                Matchers.containsString(bodyContent));
    }
}
