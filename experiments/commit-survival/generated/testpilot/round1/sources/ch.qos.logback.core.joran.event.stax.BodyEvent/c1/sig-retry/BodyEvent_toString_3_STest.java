package ch.qos.logback.core.joran.event.stax;

import ch.qos.logback.core.joran.event.Location;
import ch.qos.logback.core.joran.event.stax.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link BodyEvent#toString()}.
 */
public class BodyEvent_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a BodyEvent with a known body string and a dummy location
        String body = "HelloWorld";
        Location dummyLocation = new Location("dummyFile.xml", 1, 1);
        BodyEvent event = new BodyEvent(body, dummyLocation);

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: the result is non‑null and contains the expected information
        assertNotNull("BodyEvent.toString() must not return null", result);
        // It should contain the body content we supplied
        assertThat("BodyEvent.toString() should contain the body text", result,
                Matchers.containsString(body));
        // It should also mention the class name (a reasonable expectation for a toString implementation)
        assertThat("BodyEvent.toString() should contain the class name",
                result, Matchers.containsString(BodyEvent.class.getSimpleName()));
    }
}
