package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BodyEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: create a BodyEvent with known values
        String body = "sample body text";
        int lineNumber = 42;
        int columnNumber = 7;
        BodyEvent event = new BodyEvent(body, lineNumber, columnNumber);

        // Act: obtain the string representation
        String result = event.toString();

        // Assert: the result should not be null and must contain the supplied values
        assertThat("toString() should not return null", result, notNullValue());
        assertThat(result, allOf(
                containsString(body),
                containsString(String.valueOf(lineNumber)),
                containsString(String.valueOf(columnNumber))
        ));
    }
}
