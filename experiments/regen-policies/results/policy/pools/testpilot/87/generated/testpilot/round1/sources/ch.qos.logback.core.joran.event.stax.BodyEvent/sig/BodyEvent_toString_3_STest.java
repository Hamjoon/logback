package ch.qos.logback.core.joran.event.stax;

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
        // Normal (non‑null) body
        BodyEvent event = new BodyEvent("hello world");
        String result = event.toString();

        assertNotNull("toString() must not return null", result);
        // The string should start with the class name
        assertThat(result, Matchers.startsWith("BodyEvent"));
        // The body content should be present in the string representation
        assertThat(result, Matchers.containsString("hello world"));

        // Null body – ensure the method copes with it and still includes the literal "null"
        BodyEvent nullEvent = new BodyEvent(null);
        String nullResult = nullEvent.toString();

        assertNotNull("toString() must not return null even when body is null", nullResult);
        assertThat(nullResult, Matchers.startsWith("BodyEvent"));
        assertThat(nullResult, Matchers.containsString("null"));
    }
}
