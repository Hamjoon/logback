package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link BodyEvent#toString()}.
 */
public class BodyEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: create a BodyEvent with known values
        String body = "sampleBody";
        int line = 12;
        int column = 34;
        BodyEvent event = new BodyEvent(body, line, column);

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: the result should contain the supplied values
        assertThat(result, Matchers.allOf(
                Matchers.containsString(body),
                Matchers.containsString(String.valueOf(line)),
                Matchers.containsString(String.valueOf(column))
        ));
    }
}
