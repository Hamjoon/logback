package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.xml.sax.Locator;

/**
 * Tests for {@link BodyEvent#toString()}.
 */
public class BodyEvent_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: create a BodyEvent with a known body string.
        // The BodyEvent constructor requires a Locator; we can safely pass null for this test.
        String expectedBody = "sample body content";
        BodyEvent event = new BodyEvent(expectedBody, (Locator) null);

        // Act: obtain the string representation.
        String result = event.toString();

        // Assert: the result should not be null and must contain the body text.
        assertNotNull("toString() returned null", result);
        assertThat("toString() should contain the body text", result,
                Matchers.containsString(expectedBody));
    }
}
