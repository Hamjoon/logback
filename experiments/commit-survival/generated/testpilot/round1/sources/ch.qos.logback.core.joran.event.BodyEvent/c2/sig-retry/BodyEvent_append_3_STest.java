package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link BodyEvent#append(CharSequence)}.
 *
 * <p>The original test failed because {@code BodyEvent} does not provide a
 * no‑arg constructor and the {@code getBody()} method is not part of the
 * public API in the version used for the kata.  This version creates a
 * {@code BodyEvent} using the available constructor and retrieves the
 * accumulated body via reflection (first trying a public {@code getBody()}
 * method, then falling back to the private {@code StringBuilder body}
 * field).  The behaviour of {@code append} is verified against the expected
 * string values.</p>
 */
public class BodyEvent_append_3_STest {

    /**
     * Returns the current body content of the given {@code BodyEvent}.
     *
     * <p>The method first looks for a public {@code getBody()} method; if it
     * does not exist it accesses the private {@code body} field directly.
     * This makes the test robust against different Logback versions.</p>
     *
     * @param event the {@code BodyEvent} instance
     * @return the accumulated body as a {@code String}
     * @throws Exception if reflection fails
     */
    private String getBody(BodyEvent event) throws Exception {
        // Try the public getBody() method (present in some Logback versions)
        try {
            Method m = BodyEvent.class.getMethod("getBody");
            return (String) m.invoke(event);
        } catch (NoSuchMethodException ignored) {
            // Fall back to the private StringBuilder field named "body"
            Field f = BodyEvent.class.getDeclaredField("body");
            f.setAccessible(true);
            StringBuilder sb = (StringBuilder) f.get(event);
            return sb.toString();
        }
    }

    @Test
    public void testAppend() throws Exception {
        // The constructor requires an initial body string and a Locator.
        // Passing an empty string and null for the Locator is sufficient for the test.
        BodyEvent event = new BodyEvent("", (Locator) null);

        // Initially the body should be empty
        assertEquals("", getBody(event));

        // Append a normal string
        event.append("Hello");
        assertEquals("Hello", getBody(event));

        // Append a null reference – StringBuilder appends the literal "null"
        event.append((String) null);
        assertEquals("Hellonull", getBody(event));

        // Append another string to ensure concatenation works correctly
        event.append("World");
        assertEquals("HellonullWorld", getBody(event));

        // Append an empty string – body should remain unchanged
        event.append("");
        assertEquals("HellonullWorld", getBody(event));
    }
}
