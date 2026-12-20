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
        // Normal, non‑null body
        BodyEvent event = new BodyEvent("sample body", (Locator) null);
        String result = event.toString();

        // The string representation should contain the class name and the body text.
        assertThat(result, Matchers.allOf(
                Matchers.containsString("BodyEvent"),
                Matchers.containsString("sample body")
        ));

        // Null body – the implementation should handle it without throwing an exception
        BodyEvent nullBodyEvent = new BodyEvent(null, (Locator) null);
        String nullResult = nullBodyEvent.toString();

        // The string should still contain the class name and the literal "null"
        assertThat(nullResult, Matchers.allOf(
                Matchers.containsString("BodyEvent"),
                Matchers.containsString("null")
        ));
    }
}
