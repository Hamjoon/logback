package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BodyEvent#append(String)}.
 */
public class BodyEvent_append_3_STest {

    @Test
    public void testAppend() {
        // Create a fresh BodyEvent instance.
        BodyEvent event = new BodyEvent();

        // Append a series of strings, including a null value.
        event.append("Hello");
        event.append(" ");
        event.append("World");
        event.append(null); // should be ignored safely

        // Verify that the concatenated body matches the expected result.
        String expected = "Hello World";
        assertEquals("Body should contain concatenated strings", expected, event.getBody());

        // Also verify using Hamcrest matcher for demonstration.
        assertThat(event.getBody(), Matchers.equalTo(expected));

        // Ensure that subsequent appends continue to accumulate correctly.
        event.append("!");
        assertEquals("Body should reflect additional append", "Hello World!", event.getBody());
    }
}
