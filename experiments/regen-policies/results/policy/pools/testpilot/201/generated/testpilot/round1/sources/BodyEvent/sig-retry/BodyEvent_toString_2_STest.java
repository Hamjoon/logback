package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import org.xml.sax.Locator;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BodyEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: create a BodyEvent with known values
        final String body = "sample body text";
        final int lineNumber = 42;
        final int columnNumber = 7;

        // Create a simple Locator implementation that returns the desired line/column numbers
        Locator locator = new Locator() {
            @Override public String getPublicId() { return null; }
            @Override public String getSystemId() { return null; }
            @Override public int getLineNumber() { return lineNumber; }
            @Override public int getColumnNumber() { return columnNumber; }
        };

        BodyEvent event = new BodyEvent(body, locator);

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
